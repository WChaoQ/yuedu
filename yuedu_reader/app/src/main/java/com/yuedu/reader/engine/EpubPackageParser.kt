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
                val metadata = BookMetadata(
                    title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                    author = opf.author.orEmpty(),
                    description = opf.description.orEmpty(),
                    language = opf.language.orEmpty(),
                    identifier = opf.identifier.orEmpty()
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

                // Spec Section 2 cover lookup order: cover-image -> meta[name=cover] -> filename contains cover
                val coverItem = opf.manifest.values.firstOrNull {
                    it.properties.split(Regex("\\s+")).contains("cover-image")
                } ?: opf.coverId?.let { opf.manifest[it] }
                    ?: opf.manifest.values.firstOrNull {
                        it.mediaType.startsWith("image/", ignoreCase = true) &&
                            it.href.substringAfterLast('/').contains("cover", ignoreCase = true)
                    }
                val coverPath = coverItem?.let { resolveEntryPath(opfBase, it.href) }
                val coverBytes = coverPath?.let { readBytesEntry(archive, entryMap, it, 4 * 1024 * 1024) }

                // Collect global CSS stylesheets from manifest
                val globalCssSources = mutableListOf<String>()
                opf.manifest.values
                    .filter {
                        it.mediaType.equals("text/css", ignoreCase = true) ||
                            it.href.endsWith(".css", ignoreCase = true)
                    }
                    .forEach { cssItem ->
                        val cssPath = resolveEntryPath(opfBase, cssItem.href)
                        readTextEntry(archive, entryMap, cssPath)?.let(globalCssSources::add)
                    }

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

                // Parse spine chapters in reading order
                val chapters = mutableListOf<EpubChapter>()
                val spinePathToChapterIndex = mutableMapOf<String, Int>()
                val baseStylesheet = CssStylesheet.parse(globalCssSources)

                opf.spine.forEach { itemId ->
                    val item = opf.manifest[itemId] ?: return@forEach
                    val chapterPath = resolveEntryPath(opfBase, item.href)
                    val chapterBase = chapterPath.substringBeforeLast('/', "")
                    val chapterText = readTextEntry(archive, entryMap, chapterPath)
                        ?: readTextEntry(archive, entryMap, item.href)
                        ?: return@forEach

                    val parsed = ChapterXhtmlParser.parse(
                        xhtml = chapterText,
                        chapterBase = chapterBase,
                        chapterIndex = chapters.size,
                        stylesheet = baseStylesheet,
                        readCss = { href ->
                            val cssPath = resolveEntryPath(chapterBase, href)
                            readTextEntry(archive, entryMap, cssPath)
                        },
                        resolveImagePath = { src ->
                            val resolved = resolveEntryPath(chapterBase, src)
                            if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                        }
                    )

                    if (parsed.blocks.isNotEmpty()) {
                        val idx = chapters.size
                        spinePathToChapterIndex[normalizeZipKey(chapterPath)] = idx
                        chapters += EpubChapter(
                            id = "chapter-$idx",
                            href = chapterPath,
                            title = parsed.title ?: "第 ${idx + 1} 章",
                            blocks = parsed.blocks
                        )
                    }
                }

                if (chapters.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 没有可读正文")
                }

                // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine chapters)
                val rawToc = parseToc(archive, entryMap, opfBase, opf)
                val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                    val cleanHref = entry.href.substringBefore('#')
                    val fragment = entry.href.substringAfter('#', "")
                    val resolvedHref = if (cleanHref.isNotEmpty()) {
                        val candidate = resolveEntryPath(entry.baseDir, cleanHref)
                        candidate
                    } else ""
                    val chapterIdx = resolveChapterIndex(
                        resolvedHref = resolvedHref,
                        rawHref = cleanHref,
                        spinePathToChapterIndex = spinePathToChapterIndex,
                        chapters = chapters,
                        fallbackIdx = idx.coerceIn(0, chapters.lastIndex)
                    )
                    EpubTocEntry(
                        id = "chapter-$chapterIdx",
                        title = entry.title,
                        href = resolvedHref,
                        fragment = fragment,
                        chapterIndex = chapterIdx
                    )
                }

                val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                    resolvedTocEntries
                } else {
                    chapters.mapIndexed { idx, ch ->
                        EpubTocEntry(id = ch.id, title = ch.title, href = ch.href, chapterIndex = idx)
                    }
                }

                val tocItems = tocEntries.mapIndexed { idx, entry ->
                    TocItem(id = entry.id, title = entry.title, index = entry.chapterIndex, fragment = entry.fragment)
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

    private data class RawTocItem(val href: String, val title: String, val baseDir: String)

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
                val items = NavParser.parse(text).map { RawTocItem(it.first, it.second, baseDir) }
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
                val items = NcxParser.parse(text).map { RawTocItem(it.first, it.second, baseDir) }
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

private object NavParser {
    fun parse(xml: String): List<Pair<String, String>> {
        val entries = mutableListOf<Pair<String, String>>()
        val handler = object : DefaultHandler() {
            private var inNav = false
            private var navDepth = 0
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
                    if (title.isNotEmpty()) entries += href to title
                    captureLink = false
                }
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
    private data class Frame(
        var title: String = "",
        var src: String = "",
        val entryIndex: Int
    )

    fun parse(xml: String): List<Pair<String, String>> {
        // Reserve each entry when its navPoint starts. Appending on the closing tag
        // reverses parent/child order because nested navPoints close first.
        val entries = mutableListOf<Pair<String, String>>()
        val handler = object : DefaultHandler() {
            private val stack = ArrayDeque<Frame>()
            private var inNavLabel = false
            private var inText = false
            private val textBuf = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "navpoint" -> {
                        val index = entries.size
                        entries += "" to ""
                        stack.addLast(Frame(entryIndex = index))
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
                        val frame = stack.removeLast()
                        if (frame.title.isNotEmpty()) {
                            entries[frame.entryIndex] = frame.src to frame.title
                        }
                    }
                }
            }
        }
        parseXmlSafe(xml, handler)
        return entries.filter { it.second.isNotEmpty() }
    }
}

private data class ExtractedChapterContent(val title: String?, val blocks: List<EpubBlock>)

private object ChapterXhtmlParser {
    private val SKIP_TAGS = setOf("script", "style", "head", "noscript", "title")
    private val BLOCK_TAGS = setOf(
        "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote", "pre", "dd", "dt", "tr", "div", "section", "article"
    )
    private val HEADING_TAGS = setOf("h1", "h2", "h3", "h4", "h5", "h6")

    fun parse(
        xhtml: String,
        chapterBase: String,
        chapterIndex: Int,
        stylesheet: CssStylesheet,
        readCss: (String) -> String?,
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        // Collect per-chapter <link rel="stylesheet"> and <style> blocks
        val localCssSources = mutableListOf<String>()
        Regex("<link[^>]+href\\s*=\\s*['\"]([^'\"]+\\.css)['\"][^>]*>", RegexOption.IGNORE_CASE)
            .findAll(xhtml).forEach { match ->
                val href = match.groupValues[1]
                readCss(href)?.let(localCssSources::add)
            }
        Regex("(?is)<style[^>]*>(.*?)</style>").findAll(xhtml).forEach { match ->
            localCssSources += match.groupValues[1]
        }
        val mergedCss = if (localCssSources.isNotEmpty()) {
            val extra = CssStylesheet.parse(localCssSources)
            CssStylesheet(stylesheet.rules + extra.rules, stylesheet.fontFaces + extra.fontFaces)
        } else stylesheet

        // Pre-extract <title> from <head> as fallback
        val headTitle = Regex("(?is)<title[^>]*>(.*?)</title>").find(xhtml)
            ?.groupValues?.getOrNull(1)
            ?.let(::decodeHtmlEntities)
            ?.let(::normalizeWhitespace)
            ?.takeIf(String::isNotBlank)

        val handler = ChapterHandler(chapterIndex, mergedCss, resolveImagePath)
        val ok = parseXmlSafe(xhtml, handler)
        if (ok == null || handler.blocks.isEmpty()) {
            return parseFallback(xhtml, headTitle, chapterIndex, resolveImagePath)
        }
        return ExtractedChapterContent(
            title = handler.firstHeading ?: headTitle,
            blocks = handler.blocks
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
            .replace(Regex("(?is)<(script|style|noscript)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|h[1-6]|li|blockquote|tr|section|article)>"), "\n")

        val blocks = mutableListOf<EpubBlock>()
        var charOffset = 0
        var blockIdx = 0

        val plain = decodeHtmlEntities(cleaned.replace(Regex("(?is)<[^>]+>"), " "))
        plain.split(Regex("\\n+")).forEach { rawLine ->
            val text = normalizeWhitespace(rawLine)
            if (text.isNotEmpty()) {
                val block = EpubBlock.Paragraph(
                    id = "c$chapterIndex-b${blockIdx++}",
                    text = text,
                    charOffset = charOffset
                )
                blocks += block
                charOffset += block.codePointLength
            }
        }
        return ExtractedChapterContent(headTitle, blocks)
    }

    private class ChapterHandler(
        private val chapterIndex: Int,
        private val stylesheet: CssStylesheet,
        private val resolveImagePath: (String) -> String?
    ) : DefaultHandler() {
        val blocks = mutableListOf<EpubBlock>()
        var firstHeading: String? = null

        private val elementStack = mutableListOf<CssStylesheet.ElementNode>()
        private var skipDepth = 0
        private var charOffset = 0
        private var blockCounter = 0

        private var activeBlockTag: String? = null
        private var activeBlockStyle: BlockStyle = BlockStyle()
        private var activeAnchors = mutableSetOf<String>()
        private val inlineText = StringBuilder()
        private val activeSpans = mutableListOf<InlineSpan>()
        private val openSpanStack = ArrayDeque<OpenSpan>()
        private val listCounters = ArrayDeque<Int?>() // null = ul, int = ol counter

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
            val href: String? = null
        )

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                skipDepth++
                return
            }
            if (skipDepth > 0) return

            val idAttr = attrs?.getValue("id")?.takeIf(String::isNotBlank)
            val classAttr = attrs?.getValue("class").orEmpty()
                .split(Regex("\\s+")).filter(String::isNotBlank).toSet()
            val styleAttr = attrs?.getValue("style")

            val node = CssStylesheet.ElementNode(name, idAttr, classAttr, styleAttr)
            elementStack += node

            if (idAttr != null) activeAnchors += idAttr

            when (name) {
                "ul" -> listCounters.addLast(null)
                "ol" -> listCounters.addLast(0)
                "br" -> if (activeBlockTag != null) inlineText.append('\n')
                "hr" -> {
                    flushBlock()
                    val decls = stylesheet.resolveDeclarations(elementStack)
                    val style = stylesheet.applyToBlockStyle(BlockStyle(marginTopEm = 0.8f, marginBottomEm = 0.8f), decls)
                    blocks += EpubBlock.HorizontalRule(
                        id = "c$chapterIndex-b${blockCounter++}",
                        style = style,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset
                    )
                    activeAnchors.clear()
                }
                "img", "image" -> {
                    val src = attrs?.getValue("src")
                        ?: attrs?.getValue("xlink:href")
                        ?: attrs?.getValue("href")
                    if (!src.isNullOrBlank()) {
                        val resolved = resolveImagePath(src)
                        if (resolved != null) {
                            flushBlock()
                            val alt = attrs?.getValue("alt").orEmpty()
                            val decls = stylesheet.resolveDeclarations(elementStack)
                            val style = stylesheet.applyToBlockStyle(
                                BlockStyle(textAlign = TextAlignMode.CENTER, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                                decls
                            )
                            blocks += EpubBlock.ImageBlock(
                                id = "c$chapterIndex-b${blockCounter++}",
                                entryPath = resolved,
                                alt = alt,
                                style = style,
                                anchorIds = activeAnchors.toSet(),
                                charOffset = charOffset
                            )
                            activeAnchors.clear()
                        }
                    }
                }
                in BLOCK_TAGS -> {
                    if (inlineText.isNotEmpty()) flushBlock()
                    if (name == "li" && listCounters.isNotEmpty()) {
                        val top = listCounters.last()
                        if (top != null) {
                            listCounters.removeLast()
                            listCounters.addLast(top + 1)
                        }
                    }
                    activeBlockTag = name
                    val decls = stylesheet.resolveDeclarations(elementStack)
                    val base = defaultStyleForTag(name)
                    activeBlockStyle = stylesheet.applyToBlockStyle(base, decls)
                }
                "b", "strong", "i", "em", "u", "s", "del", "sup", "sub", "code", "a", "span" -> {
                    val decls = styleAttr?.let(CssStylesheet::parseDeclarations).orEmpty()
                    val color = decls["color"]?.let(CssStylesheet::parseColorArgb)
                    val isBold = name == "b" || name == "strong" ||
                        decls["font-weight"]?.let { it == "bold" || (it.toIntOrNull() ?: 0) >= 600 } == true
                    val isItalic = name == "i" || name == "em" || decls["font-style"] == "italic"
                    val isUnderline = name == "u" || decls["text-decoration"]?.contains("underline") == true
                    val isStrike = name == "s" || name == "del" || decls["text-decoration"]?.contains("line-through") == true
                    val isMono = name == "code"
                    val href = if (name == "a") attrs?.getValue("href") else null
                    openSpanStack.addLast(
                        OpenSpan(
                            tag = name,
                            start = inlineText.length,
                            bold = isBold,
                            italic = isItalic,
                            underline = isUnderline,
                            strikethrough = isStrike,
                            superscript = name == "sup",
                            subscript = name == "sub",
                            monospace = isMono,
                            colorArgb = color,
                            href = href
                        )
                    )
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (skipDepth > 0 || ch == null) return
            inlineText.appendRange(ch, start, start + length)
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                if (skipDepth > 0) skipDepth--
                return
            }
            if (skipDepth > 0) return

            if (openSpanStack.isNotEmpty() && openSpanStack.last().tag == name) {
                val span = openSpanStack.removeLast()
                val end = inlineText.length
                if (end > span.start && (span.bold || span.italic || span.underline || span.strikethrough ||
                        span.superscript || span.subscript || span.monospace || span.colorArgb != null || span.href != null)
                ) {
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
                        href = span.href
                    )
                }
            }

            if (name in BLOCK_TAGS) flushBlock()
            if ((name == "ul" || name == "ol") && listCounters.isNotEmpty()) listCounters.removeLast()
            if (elementStack.isNotEmpty()) elementStack.removeAt(elementStack.lastIndex)
        }

        private fun flushBlock() {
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

            if (text.isNotEmpty()) {
                val blockId = "c$chapterIndex-b${blockCounter++}"
                val anchors = activeAnchors.toSet()
                activeAnchors.clear()

                val block: EpubBlock = when {
                    tag in HEADING_TAGS -> {
                        val level = tag.substring(1).toIntOrNull() ?: 1
                        if (firstHeading == null) firstHeading = text
                        EpubBlock.Heading(blockId, level, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "blockquote" -> {
                        EpubBlock.BlockQuote(blockId, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "li" -> {
                        val depth = (listCounters.size - 1).coerceAtLeast(0)
                        val counter = listCounters.lastOrNull()
                        val marker = if (counter != null) "$counter." else "•"
                        EpubBlock.ListItem(blockId, marker, text, spans, depth, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "pre" -> {
                        EpubBlock.Preformatted(blockId, text, activeBlockStyle, anchors, charOffset)
                    }
                    else -> {
                        EpubBlock.Paragraph(blockId, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                }
                blocks += block
                charOffset += block.codePointLength
            }
            activeBlockTag = null
            activeBlockStyle = BlockStyle()
        }

        private fun defaultStyleForTag(tag: String): BlockStyle = when (tag) {
            "h1" -> BlockStyle(fontSizeScale = 1.45f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 1.0f, marginBottomEm = 0.6f)
            "h2" -> BlockStyle(fontSizeScale = 1.3f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.9f, marginBottomEm = 0.55f)
            "h3" -> BlockStyle(fontSizeScale = 1.18f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.7f, marginBottomEm = 0.45f)
            "h4" -> BlockStyle(fontSizeScale = 1.08f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.4f)
            "h5", "h6" -> BlockStyle(fontSizeScale = 1.0f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.35f)
            "blockquote" -> BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, marginLeftEm = 0.9f, paddingLeftEm = 0.75f)
            "pre" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, paddingTopEm = 0.5f, paddingBottomEm = 0.5f, paddingLeftEm = 0.7f, monospace = true)
            "li" -> BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.35f, marginLeftEm = 1.2f)
            else -> BlockStyle()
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
private val HTML_ENTITY_NUMERIC_MAP = mapOf(
    "nbsp" to "&#160;",
    "ensp" to "&#8194;",
    "emsp" to "&#8195;",
    "thinsp" to "&#8201;",
    "mdash" to "&#8212;",
    "ndash" to "&#8211;",
    "hellip" to "&#8230;",
    "ldquo" to "&#8220;",
    "rdquo" to "&#8221;",
    "lsquo" to "&#8216;",
    "rsquo" to "&#8217;",
    "middot" to "&#183;",
    "copy" to "&#169;",
    "reg" to "&#174;",
    "trade" to "&#8482;",
    "laquo" to "&#171;",
    "raquo" to "&#187;",
    "times" to "&#215;",
    "divide" to "&#247;",
    "plusmn" to "&#177;",
    "deg" to "&#176;",
    "sect" to "&#167;",
    "para" to "&#182;",
    "bull" to "&#8226;",
    "rarr" to "&#8594;",
    "larr" to "&#8592;",
    "shy" to "&#173;",
    "zwj" to "&#8205;",
    "zwnj" to "&#8204;"
)
private val NAMED_ENTITY_REGEX = Regex("&([a-zA-Z]+);")

/**
 * Strips DOCTYPE declarations safely (preventing XXE while avoiding SAX rejection of
 * standard XHTML 1.1 EPUBs) and replaces common HTML named entities with numeric references.
 */
internal fun preprocessXhtmlForSax(xml: String): String {
    val noDoctype = DOCTYPE_REGEX.replace(xml, "")
    return NAMED_ENTITY_REGEX.replace(noDoctype) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp", "lt", "gt", "quot", "apos" -> m.value
            else -> HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)] ?: " "
        }
    }
}

private fun parseXmlSafe(xml: String, handler: DefaultHandler): Boolean? {
    return try {
        val sanitized = preprocessXhtmlForSax(xml)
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
    } catch (_: Throwable) {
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
    var s = text
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&nbsp;", " ")
        .replace("&mdash;", "—")
        .replace("&ndash;", "–")
        .replace("&hellip;", "…")
        .replace("&ldquo;", "“")
        .replace("&rdquo;", "”")
        .replace("&lsquo;", "‘")
        .replace("&rsquo;", "’")
        .replace("&middot;", "·")
        .replace("&copy;", "©")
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
