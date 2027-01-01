package com.yuedu.reader.engine

import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.net.URLDecoder
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest
import java.util.Collections
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler

/**
 * Pure-Kotlin EPUB 2/3 package parser.
 *
 * Handles container.xml, OPF metadata/manifest/spine, DRM vs font obfuscation detection,
 * IDPF/Adobe font de-obfuscation, NAV/NCX TOC resolution to spine chapter indices,
 * CSS subset collection, embedded images, and rich XHTML chapter extraction.
 */
object EpubPackageParser {
    const val MAX_FILE_BYTES = 200L * 1024L * 1024L
    private const val MAX_ENTRY_BYTES = 20 * 1024 * 1024
    private const val IDPF_OBFUSCATION = "http://www.idpf.org/2008/embedding"
    private const val ADOBE_OBFUSCATION = "http://ns.adobe.com/pdf/enc#RC"

    sealed interface ParseResult {
        data class Success(val book: EpubBookData) : ParseResult
        data class Corrupt(val reason: String) : ParseResult
        data class DrmProtected(val reason: String) : ParseResult
    }


    /**
     * Fast metadata-only parser used during batch EPUB import so we do not parse
     * every chapter or allocate heavy reading sessions for books the user hasn't opened.
     */
    fun parseMetadataOnly(bookFile: File): ParseResult {
        if (!bookFile.exists() || !bookFile.isFile) {
            return ParseResult.Corrupt("找不到 EPUB 文件")
        }
        if (!bookFile.extension.equals("epub", ignoreCase = true)) {
            return ParseResult.Corrupt("文件格式不是 EPUB")
        }
        if (bookFile.length() == 0L) {
            return ParseResult.Corrupt("EPUB 文件为空")
        }
        if (bookFile.length() > MAX_FILE_BYTES) {
            return ParseResult.Corrupt("EPUB 文件超过 200 MB")
        }
        return try {
            ZipFile(bookFile).use { archive ->
                val entries = Collections.list(archive.entries())
                if (entries.isEmpty()) return@use ParseResult.Corrupt("EPUB 文件为空")
                if (entries.size > 10_000) return@use ParseResult.Corrupt("EPUB 条目数超过 10000")
                val entryMap = buildEntryMap(entries)
                val hasHardDrm = entries.any { entry ->
                    val name = entry.name.lowercase(Locale.ROOT)
                    name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
                }
                if (hasHardDrm) return@use ParseResult.DrmProtected("该 EPUB 受 DRM 保护")
                readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                    for (item in EncryptionParser.parse(encXml)) {
                        val isFontObf = item.algorithm == IDPF_OBFUSCATION || item.algorithm == ADOBE_OBFUSCATION
                        if (!isFontObf) return@use ParseResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                    }
                }
                val container = readTextEntry(archive, entryMap, "META-INF/container.xml")
                    ?: return@use ParseResult.Corrupt("缺少 META-INF/container.xml")
                val opfPath = ContainerParser.parseRootfile(container)
                    ?: return@use ParseResult.Corrupt("container.xml 未指定 OPF 文件")
                val opfText = readTextEntry(archive, entryMap, opfPath)
                    ?: return@use ParseResult.Corrupt("缺少 OPF 文件")
                val opf = OpfParser.parse(opfText)
                    ?: return@use ParseResult.Corrupt("OPF 文件格式无效")
                if (opf.fixedLayout) return@use ParseResult.Corrupt("暂不支持固定版式 EPUB")
                if (opf.spine.isEmpty()) return@use ParseResult.Corrupt("EPUB 没有可读正文")
                val opfBase = opfPath.substringBeforeLast('/', "")
                val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)
                val metadata = BookMetadata(
                    title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                    author = opf.author.orEmpty(),
                    description = opf.description.orEmpty(),
                    language = opf.language.orEmpty(),
                    identifier = opf.identifier.orEmpty(),
                    coverEntryPath = coverPath,
                    coverBytes = coverBytes
                )
                ParseResult.Success(
                    EpubBookData(
                        metadata = metadata,
                        chapters = emptyList(),
                        toc = emptyList(),
                        tocEntries = emptyList()
                    )
                )
            }
        } catch (_: Exception) {
            ParseResult.Corrupt("EPUB 文件结构损坏")
        }
    }

    fun parse(bookFile: File): ParseResult {
        if (!bookFile.exists() || !bookFile.isFile) {
            return ParseResult.Corrupt("找不到 EPUB 文件")
        }
        if (!bookFile.extension.equals("epub", ignoreCase = true)) {
            return ParseResult.Corrupt("文件格式不是 EPUB")
        }
        if (bookFile.length() == 0L) {
            return ParseResult.Corrupt("EPUB 文件为空")
        }
        if (bookFile.length() > MAX_FILE_BYTES) {
            return ParseResult.Corrupt("EPUB 文件超过 200 MB")
        }

        return try {
            ZipFile(bookFile).use { archive ->
                val entries = Collections.list(archive.entries())
                if (entries.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 文件为空")
                }

                // Spec Section 2.4 ZIP safety guards: <= 10000 entries, <= 1 GB uncompressed, no '..' escape
                if (entries.size > 10_000) {
                    return@use ParseResult.Corrupt("EPUB 条目数超过 10000")
                }
                var declaredSize = 0L
                val maxUncompressed = 1024L * 1024L * 1024L
                entries.forEach { entry ->
                    val segs = entry.name.replace('\\', '/').split('/')
                    if (segs.any { it == ".." }) {
                        EpubDiagnostics.record(bookFile.name, entry.name, "ZIP路径包含非法..")
                        return@use ParseResult.Corrupt("EPUB 路径不安全")
                    }
                    if (entry.size > 0) declaredSize += entry.size
                    if (declaredSize > maxUncompressed) {
                        return@use ParseResult.Corrupt("EPUB 解压总量超过 1 GB")
                    }
                }

                val entryMap = buildEntryMap(entries)

                // Check unambiguous DRM marker files first
                val hasHardDrm = entries.any { entry ->
                    val name = entry.name.lowercase(Locale.ROOT)
                    name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
                }
                if (hasHardDrm) {
                    return@use ParseResult.DrmProtected("该 EPUB 受 DRM 保护")
                }

                // Parse encryption.xml carefully: distinguish DRM from benign font obfuscation
                val obfuscatedFonts = mutableMapOf<String, String>()
                readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                    val encItems = EncryptionParser.parse(encXml)
                    for (item in encItems) {
                        val isFontObfuscation = item.algorithm == IDPF_OBFUSCATION ||
                            item.algorithm == ADOBE_OBFUSCATION
                        if (!isFontObfuscation) {
                            return@use ParseResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                        }
                        obfuscatedFonts[normalizeZipKey(item.uri)] = item.algorithm
                    }
                }

                val container = readTextEntry(archive, entryMap, "META-INF/container.xml")
                if (container == null) {
                    EpubDiagnostics.record(bookFile.name, "container", "缺少 META-INF/container.xml")
                    return@use ParseResult.Corrupt("缺少 META-INF/container.xml")
                }
                val opfPath = ContainerParser.parseRootfile(container)
                    ?: return@use ParseResult.Corrupt("container.xml 未指定 OPF 文件")
                val opfText = readTextEntry(archive, entryMap, opfPath)
                    ?: return@use ParseResult.Corrupt("缺少 OPF 文件")
                val opf = OpfParser.parse(opfText)
                if (opf == null) {
                    EpubDiagnostics.record(bookFile.name, opfPath, "OPF 文件格式无效")
                    return@use ParseResult.Corrupt("OPF 文件格式无效")
                }
                if (opf.fixedLayout) {
                    return@use ParseResult.Corrupt("暂不支持固定版式 EPUB")
                }

                val opfBase = opfPath.substringBeforeLast('/', "")

                val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)

                // Chapter-scoped CSS only: each chapter loads its own <link>, <style>, and @import sheets in order.

                // Collect embedded TTF/OTF font entries (with IDPF/Adobe de-obfuscation)
                val fontEntries = mutableMapOf<String, ByteArray>()
                opf.manifest.values
                    .filter { item ->
                        val lower = item.href.lowercase(Locale.ROOT)
                        lower.endsWith(".ttf") || lower.endsWith(".otf") ||
                            item.mediaType.contains("font-sfnt", ignoreCase = true) ||
                            item.mediaType.contains("truetype", ignoreCase = true) ||
                            item.mediaType.contains("opentype", ignoreCase = true)
                    }
                    .forEach { fontItem ->
                        val path = resolveEntryPath(opfBase, fontItem.href)
                        val rawBytes = readBytesEntry(archive, entryMap, path, 20 * 1024 * 1024) ?: return@forEach
                        val alg = obfuscatedFonts[normalizeZipKey(path)]
                        val finalBytes = when (alg) {
                            IDPF_OBFUSCATION -> deobfuscateIdpf(rawBytes, opf.identifier)
                            ADOBE_OBFUSCATION -> deobfuscateAdobe(rawBytes, opf.identifier)
                            else -> rawBytes
                        }
                        fontEntries[path] = finalBytes
                        fontEntries[fontItem.href.substringAfterLast('/')] = finalBytes
                    }

                // Build image path lookup map
                val imageEntries = mutableMapOf<String, String>()
                opf.manifest.values
                    .filter { it.mediaType.startsWith("image/", ignoreCase = true) }
                    .forEach { item ->
                        val resolved = resolveEntryPath(opfBase, item.href)
                        imageEntries[normalizeZipKey(resolved)] = resolved
                    }

                // Parse spine chapters in reading order (caching shared CSS sheets!)
                val chapters = mutableListOf<EpubChapter>()
                val spinePathToChapterIndex = mutableMapOf<String, Int>()
                val pendingBlankSpinePaths = mutableListOf<String>()
                val cssTextCache = HashMap<String, String>()
                val cssSheetCache = HashMap<String, CssStylesheet>()
                val baseStylesheet = CssStylesheet()

                opf.spine.forEach { itemId ->
                    val item = opf.manifest[itemId] ?: return@forEach
                    val chapterPath = resolveEntryPath(opfBase, item.href)
                    val chapterBase = chapterPath.substringBeforeLast('/', "")
                    val chapterText = readTextEntry(archive, entryMap, chapterPath)
                        ?: readTextEntry(archive, entryMap, item.href)
                        ?: run {
                            pendingBlankSpinePaths += normalizeZipKey(chapterPath)
                            return@forEach
                        }

                    val parsed = ChapterXhtmlParser.parse(
                        xhtml = chapterText,
                        chapterBase = chapterBase,
                        chapterIndex = chapters.size,
                        stylesheet = baseStylesheet,
                        readCss = { href ->
                            val cssPath = resolveEntryPath(chapterBase, href)
                            cssTextCache.getOrPut(cssPath) {
                                readTextEntry(archive, entryMap, cssPath).orEmpty()
                            }.takeIf(String::isNotEmpty)
                        },
                        cssSheetCache = cssSheetCache,
                        resolveImagePath = { src ->
                            val resolved = resolveEntryPath(chapterBase, src)
                            if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                        }
                    )

                    if (parsed.blocks.isNotEmpty()) {
                        val idx = chapters.size
                        val key = normalizeZipKey(chapterPath)
                        spinePathToChapterIndex[key] = idx
                        // Any preceding blank spine pages point to this next non-empty chapter
                        for (blankKey in pendingBlankSpinePaths) {
                            spinePathToChapterIndex[blankKey] = idx
                        }
                        pendingBlankSpinePaths.clear()
                        chapters += EpubChapter(
                            id = "chapter-$idx",
                            href = chapterPath,
                            title = parsed.title ?: "第 ${idx + 1} 章",
                            blocks = parsed.blocks,
                            footnotes = parsed.footnotes
                        )
                    } else {
                        pendingBlankSpinePaths += normalizeZipKey(chapterPath)
                    }
                }
                // Trailing blank pages point to the last valid chapter
                if (chapters.isNotEmpty()) {
                    val lastIdx = chapters.lastIndex
                    for (blankKey in pendingBlankSpinePaths) {
                        spinePathToChapterIndex[blankKey] = lastIdx
                    }
                    pendingBlankSpinePaths.clear()
                }

                if (chapters.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 没有可读正文")
                }

                // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine chapters)
                val rawToc = parseToc(archive, entryMap, opfBase, opf)
                var lastResolvedHref = ""
                val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                    val cleanHref = entry.href.substringBefore('#')
                    val fragment = entry.href.substringAfter('#', "")
                    val resolvedHref = when {
                        cleanHref.isNotEmpty() -> resolveEntryPath(entry.baseDir, cleanHref)
                        lastResolvedHref.isNotEmpty() -> lastResolvedHref
                        else -> entry.sourcePath
                    }
                    if (cleanHref.isNotEmpty()) lastResolvedHref = resolvedHref
                    val chapterIdx = resolveChapterIndex(
                        resolvedHref = resolvedHref,
                        rawHref = cleanHref.ifEmpty { resolvedHref },
                        spinePathToChapterIndex = spinePathToChapterIndex,
                        chapters = chapters,
                        fallbackIdx = idx.coerceIn(0, chapters.lastIndex)
                    )
                    val charOffset = if (fragment.isNotBlank()) {
                        chapters.getOrNull(chapterIdx)?.blocks
                            ?.firstOrNull { fragment in it.anchorIds }?.charOffset ?: 0
                    } else 0
                    EpubTocEntry(
                        id = "chapter-$chapterIdx",
                        title = entry.title,
                        href = resolvedHref,
                        fragment = fragment,
                        chapterIndex = chapterIdx,
                        level = entry.level,
                        charOffset = charOffset
                    )
                }

                val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                    resolvedTocEntries
                } else {
                    chapters.mapIndexed { idx, ch ->
                        EpubTocEntry(id = ch.id, title = ch.title, href = ch.href, chapterIndex = idx)
                    }
                }

                val tocItems = tocEntries.map { entry ->
                    TocItem(
                        id = entry.id,
                        title = entry.title,
                        index = entry.chapterIndex,
                        fragment = entry.fragment,
                        level = entry.level,
                        charOffset = entry.charOffset
                    )
                }

                // Backfill generic chapter titles from TOC if available
                val enrichedChapters = chapters.mapIndexed { idx, ch ->
                    if (ch.title.startsWith("第 ") && ch.title.endsWith(" 章")) {
                        val tocTitle = tocEntries.firstOrNull { it.chapterIndex == idx }?.title
                        if (!tocTitle.isNullOrBlank()) ch.copy(title = tocTitle) else ch
                    } else ch
                }

                val metadata = BookMetadata(
                    title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                    author = opf.author.orEmpty(),
                    description = opf.description.orEmpty(),
                    language = opf.language.orEmpty(),
                    identifier = opf.identifier.orEmpty(),
                    coverEntryPath = coverPath,
                    coverBytes = coverBytes
                )

                ParseResult.Success(
                    EpubBookData(
                        metadata = metadata,
                        chapters = enrichedChapters,
                        toc = tocItems,
                        tocEntries = tocEntries,
                        imageEntries = imageEntries,
                        fontEntries = fontEntries
                    )
                )
            }
        } catch (_: IllegalArgumentException) {
            ParseResult.Corrupt("EPUB 解压内容超过限制或结构无效")
        } catch (_: Exception) {
            ParseResult.Corrupt("EPUB 文件结构损坏")
        }
    }

    /**
     * Thread-safe lazy EPUB archive that keeps a single [ZipFile] handle open for the session.
     * - Reads metadata, spine index, TOC, and global CSS upfront without parsing all chapters
     *   or decompressing unused embedded fonts.
     * - Parses chapters on demand and caches shared CSS stylesheets.
     * - Reuses the open [ZipFile] handle for reading images.
     */
    class LazyEpubArchive internal constructor(
        private val archive: ZipFile,
        private val entryMap: Map<String, ZipEntry>,
        val metadata: BookMetadata,
        val spinePaths: List<String>,
        val spineEntrySizes: LongArray,
        val tocEntries: List<EpubTocEntry>,
        val toc: List<TocItem>,
        val imageEntries: Map<String, String>,
        private val baseStylesheet: CssStylesheet,
        val fontEntryPaths: Map<String, String> = emptyMap(),
        private val obfuscatedFonts: Map<String, String> = emptyMap(),
        private val bookIdentifier: String? = null
    ) : AutoCloseable {
        private val zipLock = Any()
        private val cssTextCache = HashMap<String, String>()
        private val cssSheetCache = HashMap<String, CssStylesheet>()
        private val parsedChapters = HashMap<Int, EpubChapter>()
        private val fontBytesCache = HashMap<String, ByteArray>()
        @Volatile
        private var closed = false

        val totalEstimatedBytes: Long = spineEntrySizes.sum().coerceAtLeast(1L)
        val chapterStartBytes: LongArray = LongArray(spineEntrySizes.size).also { starts ->
            var acc = 0L
            for (i in spineEntrySizes.indices) {
                starts[i] = acc
                acc += spineEntrySizes[i]
            }
        }

        fun getOrParseChapter(chapterIndex: Int): EpubChapter? {
            if (closed || chapterIndex !in spinePaths.indices) return null
            synchronized(zipLock) {
                parsedChapters[chapterIndex]?.let { return it }
                val chapterPath = spinePaths[chapterIndex]
                val chapterBase = chapterPath.substringBeforeLast('/', "")
                val chapterText = readTextEntry(archive, entryMap, chapterPath) ?: return null
                val parsed = ChapterXhtmlParser.parse(
                    xhtml = chapterText,
                    chapterBase = chapterBase,
                    chapterIndex = chapterIndex,
                    stylesheet = baseStylesheet,
                    readCss = { href ->
                        val cssPath = resolveEntryPath(chapterBase, href)
                        cssTextCache.getOrPut(cssPath) {
                            readTextEntry(archive, entryMap, cssPath).orEmpty()
                        }.takeIf(String::isNotEmpty)
                    },
                    cssSheetCache = cssSheetCache,
                    resolveImagePath = { src ->
                        val resolved = resolveEntryPath(chapterBase, src)
                        if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                    }
                )
                val tocTitle = tocEntries.firstOrNull { it.chapterIndex == chapterIndex }?.title
                val ch = EpubChapter(
                    id = "chapter-$chapterIndex",
                    href = chapterPath,
                    title = parsed.title ?: tocTitle ?: "第 ${chapterIndex + 1} 章",
                    blocks = if (chapterIndex == 0) ChapterXhtmlParser.stripLeadingToc(parsed.blocks) else parsed.blocks,
                    footnotes = parsed.footnotes
                )
                parsedChapters[chapterIndex] = ch
                return ch
            }
        }

        fun readImageBytes(entryPath: String, maxBytes: Int = 8 * 1024 * 1024): ByteArray? {
            if (closed) return null
            synchronized(zipLock) {
                if (closed) return null
                return readBytesEntry(archive, entryMap, entryPath, maxBytes)
            }
        }

        /** Loads and de-obfuscates an embedded @font-face font on demand (cached per session). */
        fun readFontBytes(pathOrName: String, maxBytes: Int = 20 * 1024 * 1024): ByteArray? {
            if (closed) return null
            val resolvedPath = fontEntryPaths[pathOrName]
                ?: fontEntryPaths[normalizeZipKey(pathOrName)]
                ?: fontEntryPaths[pathOrName.substringAfterLast('/')]
                ?: return null
            synchronized(zipLock) {
                if (closed) return null
                fontBytesCache[resolvedPath]?.let { return it }
                val rawBytes = readBytesEntry(archive, entryMap, resolvedPath, maxBytes) ?: return null
                val alg = obfuscatedFonts[normalizeZipKey(resolvedPath)]
                val finalBytes = when (alg) {
                    IDPF_OBFUSCATION -> deobfuscateIdpf(rawBytes, bookIdentifier)
                    ADOBE_OBFUSCATION -> deobfuscateAdobe(rawBytes, bookIdentifier)
                    else -> rawBytes
                }
                fontBytesCache[resolvedPath] = finalBytes
                return finalBytes
            }
        }

        /** Evicts parsed chapter ASTs outside `[centerChapter - windowRadius, centerChapter + windowRadius]`. */
        fun pruneChaptersAround(centerChapter: Int, windowRadius: Int = 2) {
            synchronized(zipLock) {
                if (closed) return
                val keepRange = (centerChapter - windowRadius)..(centerChapter + windowRadius)
                val toRemove = parsedChapters.keys.filter { it !in keepRange }
                toRemove.forEach { parsedChapters.remove(it) }
            }
        }

        override fun close() {
            synchronized(zipLock) {
                if (closed) return
                closed = true
                parsedChapters.clear()
                cssTextCache.clear()
                cssSheetCache.clear()
                fontBytesCache.clear()
                runCatching { archive.close() }
            }
        }
    }

    sealed interface LazyOpenResult {
        data class Success(val archive: LazyEpubArchive) : LazyOpenResult
        data class Corrupt(val reason: String) : LazyOpenResult
        data class DrmProtected(val reason: String) : LazyOpenResult
    }

    /**
     * Fast lazy open: validates ZIP & DRM, reads OPF/TOC/global CSS, and builds spine index
     * without parsing chapter bodies or loading embedded fonts.
     */
    fun openLazy(
        bookFile: File,
        onStage: ((String) -> Unit)? = null
    ): LazyOpenResult {
        if (!bookFile.exists() || !bookFile.isFile) return LazyOpenResult.Corrupt("找不到 EPUB 文件")
        if (!bookFile.extension.equals("epub", ignoreCase = true)) return LazyOpenResult.Corrupt("文件格式不是 EPUB")
        if (bookFile.length() == 0L) return LazyOpenResult.Corrupt("EPUB 文件为空")
        if (bookFile.length() > MAX_FILE_BYTES) return LazyOpenResult.Corrupt("EPUB 文件超过 200 MB")

        var archive: ZipFile? = null
        return try {
            onStage?.invoke("正在读取书籍目录…")
            archive = ZipFile(bookFile)
            val entries = Collections.list(archive.entries())
            if (entries.isEmpty()) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 文件为空")
            }
            if (entries.size > 10_000) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 条目数超过 10000")
            }
            var declaredSize = 0L
            val maxUncompressed = 1024L * 1024L * 1024L
            for (entry in entries) {
                val segs = entry.name.replace('\\', '/').split('/')
                if (segs.any { it == ".." }) {
                    archive.close()
                    return LazyOpenResult.Corrupt("EPUB 路径不安全")
                }
                if (entry.size > 0) declaredSize += entry.size
                if (declaredSize > maxUncompressed) {
                    archive.close()
                    return LazyOpenResult.Corrupt("EPUB 解压总量超过 1 GB")
                }
            }
            val entryMap = buildEntryMap(entries)
            val hasHardDrm = entries.any { entry ->
                val name = entry.name.lowercase(Locale.ROOT)
                name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
            }
            if (hasHardDrm) {
                archive.close()
                return LazyOpenResult.DrmProtected("该 EPUB 受 DRM 保护")
            }
            val obfuscatedFonts = mutableMapOf<String, String>()
            readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                for (item in EncryptionParser.parse(encXml)) {
                    val isFontObf = item.algorithm == IDPF_OBFUSCATION || item.algorithm == ADOBE_OBFUSCATION
                    if (!isFontObf) {
                        archive.close()
                        return LazyOpenResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                    }
                    obfuscatedFonts[normalizeZipKey(item.uri)] = item.algorithm
                }
            }
            val container = readTextEntry(archive, entryMap, "META-INF/container.xml") ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("缺少 META-INF/container.xml")
            }
            val opfPath = ContainerParser.parseRootfile(container) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("container.xml 未指定 OPF 文件")
            }
            val opfText = readTextEntry(archive, entryMap, opfPath) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("缺少 OPF 文件")
            }
            val opf = OpfParser.parse(opfText) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("OPF 文件格式无效")
            }
            if (opf.fixedLayout) {
                archive.close()
                return LazyOpenResult.Corrupt("暂不支持固定版式 EPUB")
            }
            val opfBase = opfPath.substringBeforeLast('/', "")

            val spinePaths = mutableListOf<String>()
            val spineSizes = mutableListOf<Long>()
            val spinePathToChapterIndex = mutableMapOf<String, Int>()
            opf.spine.forEach { itemId ->
                val item = opf.manifest[itemId] ?: return@forEach
                val chapterPath = resolveEntryPath(opfBase, item.href)
                val entry = entryMap[chapterPath] ?: entryMap[normalizeZipKey(chapterPath)] ?: return@forEach
                val idx = spinePaths.size
                spinePaths += chapterPath
                spineSizes += entry.size.coerceAtLeast(100L)
                spinePathToChapterIndex[normalizeZipKey(chapterPath)] = idx
            }
            if (spinePaths.isEmpty()) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 没有可读正文")
            }

            // Chapter-scoped CSS only: do not merge all manifest CSS globally.
            val baseStylesheet = CssStylesheet()

            // Index embedded TTF/OTF fonts for lazy on-demand de-obfuscation
            val fontEntryPaths = mutableMapOf<String, String>()
            opf.manifest.values
                .filter { item ->
                    val lower = item.href.lowercase(Locale.ROOT)
                    lower.endsWith(".ttf") || lower.endsWith(".otf") ||
                        item.mediaType.contains("font-sfnt", ignoreCase = true) ||
                        item.mediaType.contains("truetype", ignoreCase = true) ||
                        item.mediaType.contains("opentype", ignoreCase = true)
                }
                .forEach { fontItem ->
                    val resolved = resolveEntryPath(opfBase, fontItem.href)
                    fontEntryPaths[resolved] = resolved
                    fontEntryPaths[normalizeZipKey(resolved)] = resolved
                    fontEntryPaths[fontItem.href.substringAfterLast('/')] = resolved
                }

            // Image entry lookup map
            val imageEntries = mutableMapOf<String, String>()
            opf.manifest.values
                .filter { it.mediaType.startsWith("image/", ignoreCase = true) }
                .forEach { item ->
                    val resolved = resolveEntryPath(opfBase, item.href)
                    imageEntries[normalizeZipKey(resolved)] = resolved
                }

            // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine)
            val rawToc = parseToc(archive, entryMap, opfBase, opf)
            var lastResolvedHref = ""
            val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                val cleanHref = entry.href.substringBefore('#')
                val fragment = entry.href.substringAfter('#', "")
                val resolvedHref = when {
                    cleanHref.isNotEmpty() -> resolveEntryPath(entry.baseDir, cleanHref)
                    lastResolvedHref.isNotEmpty() -> lastResolvedHref
                    else -> entry.sourcePath
                }
                if (cleanHref.isNotEmpty()) lastResolvedHref = resolvedHref
                val key = normalizeZipKey(resolvedHref)
                val chapterIdx = spinePathToChapterIndex[key]
                    ?: spinePaths.indexOfFirst {
                        it.substringAfterLast('/').equals(cleanHref.substringAfterLast('/'), ignoreCase = true)
                    }.takeIf { it >= 0 }
                    ?: idx.coerceIn(0, spinePaths.lastIndex)
                EpubTocEntry(
                    id = "chapter-$chapterIdx",
                    title = entry.title,
                    href = resolvedHref,
                    fragment = fragment,
                    chapterIndex = chapterIdx,
                    level = entry.level,
                    charOffset = 0
                )
            }
            val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                resolvedTocEntries
            } else {
                spinePaths.mapIndexed { idx, path ->
                    EpubTocEntry(id = "chapter-$idx", title = "第 ${idx + 1} 章", href = path, chapterIndex = idx)
                }
            }
            val tocItems = tocEntries.map { e ->
                TocItem(id = e.id, title = e.title, index = e.chapterIndex, fragment = e.fragment, level = e.level, charOffset = e.charOffset)
            }
            val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)
            val metadata = BookMetadata(
                title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                author = opf.author.orEmpty(),
                description = opf.description.orEmpty(),
                language = opf.language.orEmpty(),
                identifier = opf.identifier.orEmpty(),
                coverEntryPath = coverPath,
                coverBytes = coverBytes
            )
            LazyOpenResult.Success(
                LazyEpubArchive(
                    archive = archive,
                    entryMap = entryMap,
                    metadata = metadata,
                    spinePaths = spinePaths,
                    spineEntrySizes = spineSizes.toLongArray(),
                    tocEntries = tocEntries,
                    toc = tocItems,
                    imageEntries = imageEntries,
                    baseStylesheet = baseStylesheet,
                    fontEntryPaths = fontEntryPaths,
                    obfuscatedFonts = obfuscatedFonts,
                    bookIdentifier = opf.identifier
                )
            )
        } catch (_: Exception) {
            runCatching { archive?.close() }
            LazyOpenResult.Corrupt("EPUB 文件结构损坏")
        }
    }

    /** Reads raw image bytes from an EPUB archive for a given resolved entry path. */
    fun readEntryBytes(bookFile: File, entryPath: String, maxBytes: Int = 8 * 1024 * 1024): ByteArray? {
        if (!bookFile.exists()) return null
        return runCatching {
            ZipFile(bookFile).use { archive ->
                val map = buildEntryMap(Collections.list(archive.entries()))
                readBytesEntry(archive, map, entryPath, maxBytes)
            }
        }.getOrNull()
    }

    private fun findCover(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        opf: ParsedOpf,
        opfBase: String
    ): Pair<String?, ByteArray?> {
        val coverItem = opf.manifest.values.firstOrNull {
            it.properties.split(Regex("\\s+")).contains("cover-image")
        } ?: opf.coverId?.let { opf.manifest[it] }
            ?: opf.manifest.values.firstOrNull {
                it.mediaType.startsWith("image/", ignoreCase = true) &&
                    it.href.substringAfterLast('/').contains("cover", ignoreCase = true)
            }
        val coverPath = coverItem?.let { resolveEntryPath(opfBase, it.href) }
        val coverBytes = coverPath?.let { readBytesEntry(archive, entryMap, it, 4 * 1024 * 1024) }
        return coverPath to coverBytes
    }

    private fun resolveChapterIndex(
        resolvedHref: String,
        rawHref: String,
        spinePathToChapterIndex: Map<String, Int>,
        chapters: List<EpubChapter>,
        fallbackIdx: Int
    ): Int {
        if (resolvedHref.isNotEmpty()) {
            spinePathToChapterIndex[normalizeZipKey(resolvedHref)]?.let { return it }
        }
        val fileName = rawHref.substringAfterLast('/').lowercase(Locale.ROOT)
        if (fileName.isNotEmpty()) {
            val idx = chapters.indexOfFirst {
                it.href.substringAfterLast('/').equals(fileName, ignoreCase = true)
            }
            if (idx >= 0) return idx
        }
        return fallbackIdx
    }

    private data class RawTocItem(
        val href: String,
        val title: String,
        val baseDir: String,
        val level: Int = 0,
        val sourcePath: String = ""
    )

    private fun parseToc(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        opfBase: String,
        opf: ParsedOpf
    ): List<RawTocItem> {
        val navItem = opf.manifest.values.firstOrNull { item ->
            item.properties.split(Regex("\\s+")).any { it.equals("nav", ignoreCase = true) }
        }
        if (navItem != null) {
            val path = resolveEntryPath(opfBase, navItem.href)
            val baseDir = path.substringBeforeLast('/', "")
            readTextEntry(archive, entryMap, path)?.let { text ->
                val items = NavParser.parse(text).map {
                    RawTocItem(it.href, it.title, baseDir, it.level, sourcePath = path)
                }
                if (items.isNotEmpty()) return items
            }
        }
        val ncxItem = opf.manifest.values.firstOrNull {
            it.mediaType.equals("application/x-dtbncx+xml", ignoreCase = true) ||
                it.href.endsWith(".ncx", ignoreCase = true)
        }
        if (ncxItem != null) {
            val path = resolveEntryPath(opfBase, ncxItem.href)
            val baseDir = path.substringBeforeLast('/', "")
            readTextEntry(archive, entryMap, path)?.let { text ->
                val items = NcxParser.parse(text).map {
                    RawTocItem(it.href, it.title, baseDir, it.level, sourcePath = path)
                }
                if (items.isNotEmpty()) return items
            }
        }
        return emptyList()
    }

    private fun buildEntryMap(entries: List<ZipEntry>): Map<String, ZipEntry> {
        val map = LinkedHashMap<String, ZipEntry>(entries.size * 2)
        entries.forEach { entry ->
            map[entry.name] = entry
            map[normalizeZipKey(entry.name)] = entry
        }
        return map
    }

    private fun normalizeZipKey(path: String): String {
        val decoded = urlDecodeSafe(path)
        return decoded.replace('\\', '/').trimStart('/').lowercase(Locale.ROOT)
    }

    private fun urlDecodeSafe(value: String): String =
        runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)

    private fun readBytesEntry(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        path: String,
        maxBytes: Int = MAX_ENTRY_BYTES
    ): ByteArray? {
        val entry = entryMap[path] ?: entryMap[normalizeZipKey(path)] ?: return null
        return archive.getInputStream(entry).use { input ->
            readBounded(input, maxBytes)
        }
    }

    private fun readBounded(input: InputStream, maxBytes: Int): ByteArray? {
        val buffer = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun readTextEntry(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        path: String
    ): String? {
        val bytes = readBytesEntry(archive, entryMap, path, MAX_ENTRY_BYTES) ?: return null
        return decodeTextBytes(bytes)
    }

    private fun decodeTextBytes(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        // BOM detection
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        }
        // Check XML encoding declaration in first 256 bytes
        val head = String(bytes, 0, minOf(bytes.size, 256), Charsets.ISO_8859_1)
        val encMatch = Regex("encoding\\s*=\\s*['\"]([^'\"]+)['\"]", RegexOption.IGNORE_CASE).find(head)
        val charset = encMatch?.groupValues?.getOrNull(1)?.let { name ->
            runCatching { Charset.forName(name) }.getOrNull()
        } ?: Charsets.UTF_8
        return charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE)
            .decode(ByteBuffer.wrap(bytes))
            .toString()
    }

    private fun deobfuscateIdpf(data: ByteArray, identifier: String?): ByteArray {
        if (identifier.isNullOrBlank() || data.size < 1040) return data
        val cleanId = identifier.replace(Regex("\\s+"), "")
        val key = MessageDigest.getInstance("SHA-1").digest(cleanId.toByteArray(Charsets.UTF_8))
        val out = data.copyOf()
        val limit = minOf(1040, out.size)
        for (i in 0 until limit) {
            out[i] = (out[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return out
    }

    private fun deobfuscateAdobe(data: ByteArray, identifier: String?): ByteArray {
        if (identifier.isNullOrBlank() || data.size < 1024) return data
        val hex = identifier.removePrefix("urn:uuid:").replace("-", "").replace(Regex("\\s+"), "")
        if (hex.length < 32) return data
        val key = ByteArray(16) { idx ->
            hex.substring(idx * 2, idx * 2 + 2).toIntOrNull(16)?.toByte() ?: 0
        }
        val out = data.copyOf()
        val limit = minOf(1024, out.size)
        for (i in 0 until limit) {
            out[i] = (out[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return out
    }

    fun resolveEntryPath(base: String, href: String): String {
        val decoded = urlDecodeSafe(href.substringBefore('#').substringBefore('?')).replace('\\', '/')
        if (decoded.startsWith("/")) {
            return normalizePathSegments(decoded.trimStart('/'))
        }
        val combined = if (base.isEmpty()) decoded else "$base/$decoded"
        return normalizePathSegments(combined)
    }

    private fun normalizePathSegments(path: String): String {
        val resolved = mutableListOf<String>()
        path.split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> if (resolved.isNotEmpty()) resolved.removeAt(resolved.lastIndex)
                else -> resolved += segment
            }
        }
        return resolved.joinToString("/")
    }
}

private data class EncryptedItem(val uri: String, val algorithm: String)

private object EncryptionParser {
    fun parse(xml: String): List<EncryptedItem> {
        val items = mutableListOf<EncryptedItem>()
        val handler = object : DefaultHandler() {
            private var inEncryptedData = false
            private var algorithm = ""
            private var uri = ""

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "encrypteddata" -> {
                        inEncryptedData = true
                        algorithm = ""
                        uri = ""
                    }
                    "encryptionmethod" -> if (inEncryptedData) {
                        algorithm = attrs?.getValue("Algorithm").orEmpty()
                    }
                    "cipherreference" -> if (inEncryptedData) {
                        uri = attrs?.getValue("URI").orEmpty()
                    }
                }
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "encrypteddata" && inEncryptedData) {
                    if (uri.isNotEmpty()) items += EncryptedItem(uri, algorithm)
                    inEncryptedData = false
                }
            }
        }
        parseXmlSafe(xml, handler)
        return items
    }
}

private object ContainerParser {
    fun parseRootfile(xml: String): String? {
        var rootfile: String? = null
        val handler = object : DefaultHandler() {
            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "rootfile" && rootfile == null) {
                    rootfile = attrs?.getValue("full-path")
                }
            }
        }
        parseXmlSafe(xml, handler)
        return rootfile
    }
}

private data class ParsedOpf(
    val title: String?,
    val author: String?,
    val description: String?,
    val language: String?,
    val identifier: String?,
    val coverId: String?,
    val manifest: Map<String, EpubManifestItem>,
    val spine: List<String>,
    val fixedLayout: Boolean
)

private object OpfParser {
    fun parse(opfText: String): ParsedOpf? {
        val handler = OpfHandler()
        parseXmlSafe(opfText, handler) ?: return null
        return ParsedOpf(
            title = handler.title,
            author = handler.authors.joinToString("、").ifBlank { null },
            description = handler.description,
            language = handler.language,
            identifier = handler.identifier,
            coverId = handler.coverId,
            manifest = handler.manifest,
            spine = handler.spine,
            fixedLayout = handler.fixedLayout
        )
    }

    private class OpfHandler : DefaultHandler() {
        val manifest = linkedMapOf<String, EpubManifestItem>()
        val spine = mutableListOf<String>()
        val authors = mutableListOf<String>()
        var title: String? = null
        var description: String? = null
        var language: String? = null
        var identifier: String? = null
        var coverId: String? = null
        var fixedLayout = false

        private var inMetadata = false
        private var inSpine = false
        private var captureTag: String? = null
        private var currentMetaProperty: String? = null
        private val textBuf = StringBuilder()

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            val attributes = attrs ?: return
            when (name) {
                "metadata" -> inMetadata = true
                "spine" -> {
                    inSpine = true
                    if (attributes.getValue("rendition:layout")?.equals("pre-paginated", true) == true) {
                        fixedLayout = true
                    }
                }
                "item" -> {
                    val id = attributes.getValue("id").orEmpty()
                    if (id.isNotEmpty()) {
                        manifest[id] = EpubManifestItem(
                            id = id,
                            href = attributes.getValue("href").orEmpty(),
                            mediaType = attributes.getValue("media-type").orEmpty(),
                            properties = attributes.getValue("properties").orEmpty()
                        )
                    }
                }
                "itemref" -> if (inSpine) {
                    val linear = attributes.getValue("linear")
                    if (linear == null || !linear.equals("no", ignoreCase = true)) {
                        attributes.getValue("idref")?.let(spine::add)
                    }
                }
                "meta" -> if (inMetadata) {
                    val metaName = attributes.getValue("name")
                    if (metaName.equals("cover", ignoreCase = true)) {
                        coverId = attributes.getValue("content")
                    }
                    val prop = attributes.getValue("property")
                    if (prop.equals("rendition:layout", ignoreCase = true)) {
                        currentMetaProperty = "rendition:layout"
                        textBuf.clear()
                    }
                }
                "title", "creator", "description", "language", "identifier" -> if (inMetadata) {
                    captureTag = name
                    textBuf.clear()
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (ch == null) return
            if (captureTag != null || currentMetaProperty != null) {
                textBuf.appendRange(ch, start, start + length)
            }
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            when (name) {
                "metadata" -> inMetadata = false
                "spine" -> inSpine = false
                "meta" -> if (currentMetaProperty == "rendition:layout") {
                    if (textBuf.toString().trim().equals("pre-paginated", ignoreCase = true)) {
                        fixedLayout = true
                    }
                    currentMetaProperty = null
                    textBuf.clear()
                }
                "title" -> if (captureTag == "title") {
                    if (title == null) title = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
                "creator" -> if (captureTag == "creator") {
                    textBuf.toString().trim().takeIf(String::isNotEmpty)?.let(authors::add)
                    captureTag = null
                }
                "description" -> if (captureTag == "description") {
                    if (description == null) {
                        description = stripTags(textBuf.toString()).trim().ifBlank { null }
                    }
                    captureTag = null
                }
                "language" -> if (captureTag == "language") {
                    if (language == null) language = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
                "identifier" -> if (captureTag == "identifier") {
                    if (identifier == null) identifier = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
            }
        }
    }
}

private data class ParsedTocRow(val href: String, val title: String, val level: Int)

private object NavParser {
    fun parse(xml: String): List<ParsedTocRow> {
        val entries = mutableListOf<ParsedTocRow>()
        val handler = object : DefaultHandler() {
            private var inNav = false
            private var navDepth = 0
            private var olDepth = 0
            private var captureLink = false
            private var href = ""
            private val linkText = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "nav") {
                    if (inNav) {
                        navDepth++
                    } else {
                        val epubType = attrs?.getValue("epub:type")
                            ?: attrs?.getValue("http://www.idpf.org/2007/ops", "type")
                            ?: attrs?.getValue("type")
                        if (epubType?.contains("toc", ignoreCase = true) == true) {
                            inNav = true
                            navDepth = 1
                        }
                    }
                }
                if (inNav && name == "ol") olDepth++
                if (inNav && name == "a") {
                    captureLink = true
                    href = attrs?.getValue("href").orEmpty()
                    linkText.clear()
                }
            }

            override fun characters(ch: CharArray?, start: Int, length: Int) {
                if (captureLink && ch != null) linkText.appendRange(ch, start, start + length)
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "a" && captureLink) {
                    val title = normalizeWhitespace(linkText)
                    if (title.isNotEmpty()) entries += ParsedTocRow(href, title, (olDepth - 1).coerceAtLeast(0))
                    captureLink = false
                }
                if (inNav && name == "ol" && olDepth > 0) olDepth--
                if (name == "nav" && inNav) {
                    navDepth--
                    if (navDepth <= 0) inNav = false
                }
            }
        }
        parseXmlSafe(xml, handler)
        return entries
    }
}

private object NcxParser {
    private class Node(var title: String = "", var src: String = "", val level: Int = 0)

    fun parse(xml: String): List<ParsedTocRow> {
        // Append nodes on startElement (pre-order) so parent chapters always precede child chapters!
        val nodes = mutableListOf<Node>()
        val handler = object : DefaultHandler() {
            private val stack = ArrayDeque<Node>()
            private var inNavLabel = false
            private var inText = false
            private val textBuf = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "navpoint" -> {
                        val node = Node(level = stack.size)
                        nodes += node
                        stack.addLast(node)
                    }
                    "navlabel" -> inNavLabel = true
                    "text" -> if (inNavLabel) {
                        inText = true
                        textBuf.clear()
                    }
                    "content" -> if (stack.isNotEmpty()) {
                        val src = attrs?.getValue("src").orEmpty()
                        if (stack.last().src.isEmpty()) stack.last().src = src
                    }
                }
            }

            override fun characters(ch: CharArray?, start: Int, length: Int) {
                if (inText && ch != null) textBuf.appendRange(ch, start, start + length)
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "text" -> if (inText) {
                        val t = normalizeWhitespace(textBuf)
                        if (t.isNotEmpty() && stack.isNotEmpty() && stack.last().title.isEmpty()) {
                            stack.last().title = t
                        }
                        inText = false
                    }
                    "navlabel" -> inNavLabel = false
                    "navpoint" -> if (stack.isNotEmpty()) {
                        stack.removeLast()
                    }
                }
            }
        }
        parseXmlSafe(xml, handler)
        return nodes.filter { it.title.isNotEmpty() }.map { ParsedTocRow(it.src, it.title, it.level) }
    }
}

internal data class ExtractedChapterContent(val title: String?, val blocks: List<EpubBlock>, val footnotes: Map<String, List<EpubBlock>> = emptyMap())

internal object ChapterXhtmlParser {
    private val SKIP_TAGS = setOf("script", "style", "head", "noscript", "title", "rp")
    private val BLOCK_TAGS = setOf(
        "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote", "pre", "dd", "dt", "div", "section", "article",
        "figure", "figcaption", "center", "aside", "header", "footer", "main", "nav", "summary", "details"
    )
    private val WRAPPER_TAGS = setOf(
        "blockquote", "div", "section", "article", "figure", "aside", "header", "footer", "main", "nav", "details", "center"
    )
    private val HEADING_TAGS = setOf("h1", "h2", "h3", "h4", "h5", "h6")
    private val INLINE_TAGS = setOf(
        "b", "strong", "i", "em", "u", "s", "del", "sup", "sub", "code", "a", "span",
        "mark", "small", "big", "ins", "abbr", "cite", "q", "kbd", "samp", "var", "font", "rt"
    )
    private const val DEFAULT_MARK_BG = 0x40FFD54FL

    /**
     * Removes a duplicated printed TOC only when the first chapter begins with an explicit
     * contents heading followed by a substantial consecutive run of linked entries.
     * Ordinary prose, a single link, and TOCs later in the book are left untouched.
     */
    internal fun stripLeadingToc(blocks: List<EpubBlock>): List<EpubBlock> {
        val titleIndex = blocks.indexOfFirst { it.plainText.isNotBlank() }
        if (titleIndex < 0) return blocks
        val title = blocks[titleIndex].plainText.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
        val isTocTitle = title in setOf("contents", "table of contents", "contents page", "toc", "目录", "目 录", "目次", "目錄")
        if (!isTocTitle) return blocks

        fun hasLinkedEntries(block: EpubBlock): Boolean = when (block) {
            is EpubBlock.Paragraph -> hasLinkedText(block.text, block.spans)
            is EpubBlock.Heading -> hasLinkedText(block.text, block.spans)
            is EpubBlock.ListItem -> hasLinkedText(block.text, block.spans)
            is EpubBlock.ContainerBox -> block.children.any(::hasLinkedEntries)
            else -> false
        }
        val rows = blocks.drop(titleIndex + 1).takeWhile { block ->
            block.plainText.isBlank() || hasLinkedEntries(block)
        }
        val linkedRows = rows.count { it.plainText.isNotBlank() && hasLinkedEntries(it) }
        return if (linkedRows >= 5) {
            val firstBodyIndex = titleIndex + 1 + rows.size
            val removedCodePoints = blocks.subList(titleIndex, firstBodyIndex).sumOf { it.codePointLength }
            blocks.take(titleIndex) + blocks.drop(firstBodyIndex).map { shiftBlockOffset(it, removedCodePoints) }
        } else {
            blocks
        }
    }

    private fun shiftBlockOffset(block: EpubBlock, delta: Int): EpubBlock = when (block) {
        is EpubBlock.Heading -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Paragraph -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.BlockQuote -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ListItem -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Preformatted -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ImageBlock -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Table -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.HorizontalRule -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ContainerBox -> block.copy(
            children = block.children.map { shiftBlockOffset(it, delta) },
            charOffset = (block.charOffset - delta).coerceAtLeast(0)
        )
        is EpubBlock.MediaPlaceholder -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
    }

    private fun hasLinkedText(text: String, spans: List<InlineSpan>): Boolean {
        if (text.isBlank()) return false
        val linkedLength = spans.asSequence()
            .filter { !it.href.isNullOrBlank() }
            .sumOf { (it.end - it.start).coerceAtLeast(0) }
        return linkedLength >= (text.length * 0.3f).toInt().coerceAtLeast(1)
    }

    fun parse(
        xhtml: String,
        chapterBase: String,
        chapterIndex: Int,
        stylesheet: CssStylesheet,
        readCss: (String) -> String?,
        cssSheetCache: MutableMap<String, CssStylesheet> = HashMap(),
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        // Collect per-chapter <link rel="stylesheet">, <style>, and @import sheets in document order
        var mergedCss = stylesheet
        val visitedCss = HashSet<String>()
        fun loadSheetWithImports(href: String, baseDir: String): CssStylesheet {
            val resolvedPath = EpubPackageParser.resolveEntryPath(baseDir, href)
            if (!visitedCss.add(resolvedPath)) return CssStylesheet()
            val sheet = cssSheetCache.getOrPut(resolvedPath) {
                val cssText = readCss(resolvedPath) ?: readCss(href)
                if (!cssText.isNullOrBlank()) CssStylesheet.parse(listOf(cssText))
                else CssStylesheet()
            }
            if (sheet.imports.isEmpty()) return sheet
            var combined = CssStylesheet()
            val sheetDir = resolvedPath.substringBeforeLast('/', "")
            for (imp in sheet.imports) {
                val imported = loadSheetWithImports(imp, sheetDir)
                if (imported.rules.isNotEmpty() || imported.fontFaces.isNotEmpty()) {
                    combined = combined.mergedWith(imported)
                }
            }
            return combined.mergedWith(sheet)
        }

        val headTagRegex = Regex("(?is)<link\\b[^>]+href\\s*=\\s*['\"]([^'\"]+\\.css)['\"][^>]*>|<style\\b[^>]*>(.*?)</style>")
        headTagRegex.findAll(xhtml).forEach { match ->
            val linkHref = match.groupValues[1]
            if (linkHref.isNotEmpty()) {
                val sheet = loadSheetWithImports(linkHref, chapterBase)
                if (sheet.rules.isNotEmpty() || sheet.fontFaces.isNotEmpty()) {
                    mergedCss = mergedCss.mergedWith(sheet)
                }
            } else {
                val styleBody = match.groupValues[2]
                if (styleBody.isNotBlank()) {
                    val inlineSheet = CssStylesheet.parse(listOf(styleBody))
                    for (imp in inlineSheet.imports) {
                        val imported = loadSheetWithImports(imp, chapterBase)
                        if (imported.rules.isNotEmpty() || imported.fontFaces.isNotEmpty()) {
                            mergedCss = mergedCss.mergedWith(imported)
                        }
                    }
                    if (inlineSheet.rules.isNotEmpty() || inlineSheet.fontFaces.isNotEmpty()) {
                        mergedCss = mergedCss.mergedWith(inlineSheet)
                    }
                }
            }
        }

        // Pre-extract <title> from <head> as fallback
        val headTitle = Regex("(?is)<title[^>]*>(.*?)</title>").find(xhtml)
            ?.groupValues?.getOrNull(1)
            ?.let(::decodeHtmlEntities)
            ?.let(::normalizeWhitespace)
            ?.takeIf(String::isNotBlank)

        val handler = ChapterHandler(chapterIndex, mergedCss, resolveImagePath)
        val ok = parseXmlSafe(xhtml, handler, htmlCompat = true)
        if (ok == null || handler.blocks.isEmpty()) {
            if (ok == null) {
                EpubDiagnostics.record("chapter-$chapterIndex", "xhtml", "SAX 解析失败，降级为纯文本解析")
            }
            return parseFallback(xhtml, headTitle, chapterIndex, resolveImagePath)
        }
        return ExtractedChapterContent(
            title = handler.firstHeading ?: headTitle,
            blocks = handler.blocks,
            footnotes = handler.footnotes
        )
    }

    private fun parseFallback(
        xhtml: String,
        headTitle: String?,
        chapterIndex: Int,
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        val cleaned = xhtml
            .replace(Regex("(?is)<head[^>]*>.*?</head>"), " ")
            .replace(Regex("(?is)<(script|style|noscript|rp)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|h[1-6]|li|blockquote|tr|section|article)>"), "\n")

        val blocks = mutableListOf<EpubBlock>()
        var charOffset = 0
        var blockIdx = 0

        val anchorRegex = Regex("(?is)<[^>]+?(?:\\bid|\\bname)\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>")
        cleaned.split(Regex("\\n+")).forEach { rawSegment ->
            val anchors = anchorRegex.findAll(rawSegment)
                .map { it.groupValues[1].trim() }
                .filter(String::isNotEmpty)
                .toSet()
            val text = normalizeWhitespace(decodeHtmlEntities(rawSegment.replace(Regex("(?is)<[^>]+>"), " ")))
            if (text.isNotEmpty()) {
                val block = EpubBlock.Paragraph(
                    id = "c$chapterIndex-b${blockIdx++}",
                    text = text,
                    anchorIds = anchors,
                    charOffset = charOffset
                )
                blocks += block
                charOffset += block.codePointLength
            }
        }
        return ExtractedChapterContent(headTitle, blocks)
    }

    private class CellBuilder(
        val tag: String,
        val colspan: Int,
        val rowspan: Int,
        val isHeader: Boolean,
        val style: BlockStyle,
        val verticalAlign: String = "middle"
    ) {
        val blocks = mutableListOf<EpubBlock>()
    }

    private class TableBuilder {
        val rows = mutableListOf<EpubTableRow>()
        var caption: String? = null
        var inHeaderSection = false
        var currentRow = mutableListOf<EpubTableCell>()
        var rowIsHeader = false
    }

    private class ChapterHandler(
        private val chapterIndex: Int,
        private val stylesheet: CssStylesheet,
        private val resolveImagePath: (String) -> String?
    ) : DefaultHandler() {
        val blocks = mutableListOf<EpubBlock>()
        val footnotes = LinkedHashMap<String, List<EpubBlock>>()
        private val footnoteTextSeen = HashSet<String>()
        var firstHeading: String? = null

        // Footnote collection state (collected BEFORE hidden-element skipping)
        private var footnoteCaptureDepth = 0
        private var footnoteCaptureId: String? = null
        private val footnoteCaptureBlocks = mutableListOf<EpubBlock>()
        private var inDuokanFootnoteListDepth = 0

        // Container box stack (div/section/article/aside/figure with visible bg/border)
        private class ContainerFrame(
            val tag: String,
            val depth: Int,
            val style: BlockStyle,
            val anchors: Set<String>,
            val startOffset: Int,
            val children: MutableList<EpubBlock> = mutableListOf()
        )
        private val containerStack = ArrayDeque<ContainerFrame>()

        // Blank spacer tracking (max 2 consecutive)
        private var consecutiveBlankSpacers = 0
        private var currentParagraphHadBreakOrNbsp = false
        private var currentBlockIsCaption = false

        // Ruby state (<ruby>base<rt>annotation</rt></ruby>)
        private var inRuby = false
        private var inRt = false
        private var rubyBaseStart = 0
        private val rtBuffer = StringBuilder()

        // MathML isolation state
        private var mathDepth = 0

        // Inline display:block span tracking
        private val displayBlockSpanStack = ArrayDeque<String>()

        private val elementStack = mutableListOf<CssStylesheet.ElementNode>()
        private val childrenByParentDepth = HashMap<Int, MutableList<CssStylesheet.ElementNode>>()
        private val wrapperIndentStack = ArrayDeque<Float>()
        private var blockquoteDepth = 0
        private var centerDepth = 0
        private var skipDepth = 0
        private var hiddenDepth = 0
        private val hiddenElementStack = ArrayDeque<String>()
        private var charOffset = 0
        private var blockCounter = 0

        private var activeBlockTag: String? = null
        private var activeBlockStyle: BlockStyle = BlockStyle()
        private var activeAnchors = mutableSetOf<String>()
        private val inlineText = StringBuilder()
        private val activeSpans = mutableListOf<InlineSpan>()
        private val openSpanStack = ArrayDeque<OpenSpan>()
        private val listCounters = ArrayDeque<Int?>() // null = ul, int = ol counter
        private var pendingListMarker: Pair<String, Int>? = null
        private var liDepth = 0

        // Table state machine (stacked so nested tables & cells never clobber each other)
        private val tableStack = ArrayDeque<TableBuilder>()
        private val cellStack = ArrayDeque<CellBuilder>()
        private val activeCell: CellBuilder? get() = cellStack.lastOrNull()
        private val cellTag: String? get() = activeCell?.tag

        private data class OpenSpan(
            val tag: String,
            val start: Int,
            val bold: Boolean = false,
            val italic: Boolean = false,
            val underline: Boolean = false,
            val strikethrough: Boolean = false,
            val superscript: Boolean = false,
            val subscript: Boolean = false,
            val monospace: Boolean = false,
            val colorArgb: Long? = null,
            val backgroundArgb: Long? = null,
            val fontScale: Float = 1f,
            val href: String? = null,
            val letterSpacingEm: Float = 0f,
            val smallCaps: Boolean = false,
            val textTransform: String? = null,
            val footnoteId: String? = null,
            val footnoteText: String? = null,
            val isFootnoteRef: Boolean = false,
            val rubyText: String? = null,
            val emphasisDot: Boolean = false
        ) {
            fun hasVisualEffect(): Boolean =
                bold || italic || underline || strikethrough || superscript || subscript ||
                    monospace || colorArgb != null || backgroundArgb != null ||
                    fontScale != 1f || href != null || letterSpacingEm != 0f ||
                    smallCaps || textTransform != null || isFootnoteRef ||
                    rubyText != null || emphasisDot
        }

        private fun currentWrapperIndent(): Float = wrapperIndentStack.sum()

        private fun appendBlock(block: EpubBlock) {
            val isBlank = block is EpubBlock.Paragraph && block.isBlankSpacer
            if (!isBlank) consecutiveBlankSpacers = 0

            val cell = activeCell
            if (cell != null) {
                cell.blocks += block
            } else if (footnoteCaptureDepth > 0) {
                footnoteCaptureBlocks += block
            } else if (containerStack.isNotEmpty()) {
                containerStack.last().children += block
            } else {
                blocks += block
                charOffset += block.codePointLength
            }
        }

        private fun hasVisibleBox(style: BlockStyle): Boolean {
            if (style.backgroundColorArgb != null && ((style.backgroundColorArgb ushr 24) and 0xFFL) >= 0x10L) {
                return true
            }
            return style.borderStyle != BorderStyle.NONE && (
                style.borderWidthEm > 0f ||
                    style.borderTopWidthEm > 0f ||
                    style.borderRightWidthEm > 0f ||
                    style.borderBottomWidthEm > 0f ||
                    style.borderLeftWidthEm > 0f
                )
        }

        private fun storeFootnote(id: String, content: List<EpubBlock>) {
            val cleanId = id.trim()
            if (cleanId.isEmpty() || content.isEmpty()) return
            if (footnotes.containsKey(cleanId)) return
            val normalizedText = content.joinToString(" ") { it.plainText }.trim().replace(Regex("\\s+"), " ")
            if (normalizedText.isNotEmpty() && !footnoteTextSeen.add(normalizedText)) return
            footnotes[cleanId] = content
        }

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                skipDepth++
                return
            }
            if (skipDepth > 0) return
            if (mathDepth > 0) {
                mathDepth++
                return
            }
            if (hiddenDepth > 0 && footnoteCaptureDepth == 0) {
                hiddenDepth++
                hiddenElementStack.addLast(name)
                return
            }

            val idAttr = attrs?.getValue("id")?.takeIf(String::isNotBlank)
            val nameAttr = if (name == "a") attrs?.getValue("name")?.takeIf(String::isNotBlank) else null
            val classAttr = attrs?.getValue("class").orEmpty()
                .split(Regex("\\s+")).filter(String::isNotBlank).toSet()
            val styleAttr = attrs?.getValue("style")
            val hasHiddenAttr = attrs?.getValue("hidden") != null
            val attrMap = if (attrs != null && attrs.length > 0) {
                LinkedHashMap<String, String>(attrs.length).also { map ->
                    for (idx in 0 until attrs.length) {
                        val key = (attrs.getLocalName(idx).takeUnless { it.isNullOrEmpty() } ?: attrs.getQName(idx))
                            .lowercase(Locale.ROOT)
                        map[key] = attrs.getValue(idx).orEmpty()
                    }
                }
            } else emptyMap()

            val parentDepth = elementStack.size
            val siblings = childrenByParentDepth.getOrPut(parentDepth) { mutableListOf() }
            val isFirstChild = siblings.isEmpty()
            val isFirstOfType = siblings.none { it.tag == name }
            val prevSibling = siblings.lastOrNull()
            val siblingIndex = siblings.size

            val node = CssStylesheet.ElementNode(
                tag = name,
                id = idAttr,
                classes = classAttr,
                inlineStyle = styleAttr,
                attributes = attrMap,
                isFirstChild = isFirstChild,
                isFirstOfType = isFirstOfType,
                prevSibling = prevSibling,
                siblingsList = siblings,
                siblingIndex = siblingIndex
            )
            siblings += node
            elementStack += node

            val resolvedDecls = stylesheet.resolveDeclarations(elementStack)
            val ownDecls = stylesheet.resolveAuthorOwnDeclarations(elementStack)

            // Collect explicit footnotes BEFORE hidden-element skipping (Section 3.3)
            val epubType = (attrMap["epub:type"] ?: attrMap["type"]).orEmpty().lowercase(Locale.ROOT)
            val roleAttr = attrMap["role"].orEmpty().lowercase(Locale.ROOT)
            val isDuokanFnList = name == "ol" && "duokan-footnote-content" in classAttr
            if (isDuokanFnList) {
                inDuokanFootnoteListDepth++
            }
            val isSemanticFootnote = epubType.split(Regex("\\s+")).any { it == "footnote" } ||
                roleAttr.split(Regex("\\s+")).any { it == "doc-footnote" } ||
                classAttr.any { it.lowercase(Locale.ROOT) in setOf("footnote", "footnotes", "footnote-content") }
            val isEpub3Footnote = name in setOf("aside", "div", "li") && isSemanticFootnote
            val isDuokanFootnoteItem = name == "li" && inDuokanFootnoteListDepth > 0
            if (footnoteCaptureDepth > 0) {
                footnoteCaptureDepth++
            } else if ((isEpub3Footnote || isDuokanFootnoteItem) && idAttr != null) {
                flushBlock()
                footnoteCaptureDepth = 1
                footnoteCaptureId = idAttr
                footnoteCaptureBlocks.clear()
            }

            // MathML isolation: prefer altimg, then alttext (Section 3.7)
            if (name == "math") {
                val altImg = attrs?.getValue("altimg")?.takeIf(String::isNotBlank)?.let(resolveImagePath)
                val altText = attrs?.getValue("alttext")?.takeIf(String::isNotBlank)
                if (altImg != null) {
                    flushBlock()
                    appendBlock(
                        EpubBlock.ImageBlock(
                            id = "c$chapterIndex-b${blockCounter++}",
                            entryPath = altImg,
                            alt = altText.orEmpty(),
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                    )
                    activeAnchors.clear()
                } else if (altText != null) {
                    if (activeBlockTag == null) activeBlockTag = "p"
                    inlineText.append(altText)
                }
                mathDepth = 1
                return
            }

            // Audio/Video placeholder (Section 2 / P2)
            if (name == "audio" || name == "video") {
                flushBlock()
                val label = if (name == "audio") "音频内容（暂不支持播放）" else "视频内容（暂不支持播放）"
                appendBlock(
                    EpubBlock.MediaPlaceholder(
                        id = "c$chapterIndex-b${blockCounter++}",
                        mediaKind = name,
                        label = label,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset
                    )
                )
                activeAnchors.clear()
                skipDepth++
                return
            }

            // Skip hidden elements ONLY when not collecting a footnote
            val isDisplayNone = resolvedDecls["display"]?.trim()?.equals("none", ignoreCase = true) == true
            val isVisibilityHidden = resolvedDecls["visibility"]?.trim()?.equals("hidden", ignoreCase = true) == true
            val tocSemantic = epubType.split(Regex("\\s+")).any { it == "toc" } ||
                roleAttr.split(Regex("\\s+")).any { it == "doc-toc" }
            val tocClass = classAttr.any {
                it.lowercase(Locale.ROOT) in setOf("toc", "table-of-contents", "tableofcontents", "toc-list", "toc-container", "contents-nav")
            }
            // The app already exposes a dedicated TOC screen. Suppress only explicitly marked
            // navigation containers, never ordinary chapter headings or prose mentioning contents.
            val isDedicatedTocNav = name in setOf("nav", "div", "section", "ol", "ul") &&
                (tocSemantic || tocClass)
            if (footnoteCaptureDepth == 0 &&
                (hasHiddenAttr || isDisplayNone || isVisibilityHidden || isDedicatedTocNav)
            ) {
                hiddenDepth = 1
                hiddenElementStack.addLast(name)
                return
            }

            if (idAttr != null) activeAnchors += idAttr
            if (nameAttr != null) activeAnchors += nameAttr

            when (name) {
                "table" -> {
                    flushBlock()
                    tableStack.addLast(TableBuilder())
                }
                "thead" -> tableStack.lastOrNull()?.inHeaderSection = true
                "tbody", "tfoot" -> tableStack.lastOrNull()?.inHeaderSection = false
                "caption" -> {
                    flushBlock()
                    activeBlockTag = "caption"
                }
                "tr" -> {
                    flushBlock()
                    val t = tableStack.lastOrNull()
                    if (t != null) {
                        t.currentRow = mutableListOf()
                        t.rowIsHeader = t.inHeaderSection
                    }
                }
                "td", "th" -> {
                    flushBlock()
                    val isHeader = name == "th" || tableStack.lastOrNull()?.rowIsHeader == true
                    val colspan = attrs?.getValue("colspan")?.toIntOrNull()?.coerceIn(1, 12) ?: 1
                    val rowspan = attrs?.getValue("rowspan")?.toIntOrNull()?.coerceIn(1, 12) ?: 1
                    val htmlAlign = parseHtmlAlign(attrs?.getValue("align"))
                    val valign = (resolvedDecls["vertical-align"] ?: attrs?.getValue("valign") ?: "middle")
                        .trim().lowercase(Locale.ROOT)
                    val base = BlockStyle(
                        bold = isHeader,
                        textAlign = htmlAlign ?: if (isHeader) TextAlignMode.CENTER else TextAlignMode.START,
                        marginBottomEm = 0f
                    )
                    val cellStyle = stylesheet.applyToBlockStyle(base, resolvedDecls)
                    cellStack.addLast(CellBuilder(name, colspan, rowspan, isHeader, cellStyle, valign))
                    activeBlockTag = name
                    activeBlockStyle = cellStyle
                }
                "ul" -> listCounters.addLast(null)
                "ol" -> listCounters.addLast(0)
                "br" -> {
                    currentParagraphHadBreakOrNbsp = true
                    if (activeBlockTag != null || cellTag != null) inlineText.append('\n')
                }
                "ruby" -> {
                    inRuby = true
                    rubyBaseStart = inlineText.length
                }
                "rt" -> {
                    if (inRuby) {
                        inRt = true
                        rtBuffer.clear()
                    }
                }
                "hr" -> {
                    flushBlock()
                    val style = stylesheet.applyToBlockStyle(
                        BlockStyle(marginTopEm = 0.8f, marginBottomEm = 0.8f),
                        resolvedDecls
                    )
                    appendBlock(
                        EpubBlock.HorizontalRule(
                            id = "c$chapterIndex-b${blockCounter++}",
                            style = style,
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                    )
                    activeAnchors.clear()
                }
                "img", "image" -> {
                    val src = attrs?.getValue("src")
                        ?: attrs?.getValue("http://www.w3.org/1999/xlink", "href")
                        ?: attrs?.getValue("xlink:href")
                        ?: attrs?.getValue("href")
                    if (!src.isNullOrBlank()) {
                        val resolved = resolveImagePath(src)
                        if (resolved != null) {
                            val alt = attrs?.getValue("alt").orEmpty()
                            val isZhangyueFootnote = "zhangyue-footnote" in classAttr && alt.isNotBlank()
                            val (widthRatio, aspectHint) = parseImageDimensions(attrs, resolvedDecls)
                            val (inlineWEm, inlineHEm) = parseInlineImageSizeEm(attrs, resolvedDecls, isZhangyueFootnote)
                            val vAlign = resolvedDecls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
                            val isSmallInline = isZhangyueFootnote || isInlineImage(attrs, resolvedDecls, classAttr)
                            val inInlineContext = activeBlockTag != null && (inlineText.isNotEmpty() || isSmallInline)
                            val isFloatedBlock = resolvedDecls["float"]?.trim()?.lowercase(Locale.ROOT) in setOf("left", "right") && !isSmallInline
                            if (isZhangyueFootnote) {
                                val fnId = idAttr ?: "zy-fn-${blockCounter++}"
                                storeFootnote(
                                    fnId,
                                    listOf(
                                        EpubBlock.Paragraph(
                                            id = "$fnId-p0",
                                            text = alt.trim(),
                                            style = BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.25f)
                                        )
                                    )
                                )
                                val startIdx = inlineText.length
                                inlineText.append('\uFFFC')
                                activeSpans += InlineSpan(
                                    start = startIdx,
                                    end = startIdx + 1,
                                    inlineImagePath = resolved,
                                    inlineImageAspect = aspectHint ?: 1f,
                                    imageWidthEm = inlineWEm ?: 1f,
                                    imageHeightEm = inlineHEm ?: 1f,
                                    verticalAlign = vAlign ?: "middle",
                                    footnoteId = fnId,
                                    footnoteText = alt.trim(),
                                    isFootnoteRef = true
                                )
                            } else if (inInlineContext && isSmallInline && !isFloatedBlock) {
                                val startIdx = inlineText.length
                                inlineText.append('\uFFFC')
                                activeSpans += InlineSpan(
                                    start = startIdx,
                                    end = startIdx + 1,
                                    inlineImagePath = resolved,
                                    inlineImageAspect = aspectHint,
                                    imageWidthEm = inlineWEm,
                                    imageHeightEm = inlineHEm ?: 1f,
                                    verticalAlign = vAlign ?: "baseline"
                                )
                            } else {
                                flushBlock()
                                val style = stylesheet.applyToBlockStyle(
                                    BlockStyle(textAlign = TextAlignMode.CENTER, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                                    resolvedDecls
                                )
                                appendBlock(
                                    EpubBlock.ImageBlock(
                                        id = "c$chapterIndex-b${blockCounter++}",
                                        entryPath = resolved,
                                        alt = alt,
                                        widthRatio = widthRatio,
                                        aspectHint = aspectHint,
                                        style = style,
                                        anchorIds = activeAnchors.toSet(),
                                        charOffset = charOffset
                                    )
                                )
                                activeAnchors.clear()
                            }
                        }
                    }
                }
                in BLOCK_TAGS -> {
                    if (inlineText.isNotEmpty()) flushBlock()
                    if (name == "blockquote") blockquoteDepth++
                    if (name == "center") centerDepth++
                    if (name in WRAPPER_TAGS) {
                        val ml = resolvedDecls["margin-left"]?.let(CssStylesheet::parseEm)?.coerceIn(0f, 3f) ?: 0f
                        val pl = resolvedDecls["padding-left"]?.let(CssStylesheet::parseEm)?.coerceIn(0f, 2f) ?: 0f
                        wrapperIndentStack.addLast(ml + pl)
                    }
                    if (name == "li") {
                        liDepth++
                        if (listCounters.isNotEmpty()) {
                            val top = listCounters.last()
                            if (top != null) {
                                listCounters.removeLast()
                                listCounters.addLast(top + 1)
                            }
                        }
                        val depth = (listCounters.size - 1).coerceAtLeast(0)
                        val counter = listCounters.lastOrNull()
                        val marker = formatListMarker(counter, resolvedDecls["list-style-type"], depth)
                        pendingListMarker = marker to depth
                    }
                    if (name == "figcaption" ||
                        "duokan-image-maintitle" in classAttr ||
                        "duokan-image-subtitle" in classAttr
                    ) {
                        currentBlockIsCaption = true
                    }
                    val classHeadingLevel = when {
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("chapter-title", "chaptertitle", "title", "heading") } -> 2
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("chapter-heading", "chapterhead") } -> 1
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("subtitle", "sub-title", "section-title") } -> 3
                        else -> null
                    }
                    val semanticHeadingLevel = when {
                        name in HEADING_TAGS -> name.substring(1).toIntOrNull()
                        roleAttr == "heading" -> (attrMap["aria-level"]?.toIntOrNull() ?: 2).coerceIn(1, 6)
                        else -> classHeadingLevel
                    }
                    val styleTag = semanticHeadingLevel?.let { "h$it" } ?: name
                    activeBlockTag = styleTag
                    val htmlAlign = parseHtmlAlign(attrs?.getValue("align"))
                    val base = defaultStyleForTag(styleTag).let { b ->
                        when {
                            htmlAlign != null -> b.copy(textAlign = htmlAlign)
                            centerDepth > 0 -> b.copy(textAlign = TextAlignMode.CENTER)
                            else -> b
                        }
                    }
                    val cascadeDecls = if (styleTag in HEADING_TAGS && "font-size" !in ownDecls) {
                        resolvedDecls.filterKeys { it != "font-size" }
                    } else {
                        resolvedDecls
                    }
                    val computedStyle = stylesheet.applyToBlockStyle(base, cascadeDecls)
                        .let { st ->
                            val extraIndent = if (name in WRAPPER_TAGS) 0f else currentWrapperIndent()
                            st.copy(
                                marginLeftEm = (st.marginLeftEm + extraIndent).coerceIn(-3f, 6f),
                                quoteDepth = if (name == "blockquote") blockquoteDepth else maxOf(st.quoteDepth, blockquoteDepth)
                            )
                        }
                    activeBlockStyle = computedStyle
                    // Wrap container elements with visible background or border into ContainerBox (Section 3.6)
                    if (name in setOf("div", "section", "article", "aside", "figure") &&
                        footnoteCaptureDepth == 0 && activeCell == null && hasVisibleBox(computedStyle)
                    ) {
                        containerStack.addLast(
                            ContainerFrame(
                                tag = name,
                                depth = elementStack.size,
                                style = computedStyle,
                                anchors = activeAnchors.toSet(),
                                startOffset = charOffset
                            )
                        )
                        activeAnchors.clear()
                    }
                }
                in INLINE_TAGS -> {
                    val color = resolvedDecls["color"]?.let(CssStylesheet::parseColorArgb)
                        ?: if (name == "font") attrs?.getValue("color")?.let(CssStylesheet::parseColorArgb) else null
                    val bgColor = resolvedDecls["background-color"]?.let(CssStylesheet::parseColorArgb)
                        ?: if (name == "mark") DEFAULT_MARK_BG else null
                    val isBold = name == "b" || name == "strong" ||
                        resolvedDecls["font-weight"]?.let { it == "bold" || it == "bolder" || (it.toIntOrNull() ?: 0) >= 600 } == true
                    val isItalic = name == "i" || name == "em" || name == "abbr" || name == "cite" || name == "q" ||
                        resolvedDecls["font-style"]?.let { it == "italic" || it == "oblique" } == true
                    val textDeco = resolvedDecls["text-decoration"].orEmpty()
                    val isUnderline = name == "u" || name == "ins" || textDeco.contains("underline", ignoreCase = true)
                    val isStrike = name == "s" || name == "del" || textDeco.contains("line-through", ignoreCase = true)
                    val isMono = name == "code" || name == "kbd" || name == "samp" || name == "var" ||
                        resolvedDecls["font-family"]?.lowercase(Locale.ROOT)?.let {
                            it.contains("monospace") || it.contains("courier") || it.contains("consolas")
                        } == true
                    val vAlign = resolvedDecls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
                    val isSup = name == "sup" || name == "rt" || vAlign == "super"
                    val isSub = name == "sub" || vAlign == "sub"
                    val isDisplayBlock = ownDecls["display"]?.trim()?.equals("block", ignoreCase = true) == true
                    if (isDisplayBlock) {
                        if (inlineText.isNotEmpty() && inlineText.last() != '\n') inlineText.append('\n')
                        displayBlockSpanStack.addLast(name)
                    }
                    // Fix Bug #1: read font-size ONLY from ownDecls so inherited parent font-size is NOT multiplied twice.
                    val fontScale = when (name) {
                        "rt" -> 0.5f
                        "small" -> 0.85f
                        "big" -> 1.15f
                        "sup", "sub" -> 0.72f
                        else -> {
                            val baseScale = ownDecls["font-size"]?.let { CssStylesheet.parseScale(it, 1f) }?.coerceIn(0.2f, 6.0f) ?: 1f
                            if (isSup || isSub) minOf(baseScale, 0.72f) else baseScale
                        }
                    }
                    val letterSpacing = resolvedDecls["letter-spacing"]?.let(CssStylesheet::parseEm)?.coerceIn(-0.1f, 0.5f) ?: 0f
                    val smallCaps = resolvedDecls["font-variant"]?.contains("small-caps", ignoreCase = true) == true
                    val textTransform = resolvedDecls["text-transform"]?.trim()?.lowercase(Locale.ROOT)
                        ?.takeIf { it in setOf("uppercase", "lowercase", "capitalize") }
                    val emphasisVal = (resolvedDecls["text-emphasis"]
                        ?: resolvedDecls["text-emphasis-style"]
                        ?: resolvedDecls["-webkit-text-emphasis"]
                        ?: resolvedDecls["-webkit-text-emphasis-style"])?.lowercase(Locale.ROOT)
                    val hasEmphasisDot = emphasisVal != null && !emphasisVal.contains("none") && (
                        emphasisVal.contains("dot") || emphasisVal.contains("circle") ||
                            emphasisVal.contains("sesame") || emphasisVal.contains("triangle") ||
                            emphasisVal.contains("filled") || emphasisVal.contains("open")
                        )
                    val href = if (name == "a") attrs?.getValue("href") else null
                    val isFnRef = name == "a" && (
                        epubType.contains("noteref") ||
                            roleAttr.contains("doc-noteref") ||
                            "duokan-footnote" in classAttr ||
                            "noteref" in classAttr
                        )
                    val fnId = if (isFnRef) href?.substringAfter('#', "")?.takeIf(String::isNotBlank) ?: idAttr else null
                    openSpanStack.addLast(
                        OpenSpan(
                            tag = name,
                            start = inlineText.length,
                            bold = isBold,
                            italic = isItalic,
                            underline = isUnderline,
                            strikethrough = isStrike,
                            superscript = isSup || isFnRef,
                            subscript = isSub,
                            monospace = isMono,
                            colorArgb = color,
                            backgroundArgb = bgColor,
                            fontScale = if (isFnRef) minOf(fontScale, 0.78f) else fontScale,
                            href = href,
                            letterSpacingEm = letterSpacing,
                            smallCaps = smallCaps,
                            textTransform = textTransform,
                            footnoteId = fnId,
                            isFootnoteRef = isFnRef,
                            emphasisDot = hasEmphasisDot
                        )
                    )
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (skipDepth > 0 || mathDepth > 0 || (hiddenDepth > 0 && footnoteCaptureDepth == 0) || ch == null) return
            if (inRt) {
                rtBuffer.appendRange(ch, start, start + length)
                return
            }
            for (i in start until start + length) {
                if (ch[i] == '\u00A0') {
                    currentParagraphHadBreakOrNbsp = true
                    break
                }
            }
            inlineText.appendRange(ch, start, start + length)
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                if (skipDepth > 0) skipDepth--
                return
            }
            if (skipDepth > 0) return
            if (mathDepth > 0) {
                mathDepth--
                if (mathDepth == 0 && elementStack.isNotEmpty()) {
                    childrenByParentDepth.remove(elementStack.size)
                    elementStack.removeAt(elementStack.lastIndex)
                }
                return
            }
            if (hiddenDepth > 0 && footnoteCaptureDepth == 0) {
                hiddenDepth--
                if (hiddenElementStack.isNotEmpty()) hiddenElementStack.removeLast()
                if (elementStack.isNotEmpty()) {
                    childrenByParentDepth.remove(elementStack.size)
                    elementStack.removeAt(elementStack.lastIndex)
                }
                return
            }
            if (name == "rt" && inRt) {
                val rtText = rtBuffer.toString().trim()
                rtBuffer.clear()
                inRt = false
                if (rtText.isNotEmpty() && inlineText.length > rubyBaseStart) {
                    activeSpans += InlineSpan(
                        start = rubyBaseStart,
                        end = inlineText.length,
                        rubyText = rtText
                    )
                }
            }
            if (name == "ruby" && inRuby) {
                inRuby = false
            }

            // Robust span closing: pop from top down to the first matching tag
            if (openSpanStack.isNotEmpty() && openSpanStack.any { it.tag == name }) {
                val end = inlineText.length
                while (openSpanStack.isNotEmpty()) {
                    val span = openSpanStack.removeLast()
                    if (end > span.start && span.hasVisualEffect()) {
                        activeSpans += InlineSpan(
                            start = span.start,
                            end = end,
                            bold = span.bold,
                            italic = span.italic,
                            underline = span.underline,
                            strikethrough = span.strikethrough,
                            superscript = span.superscript,
                            subscript = span.subscript,
                            monospace = span.monospace,
                            colorArgb = span.colorArgb,
                            backgroundArgb = span.backgroundArgb,
                            fontScale = span.fontScale,
                            href = span.href,
                            letterSpacingEm = span.letterSpacingEm,
                            smallCaps = span.smallCaps,
                            textTransform = span.textTransform,
                            footnoteId = span.footnoteId,
                            footnoteText = span.footnoteText,
                            isFootnoteRef = span.isFootnoteRef,
                            rubyText = span.rubyText,
                            emphasisDot = span.emphasisDot
                        )
                    }
                    if (span.tag == name) break
                }
                if (displayBlockSpanStack.isNotEmpty() && displayBlockSpanStack.last() == name) {
                    displayBlockSpanStack.removeLast()
                    if (inlineText.isNotEmpty() && inlineText.last() != '\n') inlineText.append('\n')
                }
            }

            when (name) {
                "td", "th" -> {
                    flushBlock()
                    val cell = cellStack.removeLastOrNull()
                    if (cell != null) {
                        val textBuilder = StringBuilder()
                        val mergedSpans = mutableListOf<InlineSpan>()
                        for (b in cell.blocks) {
                            val pt = b.plainText
                            if (pt.isBlank()) continue
                            if (textBuilder.isNotEmpty()) textBuilder.append('\n')
                            val baseOff = textBuilder.length
                            textBuilder.append(pt)
                            val bSpans = when (b) {
                                is EpubBlock.Paragraph -> b.spans
                                is EpubBlock.Heading -> b.spans
                                is EpubBlock.BlockQuote -> b.spans
                                is EpubBlock.ListItem -> b.spans
                                else -> emptyList()
                            }
                            for (sp in bSpans) {
                                mergedSpans += sp.copy(
                                    start = (sp.start + baseOff).coerceIn(0, textBuilder.length),
                                    end = (sp.end + baseOff).coerceIn(0, textBuilder.length)
                                )
                            }
                        }
                        val combinedText = textBuilder.toString()
                        tableStack.lastOrNull()?.currentRow?.add(
                            EpubTableCell(
                                text = combinedText,
                                spans = mergedSpans,
                                style = cell.style,
                                colspan = cell.colspan,
                                rowspan = cell.rowspan,
                                isHeader = cell.isHeader,
                                blocks = cell.blocks.toList(),
                                verticalAlign = cell.verticalAlign
                            )
                        )
                    }
                    activeBlockTag = cellStack.lastOrNull()?.tag
                    activeBlockStyle = cellStack.lastOrNull()?.style ?: BlockStyle()
                }
                "tr" -> {
                    tableStack.lastOrNull()?.let { t ->
                        if (t.currentRow.isNotEmpty()) {
                            t.rows += EpubTableRow(t.currentRow.toList(), t.rowIsHeader)
                            t.currentRow.clear()
                        }
                    }
                }
                "table" -> {
                    flushBlock()
                    val t = tableStack.removeLastOrNull()
                    if (t != null && t.rows.isNotEmpty()) {
                        val tableStyle = stylesheet.applyToBlockStyle(
                            BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                            stylesheet.resolveDeclarations(elementStack)
                        )
                        val tableBlock = EpubBlock.Table(
                            id = "c$chapterIndex-b${blockCounter++}",
                            caption = t.caption,
                            rows = t.rows,
                            style = tableStyle,
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                        appendBlock(tableBlock)
                        activeAnchors.clear()
                    }
                }
                in BLOCK_TAGS -> {
                    flushBlock()
                    if (name == "li") {
                        if (liDepth > 0) liDepth--
                        pendingListMarker = null
                    }
                    if (name == "blockquote" && blockquoteDepth > 0) blockquoteDepth--
                    if (name == "center" && centerDepth > 0) centerDepth--
                    if (name in WRAPPER_TAGS && wrapperIndentStack.isNotEmpty()) wrapperIndentStack.removeLast()
                }
                "caption" -> flushBlock()
            }

            if (containerStack.isNotEmpty() && containerStack.last().depth == elementStack.size) {
                flushBlock()
                val frame = containerStack.removeLast()
                if (frame.children.isNotEmpty()) {
                    val box = EpubBlock.ContainerBox(
                        id = "c$chapterIndex-b${blockCounter++}",
                        children = frame.children.toList(),
                        style = frame.style,
                        anchorIds = frame.anchors,
                        charOffset = frame.startOffset
                    )
                    appendBlock(box)
                }
            }
            if (footnoteCaptureDepth > 0) {
                footnoteCaptureDepth--
                if (footnoteCaptureDepth == 0) {
                    flushBlock()
                    val fnId = footnoteCaptureId
                    if (fnId != null && footnoteCaptureBlocks.isNotEmpty()) {
                        storeFootnote(fnId, footnoteCaptureBlocks.toList())
                    }
                    footnoteCaptureId = null
                    footnoteCaptureBlocks.clear()
                }
            }
            if (name == "ol" && inDuokanFootnoteListDepth > 0) {
                inDuokanFootnoteListDepth--
            }
            if ((name == "ul" || name == "ol") && listCounters.isNotEmpty()) listCounters.removeLast()
            if (elementStack.isNotEmpty()) {
                childrenByParentDepth.remove(elementStack.size)
                elementStack.removeAt(elementStack.lastIndex)
            }
        }

        private fun settleAllOpenSpans() {
            val end = inlineText.length
            while (openSpanStack.isNotEmpty()) {
                val span = openSpanStack.removeLast()
                if (end > span.start && span.hasVisualEffect()) {
                    activeSpans += InlineSpan(
                        start = span.start,
                        end = end,
                        bold = span.bold,
                        italic = span.italic,
                        underline = span.underline,
                        strikethrough = span.strikethrough,
                        superscript = span.superscript,
                        subscript = span.subscript,
                        monospace = span.monospace,
                        colorArgb = span.colorArgb,
                        backgroundArgb = span.backgroundArgb,
                        fontScale = span.fontScale,
                        href = span.href,
                        letterSpacingEm = span.letterSpacingEm,
                        smallCaps = span.smallCaps,
                        textTransform = span.textTransform,
                        footnoteId = span.footnoteId,
                        footnoteText = span.footnoteText,
                        isFootnoteRef = span.isFootnoteRef,
                        rubyText = span.rubyText,
                        emphasisDot = span.emphasisDot
                    )
                }
            }
        }

        private fun flushBlock() {
            settleAllOpenSpans()
            val raw = inlineText.toString()
            val tag = activeBlockTag ?: "p"
            val preservePre = tag == "pre"

            val (text, spans) = if (preservePre) {
                raw.trim('\r', '\n') to emptyList()
            } else {
                normalizeWithSpans(raw, activeSpans)
            }

            inlineText.clear()
            activeSpans.clear()
            openSpanStack.clear()

            if (tag == "caption") {
                if (text.isNotEmpty()) {
                    tableStack.lastOrNull()?.caption = text
                }
                activeBlockTag = null
                activeBlockStyle = BlockStyle()
                return
            }

            if (text.isNotEmpty()) {
                val blockId = "c$chapterIndex-b${blockCounter++}"
                val anchors = activeAnchors.toSet()
                activeAnchors.clear()
                val resolvedBlockStyle = if (footnoteCaptureDepth > 0) {
                    activeBlockStyle.copy(
                        fontSizeScale = activeBlockStyle.fontSizeScale.coerceAtMost(StylePolicy.FOOTNOTE_SCALE)
                    )
                } else activeBlockStyle

                val block: EpubBlock = when {
                    tag in HEADING_TAGS -> {
                        val level = tag.substring(1).toIntOrNull() ?: 1
                        if (firstHeading == null && activeCell == null) firstHeading = text
                        EpubBlock.Heading(blockId, level, text, spans, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "blockquote" || resolvedBlockStyle.quoteDepth > 0 -> {
                        EpubBlock.BlockQuote(blockId, text, spans, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "li" || pendingListMarker != null -> {
                        val markerPair = pendingListMarker
                        pendingListMarker = null
                        val depth = markerPair?.second ?: (listCounters.size - 1).coerceAtLeast(0)
                        val marker = markerPair?.first ?: formatListMarker(listCounters.lastOrNull(), resolvedBlockStyle.listStyleType, depth)
                        EpubBlock.ListItem(blockId, marker, text, spans, depth, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "pre" -> {
                        EpubBlock.Preformatted(blockId, text, resolvedBlockStyle, anchors, charOffset)
                    }
                    else -> {
                        EpubBlock.Paragraph(
                            id = blockId,
                            text = text,
                            spans = spans,
                            style = resolvedBlockStyle,
                            anchorIds = anchors,
                            charOffset = charOffset,
                            isCaption = currentBlockIsCaption || tag == "figcaption"
                        )
                    }
                }
                appendBlock(block)
            } else if (tag == "p" && currentParagraphHadBreakOrNbsp && activeCell == null &&
                footnoteCaptureDepth == 0 && consecutiveBlankSpacers < 2
            ) {
                consecutiveBlankSpacers++
                val blockId = "c$chapterIndex-b${blockCounter++}"
                appendBlock(
                    EpubBlock.Paragraph(
                        id = blockId,
                        text = "",
                        spans = emptyList(),
                        style = activeBlockStyle,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset,
                        isBlankSpacer = true
                    )
                )
                activeAnchors.clear()
            }
            currentParagraphHadBreakOrNbsp = false
            currentBlockIsCaption = false
            activeBlockTag = activeCell?.tag
            activeBlockStyle = activeCell?.style ?: BlockStyle()
        }

        private fun isInlineImage(
            attrs: Attributes?,
            decls: Map<String, String>,
            classes: Set<String>
        ): Boolean {
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            val wPx = rawW?.removeSuffix("px")?.toFloatOrNull()?.takeIf { rawW.endsWith("px") || rawW.all { c -> c.isDigit() || c == '.' } }
            val hPx = rawH?.removeSuffix("px")?.toFloatOrNull()?.takeIf { rawH.endsWith("px") || rawH.all { c -> c.isDigit() || c == '.' } }
            val wEm = rawW?.removeSuffix("em")?.toFloatOrNull()?.takeIf { rawW.endsWith("em") }
            val hEm = rawH?.removeSuffix("em")?.toFloatOrNull()?.takeIf { rawH.endsWith("em") }
            val display = decls["display"]?.trim()?.lowercase(Locale.ROOT)
            val verticalAlign = decls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
            val iconClass = classes.any { rawToken ->
                val token = rawToken.lowercase(Locale.ROOT)
                token in setOf("icon", "inline", "symbol", "emoji", "emoticon") ||
                    token.contains("icon") || token.contains("inline-image") || token.contains("symbol")
            }
            return iconClass || display == "inline" || verticalAlign in setOf("middle", "text-top", "text-bottom", "baseline") ||
                (wPx != null && wPx <= 96f) || (hPx != null && hPx <= 96f) ||
                (wEm != null && wEm <= 6f) || (hEm != null && hEm <= 3.5f)
        }

        private fun parseInlineImageSizeEm(
            attrs: Attributes?,
            decls: Map<String, String>,
            isFootnoteIcon: Boolean
        ): Pair<Float?, Float?> {
            if (isFootnoteIcon) return 0.95f to 0.95f
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            fun dimensionEm(raw: String?, maxEm: Float): Float? {
                if (raw.isNullOrBlank() || raw == "auto") return null
                val value = when {
                    raw.endsWith("px") -> raw.removeSuffix("px").toFloatOrNull()?.div(16f)
                    raw.endsWith("pt") -> raw.removeSuffix("pt").toFloatOrNull()?.div(12f)
                    raw.endsWith("em") || raw.endsWith("rem") -> CssStylesheet.parseEm(raw)
                    raw.endsWith("%") -> raw.removeSuffix("%").toFloatOrNull()?.div(100f)
                    // Unitless HTML width/height attributes are CSS pixels, not em values.
                    else -> raw.toFloatOrNull()?.div(16f)
                }
                return value?.takeIf { it > 0f }?.coerceIn(0.4f, maxEm)
            }
            val wEm = dimensionEm(rawW, 4.0f)
            val hEm = dimensionEm(rawH, 2.5f)
            return wEm to hEm
        }

        private fun parseImageDimensions(attrs: Attributes?, decls: Map<String, String>): Pair<Float?, Float?> {
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            val widthRatio = when {
                rawW == null || rawW == "auto" -> null
                rawW.endsWith("%") -> rawW.removeSuffix("%").toFloatOrNull()?.let { (it / 100f).coerceIn(0.1f, 1.0f) }
                rawW.endsWith("px") -> rawW.removeSuffix("px").toFloatOrNull()?.let { (it / 360f).coerceIn(0.1f, 1.0f) }
                rawW.endsWith("em") -> rawW.removeSuffix("em").toFloatOrNull()?.let { (it / 20f).coerceIn(0.1f, 1.0f) }
                else -> rawW.toFloatOrNull()?.let { (it / 360f).coerceIn(0.1f, 1.0f) }
            }
            val numW = rawW?.removeSuffix("px")?.removeSuffix("%")?.removeSuffix("em")?.toFloatOrNull()
            val numH = rawH?.removeSuffix("px")?.removeSuffix("%")?.removeSuffix("em")?.toFloatOrNull()
            val aspectHint = if (numW != null && numH != null && numW > 0f && numH > 0f &&
                rawW?.endsWith("%") == rawH?.endsWith("%")
            ) {
                (numW / numH).coerceIn(0.2f, 5.0f)
            } else null
            return widthRatio to aspectHint
        }

        private fun defaultStyleForTag(tag: String): BlockStyle = when (tag) {
            "h1" -> BlockStyle(fontSizeScale = 1.45f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 1.0f, marginBottomEm = 0.6f)
            "h2" -> BlockStyle(fontSizeScale = 1.3f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.9f, marginBottomEm = 0.55f)
            "h3" -> BlockStyle(fontSizeScale = 1.18f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.7f, marginBottomEm = 0.45f)
            "h4" -> BlockStyle(fontSizeScale = 1.08f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.4f)
            "h5", "h6" -> BlockStyle(fontSizeScale = 1.0f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.35f)
            "blockquote" -> BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, marginLeftEm = 0.9f, paddingLeftEm = 0.75f, quoteDepth = 1)
            "pre" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, paddingTopEm = 0.5f, paddingBottomEm = 0.5f, paddingLeftEm = 0.7f, monospace = true)
            "li" -> BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.35f, marginLeftEm = 1.2f)
            "figcaption" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.CENTER, marginTopEm = 0.25f, marginBottomEm = 0.7f, textIndentEm = 0f)
            "center" -> BlockStyle(textAlign = TextAlignMode.CENTER, textIndentEm = 0f)
            "dt" -> BlockStyle(bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.15f, textIndentEm = 0f)
            "dd" -> BlockStyle(textAlign = TextAlignMode.START, marginLeftEm = 1.5f, marginBottomEm = 0.35f, textIndentEm = 0f)
            else -> BlockStyle()
        }

        private fun parseHtmlAlign(raw: String?): TextAlignMode? = when (raw?.trim()?.lowercase(Locale.ROOT)) {
            "left", "start" -> TextAlignMode.START
            "center", "middle" -> TextAlignMode.CENTER
            "right", "end" -> TextAlignMode.END
            "justify" -> TextAlignMode.JUSTIFY
            else -> null
        }

        private fun formatListMarker(counter: Int?, listStyleType: String?, depth: Int): String {
            val type = listStyleType?.trim()?.lowercase(Locale.ROOT)
            if (type == "none") return ""
            return when (type) {
                "disc" -> "•"
                "circle" -> "◦"
                "square" -> "▪"
                "decimal" -> "${counter ?: 1}."
                "decimal-leading-zero" -> "%02d.".format(counter ?: 1)
                "lower-alpha", "lower-latin" -> "${toAlphaMarker(counter ?: 1, false)}."
                "upper-alpha", "upper-latin" -> "${toAlphaMarker(counter ?: 1, true)}."
                "lower-roman" -> "${toRoman(counter ?: 1).lowercase(Locale.ROOT)}."
                "upper-roman" -> "${toRoman(counter ?: 1)}."
                "cjk-ideographic", "simp-chinese-informal" -> "${toCjkNumeral(counter ?: 1)}、"
                else -> if (counter != null) "$counter." else when (depth % 3) {
                    1 -> "◦"
                    2 -> "▪"
                    else -> "•"
                }
            }
        }

        private fun toAlphaMarker(n: Int, upper: Boolean): String {
            val safe = n.coerceAtLeast(1)
            val base = if (upper) 'A' else 'a'
            val sb = StringBuilder()
            var v = safe
            while (v > 0) {
                v--
                sb.append((base.code + (v % 26)).toChar())
                v /= 26
            }
            return sb.reverse().toString()
        }

        private fun toRoman(n: Int): String {
            if (n !in 1..3999) return n.toString()
            val values = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
            val symbols = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
            var rem = n
            val sb = StringBuilder()
            for (i in values.indices) {
                while (rem >= values[i]) {
                    sb.append(symbols[i])
                    rem -= values[i]
                }
            }
            return sb.toString()
        }

        private fun toCjkNumeral(n: Int): String {
            val digits = charArrayOf('零', '一', '二', '三', '四', '五', '六', '七', '八', '九')
            return when {
                n in 1..9 -> digits[n].toString()
                n == 10 -> "十"
                n in 11..19 -> "十${digits[n % 10]}"
                n in 20..99 -> "${digits[n / 10]}十${if (n % 10 == 0) "" else digits[n % 10].toString()}"
                else -> n.toString()
            }
        }
    }
}

private fun normalizeWithSpans(raw: String, spans: List<InlineSpan>): Pair<String, List<InlineSpan>> {
    if (raw.isEmpty()) return "" to emptyList()
    val indexMap = IntArray(raw.length + 1)
    val out = StringBuilder(raw.length)
    var prevSpace = true // trims leading spaces

    for (i in raw.indices) {
        val ch = raw[i]
        indexMap[i] = out.length
        when {
            ch == '\n' -> {
                if (out.isNotEmpty() && out.last() != '\n') {
                    out.append('\n')
                    prevSpace = true
                }
            }
            ch == '\r' || ch == '\t' || ch == ' ' || ch == '\u00A0' -> {
                if (!prevSpace) {
                    out.append(' ')
                    prevSpace = true
                }
            }
            else -> {
                out.append(ch)
                prevSpace = false
            }
        }
    }
    while (out.isNotEmpty() && (out.last() == ' ' || out.last() == '\n')) {
        out.deleteCharAt(out.lastIndex)
    }
    indexMap[raw.length] = out.length
    val finalText = out.toString()
    if (spans.isEmpty() || finalText.isEmpty()) return finalText to emptyList()

    val mappedSpans = spans.mapNotNull { span ->
        val ns = indexMap[span.start.coerceIn(0, raw.length)].coerceIn(0, finalText.length)
        val ne = indexMap[span.end.coerceIn(0, raw.length)].coerceIn(0, finalText.length)
        if (ne > ns) span.copy(start = ns, end = ne) else null
    }
    return finalText to mappedSpans
}

private val DOCTYPE_REGEX = Regex("""(?is)<!DOCTYPE\s+[^\]>]+(?:\[[^\]]*\])?\s*>""")
private val VOID_OPEN_REGEX = Regex(
    """(?i)<(area|base|br|col|embed|hr|img|input|link|meta|param|source|track|wbr)(\s[^>]*?)?>"""
)
private val VOID_CLOSE_REGEX = Regex(
    """(?i)</(area|base|br|col|embed|hr|img|input|link|meta|param|source|track|wbr)\s*>"""
)
private val BARE_AMP_REGEX = Regex("""&(?!(?:#[0-9]+|#[xX][0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);)""")
private val ILLEGAL_XML_CTRL_REGEX = Regex("""[\x00-\x08\x0B\x0C\x0E-\x1F]""")

private val HTML_ENTITY_NUMERIC_MAP = mapOf(
    // Spaces & typography
    "nbsp" to "&#160;", "ensp" to "&#8194;", "emsp" to "&#8195;", "thinsp" to "&#8201;",
    "mdash" to "&#8212;", "ndash" to "&#8211;", "hellip" to "&#8230;", "horbar" to "&#8213;",
    "ldquo" to "&#8220;", "rdquo" to "&#8221;", "lsquo" to "&#8216;", "rsquo" to "&#8217;",
    "sbquo" to "&#8218;", "bdquo" to "&#8222;", "laquo" to "&#171;", "raquo" to "&#187;",
    "lsaquo" to "&#8249;", "rsaquo" to "&#8250;", "middot" to "&#183;", "bull" to "&#8226;",
    "dagger" to "&#8224;", "Dagger" to "&#8225;", "permil" to "&#8240;", "prime" to "&#8242;",
    "Prime" to "&#8243;", "sect" to "&#167;", "para" to "&#182;", "copy" to "&#169;",
    "reg" to "&#174;", "trade" to "&#8482;", "shy" to "&#173;", "zwj" to "&#8205;",
    "zwnj" to "&#8204;", "lrm" to "&#8206;", "rlm" to "&#8207;",
    // Currency
    "cent" to "&#162;", "pound" to "&#163;", "curren" to "&#164;", "yen" to "&#165;",
    "euro" to "&#8364;",
    // Math & symbols
    "times" to "&#215;", "divide" to "&#247;", "plusmn" to "&#177;", "minus" to "&#8722;",
    "deg" to "&#176;", "micro" to "&#181;", "not" to "&#172;", "sup1" to "&#185;",
    "sup2" to "&#178;", "sup3" to "&#179;", "frac14" to "&#188;", "frac12" to "&#189;",
    "frac34" to "&#190;", "iexcl" to "&#161;", "iquest" to "&#191;", "brvbar" to "&#166;",
    "uml" to "&#168;", "macr" to "&#175;", "acute" to "&#180;", "cedil" to "&#184;",
    "ordf" to "&#170;", "ordm" to "&#186;", "fnof" to "&#402;",
    "forall" to "&#8704;", "part" to "&#8706;", "exist" to "&#8707;", "empty" to "&#8709;",
    "nabla" to "&#8711;", "isin" to "&#8712;", "notin" to "&#8713;", "ni" to "&#8715;",
    "prod" to "&#8719;", "sum" to "&#8721;", "lowast" to "&#8727;", "radic" to "&#8730;",
    "prop" to "&#8733;", "infin" to "&#8734;", "ang" to "&#8736;", "and" to "&#8743;",
    "or" to "&#8744;", "cap" to "&#8745;", "cup" to "&#8746;", "int" to "&#8747;",
    "there4" to "&#8756;", "sim" to "&#8764;", "cong" to "&#8773;", "asymp" to "&#8776;",
    "ne" to "&#8800;", "equiv" to "&#8801;", "le" to "&#8804;", "ge" to "&#8805;",
    "sub" to "&#8834;", "sup" to "&#8835;", "nsub" to "&#8836;", "sube" to "&#8838;",
    "supe" to "&#8839;", "oplus" to "&#8853;", "otimes" to "&#8855;", "perp" to "&#8869;",
    "sdot" to "&#8901;", "loz" to "&#9674;", "spades" to "&#9824;", "clubs" to "&#9827;",
    "hearts" to "&#9829;", "diams" to "&#9830;",
    // Arrows
    "larr" to "&#8592;", "uarr" to "&#8593;", "rarr" to "&#8594;", "darr" to "&#8595;",
    "harr" to "&#8596;", "crarr" to "&#8629;", "lArr" to "&#8656;", "uArr" to "&#8657;",
    "rArr" to "&#8658;", "dArr" to "&#8659;", "hArr" to "&#8660;",
    // Greek letters (upper & lower)
    "Alpha" to "&#913;", "Beta" to "&#914;", "Gamma" to "&#915;", "Delta" to "&#916;",
    "Epsilon" to "&#917;", "Zeta" to "&#918;", "Eta" to "&#919;", "Theta" to "&#920;",
    "Iota" to "&#921;", "Kappa" to "&#922;", "Lambda" to "&#923;", "Mu" to "&#924;",
    "Nu" to "&#925;", "Xi" to "&#926;", "Omicron" to "&#927;", "Pi" to "&#928;",
    "Rho" to "&#929;", "Sigma" to "&#931;", "Tau" to "&#932;", "Upsilon" to "&#933;",
    "Phi" to "&#934;", "Chi" to "&#935;", "Psi" to "&#936;", "Omega" to "&#937;",
    "alpha" to "&#945;", "beta" to "&#946;", "gamma" to "&#947;", "delta" to "&#948;",
    "epsilon" to "&#949;", "zeta" to "&#950;", "eta" to "&#951;", "theta" to "&#952;",
    "iota" to "&#953;", "kappa" to "&#954;", "lambda" to "&#955;", "mu" to "&#956;",
    "nu" to "&#957;", "xi" to "&#958;", "omicron" to "&#959;", "pi" to "&#960;",
    "rho" to "&#961;", "sigmaf" to "&#962;", "sigma" to "&#963;", "tau" to "&#964;",
    "upsilon" to "&#965;", "phi" to "&#966;", "chi" to "&#967;", "psi" to "&#968;",
    "omega" to "&#969;", "thetasym" to "&#977;", "upsih" to "&#978;", "piv" to "&#982;",
    // Common Latin-1 accented letters
    "Agrave" to "&#192;", "Aacute" to "&#193;", "Acirc" to "&#194;", "Atilde" to "&#195;",
    "Auml" to "&#196;", "Aring" to "&#197;", "AElig" to "&#198;", "Ccedil" to "&#199;",
    "Egrave" to "&#200;", "Eacute" to "&#201;", "Ecirc" to "&#202;", "Euml" to "&#203;",
    "Igrave" to "&#204;", "Iacute" to "&#205;", "Icirc" to "&#206;", "Iuml" to "&#207;",
    "Ntilde" to "&#209;", "Ograve" to "&#210;", "Oacute" to "&#211;", "Ocirc" to "&#212;",
    "Otilde" to "&#213;", "Ouml" to "&#214;", "Oslash" to "&#216;", "Ugrave" to "&#217;",
    "Uacute" to "&#218;", "Ucirc" to "&#219;", "Uuml" to "&#220;", "Yacute" to "&#221;",
    "szlig" to "&#223;", "agrave" to "&#224;", "aacute" to "&#225;", "acirc" to "&#226;",
    "atilde" to "&#227;", "auml" to "&#228;", "aring" to "&#229;", "aelig" to "&#230;",
    "ccedil" to "&#231;", "egrave" to "&#232;", "eacute" to "&#233;", "ecirc" to "&#234;",
    "euml" to "&#235;", "igrave" to "&#236;", "iacute" to "&#237;", "icirc" to "&#238;",
    "iuml" to "&#239;", "ntilde" to "&#241;", "ograve" to "&#242;", "oacute" to "&#243;",
    "ocirc" to "&#244;", "otilde" to "&#245;", "ouml" to "&#246;", "oslash" to "&#248;",
    "ugrave" to "&#249;", "uacute" to "&#250;", "ucirc" to "&#251;", "uuml" to "&#252;",
    "yacute" to "&#253;", "yuml" to "&#255;", "OElig" to "&#338;", "oelig" to "&#339;"
)
private val NAMED_ENTITY_REGEX = Regex("&([a-zA-Z]+);")

/**
 * Normalizes common HTML5/quirky XHTML constructs before strict SAX parsing:
 * - Removes illegal XML 1.0 control characters.
 * - Self-closes HTML void elements (`<br>`, `<img ...>`, `<hr>`, etc.).
 * - Escapes bare `&` that are not part of a numeric or named entity reference.
 */
internal fun sanitizeHtmlCompat(xml: String): String {
    var s = ILLEGAL_XML_CTRL_REGEX.replace(xml, "")
    // Strip stray closing tags for HTML void elements before self-closing open tags
    s = VOID_CLOSE_REGEX.replace(s, "")
    s = VOID_OPEN_REGEX.replace(s) { m ->
        if (m.value.trimEnd().endsWith("/>")) m.value
        else "<${m.groupValues[1]}${m.groupValues[2]}/>"
    }
    s = BARE_AMP_REGEX.replace(s, "&amp;")
    return s
}

/**
 * Strips DOCTYPE declarations safely (preventing XXE while avoiding SAX rejection of
 * standard XHTML 1.1 EPUBs), optionally sanitizes quirky HTML constructs (ONLY for
 * chapter XHTML, never for OPF/NCX/container where `<meta property="...">text</meta>` is valid XML),
 * and replaces HTML named entities with numeric references.
 */
internal fun preprocessXhtmlForSax(xml: String, htmlCompat: Boolean = false): String {
    val noDoctype = DOCTYPE_REGEX.replace(xml, "")
    val cleaned = if (htmlCompat) {
        sanitizeHtmlCompat(noDoctype)
    } else {
        BARE_AMP_REGEX.replace(ILLEGAL_XML_CTRL_REGEX.replace(noDoctype, ""), "&amp;")
    }
    return NAMED_ENTITY_REGEX.replace(cleaned) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp", "lt", "gt", "quot", "apos" -> m.value
            else -> HTML_ENTITY_NUMERIC_MAP[name]
                ?: HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)]
                ?: run {
                    EpubDiagnostics.record("xhtml", "entity", "未识别实体: &${name};")
                    "&amp;$name;"
                }
        }
    }
}

private fun parseXmlSafe(xml: String, handler: DefaultHandler, htmlCompat: Boolean = false): Boolean? {
    return try {
        val sanitized = preprocessXhtmlForSax(xml, htmlCompat = htmlCompat)
        val factory = SAXParserFactory.newInstance().apply {
            isNamespaceAware = true
            runCatching {
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            }
        }
        val parser = factory.newSAXParser()
        parser.xmlReader.contentHandler = handler
        parser.xmlReader.parse(InputSource(ByteArrayInputStream(sanitized.toByteArray(Charsets.UTF_8))))
        true
    } catch (e: Throwable) {
        EpubDiagnostics.record(
            if (htmlCompat) "xhtml" else "xml",
            "parseXmlSafe",
            "${e.javaClass.simpleName}: ${e.message ?: "unknown error"}"
        )
        null
    }
}

private fun normalizeWhitespace(text: CharSequence): String =
    text.toString()
        .replace(Regex("[\\u00A0\\t\\r\\n]+"), " ")
        .replace(Regex(" +"), " ")
        .trim()

private fun stripTags(text: String): String =
    decodeHtmlEntities(text.replace(Regex("(?is)<[^>]+>"), " "))
        .replace(Regex("\\s+"), " ")
        .trim()

internal fun decodeHtmlEntities(text: String): String {
    var s = NAMED_ENTITY_REGEX.replace(text) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp" -> "&"
            "lt" -> "<"
            "gt" -> ">"
            "quot" -> "\""
            "apos" -> "'"
            else -> {
                val numRef = HTML_ENTITY_NUMERIC_MAP[name]
                    ?: HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)]
                if (numRef != null && numRef.startsWith("&#") && numRef.endsWith(";")) {
                    val cp = numRef.substring(2, numRef.length - 1).toIntOrNull()
                    if (cp != null) String(Character.toChars(cp)) else m.value
                } else m.value
            }
        }
    }
    s = Regex("&#x([0-9a-fA-F]+);").replace(s) { m ->
        val cp = m.groupValues[1].toIntOrNull(16) ?: return@replace m.value
        runCatching { String(Character.toChars(cp)) }.getOrDefault(m.value)
    }
    s = Regex("&#([0-9]+);").replace(s) { m ->
        val cp = m.groupValues[1].toIntOrNull() ?: return@replace m.value
        runCatching { String(Character.toChars(cp)) }.getOrDefault(m.value)
    }
    return s
}
