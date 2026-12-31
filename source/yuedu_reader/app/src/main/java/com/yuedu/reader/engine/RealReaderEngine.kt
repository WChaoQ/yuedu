package com.yuedu.reader.engine

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Thread-safe Android [TextShaper] backed by native [TextPaint].
 * Supports built-in Serif, Sans-serif, and user-imported TTF/OTF fonts via [fontKey]/[fontFilePath].
 */
internal class AndroidTextShaper : TextShaper {
    private data class PaintKey(
        val fontKey: String,
        val sizePx: Float,
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val letterSpacing: Float
    )

    private val lock = Any()
    private val cache = LinkedHashMap<PaintKey, TextPaint>(24, 0.75f, true)
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()

    @Volatile
    private var activeFontKey: String = ReaderPreferences.FONT_SERIF

    @Volatile
    private var activeFontPath: String? = null

    override fun setFont(fontKey: String, fontFilePath: String?) {
        activeFontKey = fontKey
        activeFontPath = fontFilePath
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SANS -> Typeface.SANS_SERIF
            ReaderPreferences.FONT_SERIF -> Typeface.SERIF
            else -> {
                val path = fontFilePath
                if (!path.isNullOrBlank()) {
                    typefaceCache.getOrPut(path) {
                        runCatching { Typeface.createFromFile(File(path)) }.getOrDefault(Typeface.SERIF)
                    }
                } else Typeface.SERIF
            }
        }
    }

    private fun paintFor(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): TextPaint {
        val fKey = activeFontKey
        val fPath = activeFontPath
        val key = PaintKey(fKey, fontSizePx, bold, italic, monospace, letterSpacingPx)
        synchronized(lock) {
            cache[key]?.let { return it }
            val base = resolveBaseTypeface(monospace, fKey, fPath)
            val style = when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                textSize = fontSizePx
                typeface = Typeface.create(base, style)
                if (letterSpacingPx != 0f && fontSizePx > 0f) {
                    letterSpacing = letterSpacingPx / fontSizePx
                }
            }
            if (cache.size > 64) cache.keys.firstOrNull()?.let(cache::remove)
            cache[key] = paint
            return paint
        }
    }

    override fun measureText(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): Float = synchronized(lock) {
        paintFor(fontSizePx, bold, italic, monospace, letterSpacingPx).measureText(text)
    }

    override fun measureCharWidths(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        val widths = FloatArray(text.length)
        if (text.isNotEmpty()) {
            synchronized(lock) {
                paintFor(fontSizePx, bold, italic, monospace, letterSpacingPx).getTextWidths(text, widths)
            }
        }
        return widths
    }

    override fun fontMetrics(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean
    ): FontMetricsPx {
        val fm = synchronized(lock) {
            paintFor(fontSizePx, bold, italic, monospace, 0f).fontMetrics
        }
        return FontMetricsPx(ascent = fm.ascent, descent = fm.descent)
    }
}

/**
 * Native EPUB reader engine.
 *
 * - Opens a lazy ZIP index (metadata, spine, TOC, global CSS only) without parsing
 *   every chapter or unused embedded fonts upfront.
 * - Keeps a single [EpubPackageParser.LazyEpubArchive] handle open for chapter and image reads.
 * - Paginates on a dedicated single-threaded dispatcher (`limitedParallelism(1)`),
 *   so caches are race-free and the main thread never blocks on pagination.
 * - Separates the true reading anchor (href + code-point offset + context) from derived page indices.
 */
class RealReaderEngine(
    private val textShaperFactory: () -> TextShaper = { AndroidTextShaper() }
) : ReaderEngine, BookSessionFactory {
    private val sessions = ConcurrentHashMap<String, RealBookSession>()

    override suspend fun open(
        bookFile: File,
        canonicalBookId: String?,
        onStage: ((String) -> Unit)?
    ): OpenResult = withContext(Dispatchers.IO) {
        when (val result = EpubPackageParser.openLazy(bookFile, onStage)) {
            is EpubPackageParser.LazyOpenResult.Corrupt -> OpenResult.Corrupt(result.reason)
            is EpubPackageParser.LazyOpenResult.DrmProtected -> OpenResult.DrmProtected(result.reason)
            is EpubPackageParser.LazyOpenResult.Success -> {
                val bookId = canonicalBookId?.takeIf(String::isNotBlank)
                    ?: ImportHashHelper.sha256(bookFile)
                onStage?.invoke("正在准备阅读环境…")
                val session = RealBookSession(bookId, bookFile, result.archive, textShaperFactory())
                sessions[bookId] = session
                OpenResult.Success(session, result.archive.metadata)
            }
        }
    }

    override fun create(bookId: String): BookSession {
        sessions[bookId]?.let { return it }
        throw IllegalArgumentException("EPUB not opened: $bookId")
    }
}

private data class LayoutKey(
    val contentWidthPx: Float,
    val contentHeightPx: Float,
    val density: Float,
    val fontSizeSp: Float,
    val lineHeightMultiplier: Float,
    val themeIndex: Int,
    val isVerticalScroll: Boolean,
    val fontKey: String
)

private data class ViewportState(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val isDual: Boolean
)

/** Theme color lookup helper kept free of Composable dependencies. */
object ReaderThemePalette {
    data class ThemeArgb(val bgArgb: Long, val fgArgb: Long)

    val themes = listOf(
        ThemeArgb(0xFFFFFFFFL, 0xFF1F1F1FL), // Light
        ThemeArgb(0xFFFBF0D9L, 0xFF3C3022L), // Warm
        ThemeArgb(0xFFE3F0DFL, 0xFF1B2A18L), // Eye-care
        ThemeArgb(0xFF131314L, 0xFFC4C7C5L)  // Dark
    )

    fun argbFor(themeIndex: Int): ThemeArgb = themes.getOrElse(themeIndex) { themes.first() }
}

private class RealBookSession(
    override val bookId: String,
    private val bookFile: File,
    private val lazyArchive: EpubPackageParser.LazyEpubArchive,
    private val shaper: TextShaper
) : BookSession {
    @Volatile
    private var closed = false

    // Single-threaded layout executor guarantees cache safety & deterministic pagination.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val layoutDispatcher = Dispatchers.Default.limitedParallelism(1)
    private val sessionScope = CoroutineScope(SupervisorJob() + layoutDispatcher)
    private val imageSizeCache = ConcurrentHashMap<String, Pair<Int, Int>>()
    private val missingImageSizes = ConcurrentHashMap.newKeySet<String>()
    private val layoutEngine = EpubLayoutEngine(shaper, imageSizeProvider = ::resolveImageSize)

    private fun resolveImageSize(entryPath: String): Pair<Int, Int>? {
        imageSizeCache[entryPath]?.let { return it }
        if (entryPath in missingImageSizes) return null
        val bytes = lazyArchive.readImageBytes(entryPath)
        if (bytes == null || bytes.isEmpty()) {
            missingImageSizes.add(entryPath)
            return null
        }
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) }
        val w = opts.outWidth
        val h = opts.outHeight
        return if (w > 0 && h > 0) {
            (w to h).also { imageSizeCache[entryPath] = it }
        } else {
            missingImageSizes.add(entryPath)
            null
        }
    }

    override val toc: List<TocItem> = lazyArchive.toc

    private val _preferences = MutableStateFlow(ReaderPreferences())
    override val preferences: StateFlow<ReaderPreferences> = _preferences.asStateFlow()

    private val _selection = MutableStateFlow<TextSelection?>(null)
    override val selection: StateFlow<TextSelection?> = _selection.asStateFlow()

    private val _engineState = MutableStateFlow<EngineState>(EngineState.Ready)
    override val engineState: StateFlow<EngineState> = _engineState.asStateFlow()

    private val _renderState = MutableStateFlow(ReaderRenderState(imageFile = bookFile))
    override val renderState: StateFlow<ReaderRenderState> = _renderState.asStateFlow()

    private val _position = MutableStateFlow(initialPosition())
    override val position: StateFlow<ReadingPosition> = _position.asStateFlow()

    // Anchor state: ONLY updated by explicit user navigation / scroll — NEVER overwritten by relayout!
    @Volatile
    private var anchorChapter: Int = 0
    @Volatile
    private var anchorOffsetCp: Int = 0
    @Volatile
    private var anchorFragment: String = ""
    @Volatile
    private var anchorBefore: String = ""
    @Volatile
    private var anchorAfter: String = ""
    @Volatile
    private var pendingLocatorAfter: String = ""
    @Volatile
    private var pendingLocatorProgression: Float = 0f
    @Volatile
    private var pendingGoToLastPage: Boolean = false

    // Real viewport flag: do NOT run pagination/jumping with a fabricated default size.
    @Volatile
    private var hasViewport: Boolean = false
    private var viewport = ViewportState(0f, 0f, 1f, false)

    @Volatile
    private var appliedLayoutKey: LayoutKey? = null
    @Volatile
    private var layoutGeneration = 0
    @Volatile
    private var layoutRevision = 0
    private var layoutJob: Job? = null

    @Volatile
    private var scrollCommandSeq = 0L
    @Volatile
    private var pendingScrollCommand: ScrollCommand? = null

    // All mutable caches are touched strictly on layoutDispatcher (or read via ConcurrentHashMap).
    private val chapterCache = ConcurrentHashMap<Int, EpubChapter>()
    private val chapterTableCache = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollChunkCache = ConcurrentHashMap<Int, ScrollChunkData>()
    private val chapterJoinedText = ConcurrentHashMap<Int, String>()
    private val chapterBlocksById = ConcurrentHashMap<String, EpubBlock>()

    private val chapterCount: Int get() = lazyArchive.spinePaths.size

    private fun initialPosition() = ReadingPosition(
        locator = Locator(
            chapterId = "chapter-0",
            charOffset = 0,
            progression = 0f,
            href = lazyArchive.spinePaths.firstOrNull().orEmpty()
        ),
        progress = 0f,
        chapterIndex = 0,
        chapterTitle = lazyArchive.tocEntries.firstOrNull { it.chapterIndex == 0 }?.title.orEmpty(),
        currentPage = 0,
        totalPages = 1,
        isUserNavigation = false
    )

    private fun ensureOpen() {
        check(!closed) { "BookSession is already closed" }
    }

    private fun loadChapter(chapterIndex: Int): EpubChapter? {
        if (chapterIndex !in 0 until chapterCount) return null
        chapterCache[chapterIndex]?.let { return it }
        val ch = lazyArchive.getOrParseChapter(chapterIndex) ?: return null
        chapterCache[chapterIndex] = ch
        // Unified offset text: excludes image alt so charOffset matches joined text strictly!
        chapterJoinedText[chapterIndex] = ch.offsetJoinedText
        ch.blocks.forEach { block -> chapterBlocksById[block.id] = block }
        return ch
    }

    private fun currentLayoutKey(): LayoutKey {
        val prefs = _preferences.value
        return LayoutKey(
            contentWidthPx = viewport.widthPx,
            contentHeightPx = viewport.heightPx,
            density = viewport.density,
            fontSizeSp = prefs.fontSizeSp,
            lineHeightMultiplier = prefs.lineHeightMultiplier,
            themeIndex = prefs.themeIndex,
            isVerticalScroll = prefs.isVerticalScroll,
            fontKey = prefs.fontKey
        )
    }

    private fun buildSpace(key: LayoutKey): ConstraintSpace {
        val theme = ReaderThemePalette.argbFor(key.themeIndex)
        return ConstraintSpace(
            widthPx = key.contentWidthPx,
            heightPx = key.contentHeightPx,
            density = key.density,
            fontSizePx = key.fontSizeSp * key.density,
            lineHeightMultiplier = key.lineHeightMultiplier,
            themeFgArgb = theme.fgArgb,
            themeBgArgb = theme.bgArgb
        )
    }

    private fun windowChapters(center: Int): List<Int> {
        if (chapterCount <= 0) return emptyList()
        val start = (center - 1).coerceAtLeast(0)
        val end = (center + 1).coerceAtMost(chapterCount - 1)
        return (start..end).toList()
    }

    private fun scheduleLayout(
        targetChapter: Int = anchorChapter,
        targetOffsetCp: Int = anchorOffsetCp,
        userInitiated: Boolean = false,
        emitScrollCmd: Boolean = false
    ) {
        if (closed || !hasViewport || chapterCount <= 0) return
        val desiredKey = currentLayoutKey()
        val prefs = _preferences.value
        shaper.setFont(prefs.fontKey, prefs.fontFilePath)

        val safeTargetCh = targetChapter.coerceIn(0, chapterCount - 1)
        val needWindow = windowChapters(safeTargetCh)
        val hasAllWindow = needWindow.all { ch ->
            if (desiredKey.isVerticalScroll) scrollChunkCache.containsKey(ch)
            else chapterTableCache.containsKey(ch)
        }
        if (desiredKey == appliedLayoutKey && hasAllWindow) {
            resolvePendingAnchorIfNeeded(safeTargetCh)
            val resolvedPage = findPageForOffsetFromCache(safeTargetCh, anchorOffsetCp)
            if (emitScrollCmd && desiredKey.isVerticalScroll) {
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, safeTargetCh, anchorOffsetCp)
            }
            publishPosition(safeTargetCh, resolvedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            return
        }

        val gen = ++layoutGeneration
        val keyChanged = desiredKey != appliedLayoutKey
        layoutJob?.cancel()
        _engineState.value = EngineState.Paginating
        publishRenderState(isPaginating = true)

        layoutJob = sessionScope.launch {
            if (closed || gen != layoutGeneration) return@launch
            if (keyChanged) {
                chapterTableCache.clear()
                scrollChunkCache.clear()
                layoutRevision++
            }
            val space = buildSpace(desiredKey)
            val infSpace = space.copy(heightPx = Float.POSITIVE_INFINITY)

            // Prioritize target chapter FIRST so screen shows immediately!
            val ordered = listOf(safeTargetCh) + needWindow.filter { it != safeTargetCh }
            for (chIdx in ordered) {
                if (closed || gen != layoutGeneration) return@launch
                val ch = loadChapter(chIdx) ?: continue
                if (chIdx == safeTargetCh) {
                    resolvePendingAnchorIfNeeded(chIdx)
                }
                if (desiredKey.isVerticalScroll) {
                    if (!scrollChunkCache.containsKey(chIdx)) {
                        val frag = layoutEngine.layout(chIdx, ch.blocks, infSpace, BreakToken(0, 0))
                        if (closed || gen != layoutGeneration) return@launch
                        scrollChunkCache[chIdx] = ScrollChunkData(
                            key = "scroll-ch-$chIdx",
                            chapterIndex = chIdx,
                            chapterTitle = ch.title,
                            totalCodePoints = ch.textLength.coerceAtLeast(1),
                            fragment = frag
                        )
                    }
                } else {
                    if (!chapterTableCache.containsKey(chIdx)) {
                        val table = layoutEngine.paginateChapter(
                            chapterIndex = chIdx,
                            blocks = ch.blocks,
                            space = space,
                            shouldCancel = { closed || gen != layoutGeneration }
                        )
                        if (closed || gen != layoutGeneration) return@launch
                        chapterTableCache[chIdx] = table
                    }
                }
                // Publish immediately once target chapter finishes before prefetching neighbors!
                if (chIdx == safeTargetCh) {
                    appliedLayoutKey = desiredKey
                    if (emitScrollCmd && desiredKey.isVerticalScroll) {
                        pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chIdx, anchorOffsetCp)
                    }
                    val pageIdx = if (pendingGoToLastPage && !desiredKey.isVerticalScroll) {
                        pendingGoToLastPage = false
                        val pages = chapterTableCache[chIdx]?.pages.orEmpty()
                        val lastIdx = if (viewport.isDual && pages.size >= 2) {
                            pages.lastIndex - (pages.lastIndex % 2)
                        } else pages.lastIndex.coerceAtLeast(0)
                        if (pages.isNotEmpty()) anchorOffsetCp = pages[lastIdx].startCharOffset
                        lastIdx
                    } else {
                        findPageForOffsetFromCache(chIdx, anchorOffsetCp)
                    }
                    publishPosition(chIdx, pageIdx, isUserNavigation = userInitiated)
                    _engineState.value = EngineState.Ready
                    publishRenderState(isPaginating = false)
                }
            }

            if (closed || gen != layoutGeneration) return@launch
            appliedLayoutKey = desiredKey
            _engineState.value = EngineState.Ready
            publishRenderState(isPaginating = false)
        }
    }

    private fun resolvePendingAnchorIfNeeded(chapterIdx: Int) {
        val ch = chapterCache[chapterIdx] ?: return
        if (anchorFragment.isNotBlank()) {
            val block = ch.blocks.firstOrNull { anchorFragment in it.anchorIds }
            if (block != null) {
                anchorOffsetCp = block.charOffset
            }
            pendingLocatorAfter = ""
            pendingLocatorProgression = 0f
            return
        }
        val probeSource = pendingLocatorAfter
        if (probeSource.isNotBlank()) {
            val joined = chapterJoinedText[chapterIdx].orEmpty()
            val probe = probeSource.take(12)
            val probeUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, anchorOffsetCp)
            val atOffset = if (probeUtf16 in joined.indices) {
                joined.substring(probeUtf16, (probeUtf16 + probe.length).coerceAtMost(joined.length))
            } else ""
            if (atOffset != probe) {
                val foundUtf16 = joined.indexOf(probe)
                if (foundUtf16 >= 0) {
                    anchorOffsetCp = ChineseTextLayout.utf16ToCodePointIndex(joined, foundUtf16)
                } else if (pendingLocatorProgression > 0f && anchorOffsetCp > ch.textLength) {
                    anchorOffsetCp = (ch.textLength * pendingLocatorProgression).toInt().coerceIn(0, ch.textLength)
                }
            }
            pendingLocatorAfter = ""
            pendingLocatorProgression = 0f
        }
    }

    private fun computeProgress(chapterIdx: Int, charOffsetCp: Int): Float {
        if (chapterCount <= 0) return 0f
        val safeIdx = chapterIdx.coerceIn(0, chapterCount - 1)
        val chBytes = lazyArchive.spineEntrySizes.getOrElse(safeIdx) { 100L }
        val startBytes = lazyArchive.chapterStartBytes.getOrElse(safeIdx) { 0L }
        val chLen = chapterCache[safeIdx]?.textLength?.coerceAtLeast(1)
        val inChapterFrac = if (chLen != null) {
            (charOffsetCp.toFloat() / chLen).coerceIn(0f, 1f)
        } else 0f
        return ((startBytes + chBytes * inChapterFrac) / lazyArchive.totalEstimatedBytes).toFloat().coerceIn(0f, 1f)
    }

    /** Extracts surrounding snippet strictly using Unicode code-point offsets & unified offset text. */
    private fun extractBeforeAfterCp(chapterIdx: Int, codePointOffset: Int): Pair<String, String> {
        val joined = chapterJoinedText[chapterIdx].orEmpty()
        if (joined.isEmpty()) return "" to ""
        val utf16Idx = ChineseTextLayout.codePointToUtf16Index(joined, codePointOffset)
        val beforeStartCp = (codePointOffset - 32).coerceAtLeast(0)
        val beforeStartUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, beforeStartCp)
        val afterEndCp = codePointOffset + 32
        val afterEndUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, afterEndCp)
        return joined.substring(beforeStartUtf16, utf16Idx) to joined.substring(utf16Idx, afterEndUtf16)
    }

    private fun findPageForOffsetFromCache(chapterIdx: Int, codePointOffset: Int): Int {
        val pages = chapterTableCache[chapterIdx]?.pages ?: return 0
        if (pages.isEmpty()) return 0
        val target = codePointOffset.coerceAtLeast(0)
        for (i in pages.indices) {
            if (target < pages[i].endCharOffset || i == pages.lastIndex) return i
        }
        return 0
    }

    private fun publishPosition(
        chapterIdx: Int,
        pageIdx: Int,
        isUserNavigation: Boolean
    ) {
        if (chapterCount <= 0) return
        val safeChapter = chapterIdx.coerceIn(0, chapterCount - 1)
        val pages = chapterTableCache[safeChapter]?.pages.orEmpty()
        val safePage = if (pages.isNotEmpty()) pageIdx.coerceIn(0, pages.lastIndex) else 0
        val chHref = lazyArchive.spinePaths.getOrElse(safeChapter) { "" }
        val (before, after) = extractBeforeAfterCp(safeChapter, anchorOffsetCp)
        if (before.isNotEmpty() || after.isNotEmpty()) {
            anchorBefore = before
            anchorAfter = after
        }
        val progress = computeProgress(safeChapter, anchorOffsetCp)

        val tocTitle = lazyArchive.tocEntries
            .lastOrNull { it.chapterIndex == safeChapter && (anchorFragment.isBlank() || it.fragment == anchorFragment) }
            ?.title
            ?: lazyArchive.tocEntries.lastOrNull { it.chapterIndex <= safeChapter }?.title
            ?: chapterCache[safeChapter]?.title
            ?: "第 ${safeChapter + 1} 章"

        val totalCachedPages = chapterTableCache.values.sumOf { it.pages.size }.coerceAtLeast(pages.size.coerceAtLeast(1))

        _position.value = ReadingPosition(
            locator = Locator(
                chapterId = "chapter-$safeChapter",
                charOffset = anchorOffsetCp,
                progression = progress,
                snippet = anchorAfter,
                href = chHref,
                before = anchorBefore,
                after = anchorAfter,
                fragment = anchorFragment
            ),
            progress = progress,
            chapterIndex = safeChapter,
            chapterTitle = tocTitle,
            currentPage = safePage,
            totalPages = totalCachedPages,
            isUserNavigation = isUserNavigation
        )
    }

    private fun publishRenderState(isPaginating: Boolean) {
        val current = _position.value
        val prefs = _preferences.value
        val isDual = viewport.isDual && !prefs.isVerticalScroll
        if (prefs.isVerticalScroll) {
            // Keep keys strictly stable across pending -> laid out transitions!
            val chunks = (0 until chapterCount).map { idx ->
                scrollChunkCache[idx] ?: ScrollChunkData(
                    key = "scroll-ch-$idx",
                    chapterIndex = idx,
                    chapterTitle = chapterCache[idx]?.title
                        ?: lazyArchive.tocEntries.firstOrNull { it.chapterIndex == idx }?.title
                        ?: "第 ${idx + 1} 章",
                    totalCodePoints = chapterCache[idx]?.textLength?.coerceAtLeast(1) ?: 1,
                    fragment = PageFragmentResult(emptyList(), 0, 0, 0f, null)
                )
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = true,
                isDualPage = false,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = emptyList(),
                prevPages = emptyList(),
                nextPages = emptyList(),
                scrollChunks = chunks,
                scrollCommand = pendingScrollCommand,
                layoutRevision = layoutRevision,
                isPaginating = isPaginating,
                imageFile = bookFile
            )
        } else {
            val step = if (isDual) 2 else 1
            val pages = chapterTableCache[current.chapterIndex]?.pages.orEmpty()
            val visible = if (pages.isNotEmpty()) {
                if (isDual) listOfNotNull(pages.getOrNull(current.currentPage), pages.getOrNull(current.currentPage + 1))
                else listOfNotNull(pages.getOrNull(current.currentPage))
            } else emptyList()

            val prevPages = when {
                pages.isNotEmpty() && current.currentPage - step >= 0 -> {
                    val p = current.currentPage - step
                    if (isDual) listOfNotNull(pages.getOrNull(p), pages.getOrNull(p + 1))
                    else listOfNotNull(pages.getOrNull(p))
                }
                current.chapterIndex > 0 -> {
                    val prevChPages = chapterTableCache[current.chapterIndex - 1]?.pages.orEmpty()
                    if (prevChPages.isNotEmpty()) {
                        val p = if (isDual && prevChPages.size >= 2) prevChPages.lastIndex - (prevChPages.lastIndex % 2) else prevChPages.lastIndex
                        if (isDual) listOfNotNull(prevChPages.getOrNull(p), prevChPages.getOrNull(p + 1))
                        else listOfNotNull(prevChPages.getOrNull(p))
                    } else emptyList()
                }
                else -> emptyList()
            }

            val nextPages = when {
                pages.isNotEmpty() && current.currentPage + step < pages.size -> {
                    val n = current.currentPage + step
                    if (isDual) listOfNotNull(pages.getOrNull(n), pages.getOrNull(n + 1))
                    else listOfNotNull(pages.getOrNull(n))
                }
                current.chapterIndex + 1 < chapterCount -> {
                    val nextChPages = chapterTableCache[current.chapterIndex + 1]?.pages.orEmpty()
                    if (nextChPages.isNotEmpty()) {
                        if (isDual) listOfNotNull(nextChPages.getOrNull(0), nextChPages.getOrNull(1))
                        else listOfNotNull(nextChPages.getOrNull(0))
                    } else emptyList()
                }
                else -> emptyList()
            }

            _renderState.value = ReaderRenderState(
                isVerticalScroll = false,
                isDualPage = isDual,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = visible,
                prevPages = prevPages,
                nextPages = nextPages,
                scrollChunks = emptyList(),
                scrollCommand = null,
                layoutRevision = layoutRevision,
                isPaginating = isPaginating,
                imageFile = bookFile
            )
        }
    }

    override fun consumeScrollCommand(seq: Long) {
        if (pendingScrollCommand?.seq == seq) {
            pendingScrollCommand = null
            _renderState.value = _renderState.value.copy(scrollCommand = null)
        }
    }

    override fun readImageBytes(entryPath: String): ByteArray? = lazyArchive.readImageBytes(entryPath)

    override fun goTo(locator: Locator, userInitiated: Boolean) {
        ensureOpen()
        if (locator.formatVersion > Locator.CURRENT_VERSION) {
            EpubDiagnostics.record(bookFile.name, locator.chapterId, "Locator 版本过旧")
            return
        }
        val byHref = if (locator.href.isNotBlank()) {
            lazyArchive.spinePaths.indexOfFirst { it.equals(locator.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            locator.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: 0
        }

        // Set the true anchor (never overwritten by page.startCharOffset on relayout)
        anchorChapter = chapter
        anchorOffsetCp = locator.charOffset.coerceAtLeast(0)
        anchorFragment = locator.fragment
        anchorBefore = locator.before
        anchorAfter = locator.after
        pendingLocatorAfter = locator.after
        pendingLocatorProgression = locator.progression

        if (!hasViewport) {
            publishPosition(chapter, 0, isUserNavigation = userInitiated)
            return
        }

        val isTargetCached = if (_preferences.value.isVerticalScroll) {
            scrollChunkCache.containsKey(chapter)
        } else {
            chapterTableCache.containsKey(chapter)
        }
        if (isTargetCached) {
            resolvePendingAnchorIfNeeded(chapter)
            val cachedPage = findPageForOffsetFromCache(chapter, anchorOffsetCp)
            if (_preferences.value.isVerticalScroll) {
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chapter, anchorOffsetCp)
            }
            // Single logical publish when target chapter is already ready
            publishPosition(chapter, cachedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = false)
        } else {
            // Uncached target chapter: lay it out first, then emit ONE scroll command and publish once ready
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = true)
        }
    }

    override fun goToTocItem(tocItem: TocItem) {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (chapterCount - 1).coerceAtLeast(0))
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }
        val offset = if (tocItem.charOffset > 0) {
            tocItem.charOffset
        } else if (tocItem.fragment.isNotBlank()) {
            chapterCache[chIdx]?.blocks?.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = offset,
                progression = computeProgress(chIdx, offset),
                href = chHref,
                fragment = tocItem.fragment
            ),
            userInitiated = true
        )
    }

    override fun nextPage() {
        ensureOpen()
        if (!hasViewport) return
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = chapterTableCache[current.chapterIndex]?.pages
        if (pages == null) {
            scheduleLayout(current.chapterIndex, anchorOffsetCp, userInitiated = false)
            return
        }
        if (current.currentPage + step < pages.size) {
            val nextPageIdx = current.currentPage + step
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[nextPageIdx].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, nextPageIdx, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.chapterIndex + 1 < chapterCount) {
            val nextCh = current.chapterIndex + 1
            anchorChapter = nextCh
            anchorOffsetCp = 0
            anchorFragment = ""
            publishPosition(nextCh, 0, isUserNavigation = true)
            publishRenderState(isPaginating = !chapterTableCache.containsKey(nextCh))
            scheduleLayout(nextCh, 0, userInitiated = true)
        }
    }

    override fun previousPage() {
        ensureOpen()
        if (!hasViewport) return
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = chapterTableCache[current.chapterIndex]?.pages
        if (pages == null) {
            scheduleLayout(current.chapterIndex, anchorOffsetCp, userInitiated = false)
            return
        }
        if (current.currentPage - step >= 0) {
            val prevPageIdx = current.currentPage - step
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[prevPageIdx].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, prevPageIdx, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.currentPage > 0 && step == 2) {
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[0].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, 0, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.chapterIndex > 0) {
            val prevCh = current.chapterIndex - 1
            val prevPages = chapterTableCache[prevCh]?.pages
            if (prevPages != null && prevPages.isNotEmpty()) {
                val target = if (step == 2 && prevPages.size >= 2) {
                    prevPages.lastIndex - (prevPages.lastIndex % 2)
                } else prevPages.lastIndex
                anchorChapter = prevCh
                anchorOffsetCp = prevPages[target].startCharOffset
                anchorFragment = ""
                publishPosition(prevCh, target, isUserNavigation = true)
                publishRenderState(isPaginating = false)
                scheduleLayout(prevCh, anchorOffsetCp, userInitiated = false)
            } else {
                // Paginate previous chapter on background worker and jump to its last page
                anchorChapter = prevCh
                anchorOffsetCp = 0
                anchorFragment = ""
                pendingGoToLastPage = true
                publishRenderState(isPaginating = true)
                scheduleLayout(prevCh, 0, userInitiated = true)
            }
        }
    }

    override fun apply(preferences: ReaderPreferences) {
        ensureOpen()
        if (_preferences.value == preferences) return
        val wasVertical = _preferences.value.isVerticalScroll
        _preferences.value = preferences
        shaper.setFont(preferences.fontKey, preferences.fontFilePath)
        // Never overwrite anchor when changing font/line-height/mode!
        scheduleLayout(
            anchorChapter,
            anchorOffsetCp,
            userInitiated = false,
            emitScrollCmd = (!wasVertical && preferences.isVerticalScroll)
        )
    }

    override fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean) {
        if (closed) return
        if (widthPx <= 0f || heightPx <= 0f || density <= 0f) return
        val newVp = ViewportState(
            widthPx = widthPx.coerceAtLeast(160f * density),
            heightPx = heightPx.coerceAtLeast(220f * density),
            density = density.coerceAtLeast(0.75f),
            isDual = isDual
        )
        if (hasViewport && newVp == viewport) return
        val isFirstViewport = !hasViewport
        hasViewport = true
        viewport = newVp
        scheduleLayout(
            anchorChapter,
            anchorOffsetCp,
            userInitiated = false,
            emitScrollCmd = isFirstViewport && _preferences.value.isVerticalScroll
        )
    }

    override fun onScrollChanged(chapterIndex: Int, scrollFraction: Float) {
        if (closed) return
        val ch = chapterCache[chapterIndex] ?: return
        val clamped = scrollFraction.coerceIn(0f, 1f)
        val offsetCp = (ch.textLength * clamped).toInt().coerceIn(0, ch.textLength)
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, 0, isUserNavigation = true)
        scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
    }

    /** Line-level vertical scroll tracking: converts exact Y offset to the code-point offset of the visible line. */
    override fun onScrollOffsetChanged(chapterIndex: Int, scrollOffsetPx: Int) {
        if (closed) return
        val chunk = scrollChunkCache[chapterIndex] ?: return
        val offsetCp = chunk.fragment.findCharOffsetAtY(scrollOffsetPx.toFloat())
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, 0, isUserNavigation = true)
        scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
    }

    override fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float) {
        if (closed || !_preferences.value.longPressSelect) return
        val textItem = fragment.items.filterIsInstance<DrawItem.TextItem>()
            .firstOrNull { it.rect.contains(tapX, tapY) } ?: return
        val lineText = textItem.text
        if (lineText.isBlank()) return

        var lineUtf16Idx = 0
        for (i in 0 until lineText.length) {
            if (i + 1 < textItem.charPositions.size &&
                tapX >= textItem.charPositions[i] && tapX < textItem.charPositions[i + 1]
            ) {
                lineUtf16Idx = i
                break
            }
            if (i < textItem.charPositions.size && tapX >= textItem.charPositions[i]) {
                lineUtf16Idx = i
            }
        }

        val block = chapterBlocksById[textItem.blockId]
        val chIdx = textItem.chapterIndex
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }

        if (block != null && block.plainText.isNotBlank()) {
            val fullText = block.plainText
            val lineCpInBlock = (textItem.sourceStartOffset - block.charOffset).coerceAtLeast(0)
            val tappedCpInLine = ChineseTextLayout.utf16ToCodePointIndex(lineText, lineUtf16Idx)
            val tappedCpInBlock = lineCpInBlock + tappedCpInLine
            val tappedUtf16InBlock = ChineseTextLayout.codePointToUtf16Index(fullText, tappedCpInBlock)

            val sentence = ChineseTextLayout.sentenceAt(fullText, tappedUtf16InBlock) ?: return
            val startCp = block.charOffset + sentence.startCodePoint
            val endCp = block.charOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref),
                chapterIndex = chIdx,
                startOffsetCp = startCp,
                endOffsetCp = endCp
            )
        } else {
            val sentence = ChineseTextLayout.sentenceAt(lineText, lineUtf16Idx) ?: return
            val startCp = textItem.sourceStartOffset + sentence.startCodePoint
            val endCp = textItem.sourceStartOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref),
                chapterIndex = chIdx,
                startOffsetCp = startCp,
                endOffsetCp = endCp
            )
        }
    }

    override fun updateSelection(chapterIndex: Int, startOffsetCp: Int, endOffsetCp: Int) {
        if (closed || !_preferences.value.longPressSelect) return
        val joined = chapterJoinedText[chapterIndex] ?: return
        val totalCp = joined.codePointCount(0, joined.length)
        if (totalCp <= 0) return
        val rawStart = startOffsetCp.coerceIn(0, totalCp - 1)
        val rawEnd = endOffsetCp.coerceIn(0, totalCp)
        val safeStart = minOf(rawStart, rawEnd)
        val safeEnd = maxOf(rawStart, rawEnd).coerceAtLeast((safeStart + 1).coerceAtMost(totalCp))
        if (safeEnd <= safeStart) return
        val uStart = ChineseTextLayout.codePointToUtf16Index(joined, safeStart)
        val uEnd = ChineseTextLayout.codePointToUtf16Index(joined, safeEnd)
        if (uEnd <= uStart) return
        val selectedText = joined.substring(uStart, uEnd)
        if (selectedText.isBlank()) return
        val chHref = lazyArchive.spinePaths.getOrElse(chapterIndex) { "" }
        _selection.value = TextSelection(
            text = selectedText,
            start = Locator("chapter-$chapterIndex", safeStart, computeProgress(chapterIndex, safeStart), selectedText.take(32), href = chHref),
            end = Locator("chapter-$chapterIndex", safeEnd, computeProgress(chapterIndex, safeEnd), selectedText.take(32), href = chHref),
            chapterIndex = chapterIndex,
            startOffsetCp = safeStart,
            endOffsetCp = safeEnd
        )
    }

    override fun clearSelection() {
        if (!closed) _selection.value = null
    }

    override fun sentences(from: Locator): Flow<Sentence> = flow {
        ensureOpen()
        val startChapter = from.chapterId.removePrefix("chapter-").toIntOrNull()
            ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: 0
        for (chIdx in startChapter until chapterCount) {
            val chapter = loadChapter(chIdx) ?: continue
            val minOffset = if (chIdx == startChapter) from.charOffset else 0
            for (block in chapter.blocks) {
                val text = block.plainText
                if (text.isBlank()) continue
                for (sentence in ChineseTextLayout.splitSentences(text)) {
                    val startCp = block.charOffset + sentence.startCodePoint
                    if (startCp >= minOffset) {
                        val prog = computeProgress(chIdx, startCp)
                        emit(
                            Sentence(
                                text = sentence.text,
                                locator = Locator(
                                    chapterId = "chapter-$chIdx",
                                    charOffset = startCp,
                                    progression = prog,
                                    snippet = sentence.text.take(32),
                                    href = chapter.href
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    override fun close() {
        closed = true
        layoutJob?.cancel()
        sessionScope.cancel()
        _selection.value = null
        chapterCache.clear()
        chapterTableCache.clear()
        scrollChunkCache.clear()
        chapterJoinedText.clear()
        chapterBlocksById.clear()
        lazyArchive.close()
    }
}
