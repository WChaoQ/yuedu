package com.yuedu.reader.engine

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import java.io.File
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
    @Volatile
    private var activeFontKey: String = ReaderPreferences.FONT_SERIF

    @Volatile
    private var activeFontPath: String? = null

    override fun setFont(fontKey: String, fontFilePath: String?) {
        activeFontKey = fontKey
        activeFontPath = fontFilePath
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface =
        TypefaceFactory.resolve(monospace, fontKey, fontFilePath)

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
 * - Paginates on a dedicated single-thread executor dispatcher,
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
                val session = RealBookSession(
                    bookId = bookId,
                    bookFile = bookFile,
                    lazyArchive = result.archive,
                    shaper = textShaperFactory(),
                    onClosed = { id -> sessions.remove(id) }
                )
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
    val isVerticalScroll: Boolean,
    val fontKey: String
)

private data class ViewportState(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val isDual: Boolean
)

/** Thin compatibility wrapper delegating to [ReaderPalette]. */
object ReaderThemePalette {
    data class ThemeArgb(val bgArgb: Long, val fgArgb: Long)

    val themes: List<ThemeArgb> = ReaderPalette.ALL.map { p ->
        ThemeArgb(
            bgArgb = p.background.toLong() and 0xFFFFFFFFL,
            fgArgb = p.text.toLong() and 0xFFFFFFFFL
        )
    }

    fun argbFor(themeIndex: Int): ThemeArgb = themes.getOrElse(themeIndex) { themes.first() }
}

private class RealBookSession(
    override val bookId: String,
    private val bookFile: File,
    private val lazyArchive: EpubPackageParser.LazyEpubArchive,
    private val shaper: TextShaper,
    private val onClosed: (String) -> Unit = {}
) : BookSession {
    @Volatile
    private var closed = false
    @Volatile private var currentBookContext: BookContext = BookContext()
    @Volatile private var baselineComputed = false
    @Volatile private var layoutThreadId: Long = -1L

    // A true dedicated thread is required because cache ownership is thread-confined.
    // limitedParallelism(1) serializes tasks but may resume them on different pool threads.
    private val layoutDispatcher = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "YueduLayout").apply { isDaemon = true }
    }.asCoroutineDispatcher()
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

    private val _tocState = MutableStateFlow(lazyArchive.toc)
    override val tocState: StateFlow<List<TocItem>> = _tocState.asStateFlow()
    override val toc: List<TocItem> get() = _tocState.value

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
    private val commandMutex = Mutex()
    private val chapterLayoutJobs = ConcurrentHashMap<Int, Job>()
    private var layoutJob: Job? = null

    @Volatile
    private var scrollCommandSeq = 0L
    @Volatile
    private var pendingScrollCommand: ScrollCommand? = null

    // All mutable caches are touched strictly on layoutDispatcher (or read via ConcurrentHashMap).
    private val chapterCache = ConcurrentHashMap<Int, EpubChapter>()
    private val chapterTableCache = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollSliceCache = ConcurrentHashMap<Int, List<ScrollChunkData>>()
    private val chapterJoinedText = ConcurrentHashMap<Int, String>()
    private val chapterCodePointIndex = ConcurrentHashMap<Int, CodePointIndex>()
    private val chapterBlocksById = ConcurrentHashMap<String, EpubBlock>()
    private val chapterBlockIds = ConcurrentHashMap<Int, List<String>>()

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

    private fun markLayoutThread() {
        val current = Thread.currentThread().id
        if (layoutThreadId == -1L) {
            layoutThreadId = current
        } else {
            check(current == layoutThreadId) {
                "layoutDispatcher resumed on a different thread"
            }
        }
    }

    private fun checkLayoutThread() {
        check(layoutThreadId != -1L && Thread.currentThread().id == layoutThreadId) {
            "loadChapter/cache mutation must run on the dedicated layout thread"
        }
    }

    private fun loadChapter(chapterIndex: Int): EpubChapter? {
        checkLayoutThread()
        if (chapterIndex !in 0 until chapterCount) return null
        chapterCache[chapterIndex]?.let { return it }
        val ch = lazyArchive.getOrParseChapter(chapterIndex) ?: return null
        chapterCache[chapterIndex] = ch
        // Unified offset text: excludes image alt so charOffset matches joined text strictly!
        val joined = ch.offsetJoinedText
        chapterJoinedText[chapterIndex] = joined
        chapterCodePointIndex[chapterIndex] = CodePointIndex(joined)
        val ids = ArrayList<String>(ch.blocks.size)
        ch.blocks.forEach { block ->
            chapterBlocksById[block.id] = block
            ids += block.id
        }
        chapterBlockIds[chapterIndex] = ids
        if (!baselineComputed && ch.textLength >= 500) {
            baselineComputed = true
            updateBookContextBaseline(listOf(ch))
        }
        resolveTocFragmentsForChapter(chapterIndex, ch)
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
            isVerticalScroll = prefs.isVerticalScroll,
            fontKey = prefs.fontKey
        )
    }

    private fun buildSpace(key: LayoutKey): ConstraintSpace {
        val base = ReaderPalette.LIGHT
        return ConstraintSpace(
            widthPx = key.contentWidthPx,
            heightPx = key.contentHeightPx,
            density = key.density,
            fontSizePx = key.fontSizeSp * key.density,
            lineHeightMultiplier = key.lineHeightMultiplier,
            themeFgArgb = base.text.toLong() and 0xFFFFFFFFL,
            themeBgArgb = base.background.toLong() and 0xFFFFFFFFL,
            ignoreBreaksAndOrphans = key.isVerticalScroll,
            bookContext = currentBookContext
        )
    }

    private fun resolveTocFragmentsForChapter(chapterIndex: Int, ch: EpubChapter) {
        val currentToc = _tocState.value
        var changed = false
        val updated = currentToc.map { item ->
            if (item.index == chapterIndex && item.fragment.isNotBlank() && item.charOffset == 0) {
                val block = ch.blocks.firstOrNull { item.fragment in it.anchorIds }
                if (block != null && block.charOffset != 0) {
                    changed = true
                    item.copy(charOffset = block.charOffset)
                } else item
            } else item
        }
        if (changed) {
            _tocState.value = updated
        }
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
            if (desiredKey.isVerticalScroll) scrollSliceCache.containsKey(ch)
            else chapterTableCache.containsKey(ch)
        }
        val keyChanged = desiredKey != appliedLayoutKey
        if (!keyChanged && hasAllWindow) {
            resolvePendingAnchorIfNeeded(safeTargetCh)
            val resolvedPage = findPageForOffsetFromCache(safeTargetCh, anchorOffsetCp)
            if (emitScrollCmd && desiredKey.isVerticalScroll) {
                val sliceIdx = findSliceForOffset(safeTargetCh, anchorOffsetCp)
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, safeTargetCh, anchorOffsetCp, targetSliceIndex = sliceIdx)
            }
            publishPosition(safeTargetCh, resolvedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            return
        }

        // Only cancel & invalidate caches when LayoutKey actually changed.
        // Scrolling within the same LayoutKey never cancels ongoing prefetch jobs.
        val gen = if (keyChanged) ++layoutGeneration else layoutGeneration
        if (keyChanged) {
            layoutJob?.cancel()
            chapterLayoutJobs.values.forEach { it.cancel() }
            chapterLayoutJobs.clear()
        }
        val hasTargetCached = if (desiredKey.isVerticalScroll) {
            scrollSliceCache.containsKey(safeTargetCh)
        } else {
            chapterTableCache.containsKey(safeTargetCh)
        }
        if (keyChanged || !hasTargetCached) {
            _engineState.value = EngineState.Paginating
            publishRenderState(isPaginating = true)
        }

        val job = sessionScope.launch {
            markLayoutThread()
            if (closed || gen != layoutGeneration) return@launch
            val space = buildSpace(desiredKey)
            val ordered = listOf(safeTargetCh) + needWindow.filter { it != safeTargetCh }
            var swappedRevision = false

            for (chIdx in ordered) {
                if (closed || gen != layoutGeneration) return@launch
                if (!keyChanged && chapterLayoutJobs[chIdx]?.isActive == true && chIdx != safeTargetCh) {
                    continue
                }
                val ch = loadChapter(chIdx) ?: continue
                if (chIdx == safeTargetCh) {
                    resolvePendingAnchorIfNeeded(chIdx)
                }

                if (desiredKey.isVerticalScroll) {
                    if (keyChanged || !scrollSliceCache.containsKey(chIdx)) {
                        val table = layoutEngine.paginateChapter(
                            chapterIndex = chIdx,
                            blocks = ch.blocks,
                            space = space,
                            shouldCancel = { closed || gen != layoutGeneration }
                        )
                        if (closed || gen != layoutGeneration) return@launch
                        val nextRev = if (keyChanged && !swappedRevision) layoutRevision + 1 else layoutRevision
                        val slices = table.pages.mapIndexed { sIdx, page ->
                            ScrollChunkData(
                                key = "scroll-ch-$chIdx-s-$sIdx",
                                chapterIndex = chIdx,
                                chapterTitle = ch.title,
                                totalCodePoints = ch.textLength.coerceAtLeast(1),
                                fragment = page,
                                sliceIndex = sIdx,
                                pageKey = PageKey(chIdx, sIdx, nextRev)
                            )
                        }
                        if (keyChanged && !swappedRevision) {
                            // Retain old pagination until the new target chapter finishes, then swap atomically.
                            chapterTableCache.clear()
                            scrollSliceCache.clear()
                            layoutRevision = nextRev
                            swappedRevision = true
                        }
                        scrollSliceCache[chIdx] = slices
                    }
                } else {
                    if (keyChanged || !chapterTableCache.containsKey(chIdx)) {
                        val table = layoutEngine.paginateChapter(
                            chapterIndex = chIdx,
                            blocks = ch.blocks,
                            space = space,
                            shouldCancel = { closed || gen != layoutGeneration }
                        )
                        if (closed || gen != layoutGeneration) return@launch
                        if (keyChanged && !swappedRevision) {
                            chapterTableCache.clear()
                            scrollSliceCache.clear()
                            layoutRevision++
                            swappedRevision = true
                        }
                        chapterTableCache[chIdx] = table
                    }
                }

                if (chIdx == safeTargetCh) {
                    appliedLayoutKey = desiredKey
                    if (emitScrollCmd && desiredKey.isVerticalScroll) {
                        val sliceIdx = findSliceForOffset(chIdx, anchorOffsetCp)
                        pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chIdx, anchorOffsetCp, targetSliceIndex = sliceIdx)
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
            pruneCachesAround(safeTargetCh)
            appliedLayoutKey = desiredKey
            _engineState.value = EngineState.Ready
            publishRenderState(isPaginating = false)
        }
        chapterLayoutJobs[safeTargetCh] = job
        if (keyChanged) layoutJob = job
        job.invokeOnCompletion { chapterLayoutJobs.remove(safeTargetCh, job) }
    }

    /**
     * Resolves locator across book editions using Readium's fallback order:
     * 1. Context text snippet (`before` / `after`)
     * 2. HTML ID (`fragment`)
     * 3. Chapter/book `progression`
     */
    private fun resolvePendingAnchorIfNeeded(chapterIdx: Int) {
        val ch = chapterCache[chapterIdx] ?: return
        val joined = chapterJoinedText[chapterIdx].orEmpty()
        val cpIdx = chapterCodePointIndex[chapterIdx]

        // 1. Text snippet match (before/after context)
        val probeAfter = pendingLocatorAfter.take(12)
        val probeBefore = anchorBefore.takeLast(12)
        if (probeAfter.isNotBlank() || probeBefore.isNotBlank()) {
            val probeUtf16 = cpIdx?.codePointToUtf16(anchorOffsetCp)
                ?: ChineseTextLayout.codePointToUtf16Index(joined, anchorOffsetCp)
            var matched = false
            if (probeAfter.isNotBlank()) {
                val atOffset = if (probeUtf16 in joined.indices) {
                    joined.substring(probeUtf16, (probeUtf16 + probeAfter.length).coerceAtMost(joined.length))
                } else ""
                if (atOffset == probeAfter) {
                    matched = true
                } else {
                    val foundUtf16 = findClosestIndex(joined, probeAfter, probeUtf16)
                    if (foundUtf16 >= 0) {
                        anchorOffsetCp = cpIdx?.utf16ToCodePoint(foundUtf16)
                            ?: ChineseTextLayout.utf16ToCodePointIndex(joined, foundUtf16)
                        matched = true
                    }
                }
            }
            if (!matched && probeBefore.isNotBlank()) {
                val foundBeforeUtf16 = findClosestIndex(joined, probeBefore, (probeUtf16 - probeBefore.length).coerceAtLeast(0))
                if (foundBeforeUtf16 >= 0) {
                    val afterBeforeUtf16 = (foundBeforeUtf16 + probeBefore.length).coerceAtMost(joined.length)
                    anchorOffsetCp = cpIdx?.utf16ToCodePoint(afterBeforeUtf16)
                        ?: ChineseTextLayout.utf16ToCodePointIndex(joined, afterBeforeUtf16)
                    matched = true
                }
            }
            if (matched) {
                pendingLocatorAfter = ""
                pendingLocatorProgression = 0f
                return
            }
        }

        // 2. HTML ID fragment match
        if (anchorFragment.isNotBlank()) {
            val block = ch.blocks.firstOrNull { anchorFragment in it.anchorIds }
            if (block != null) {
                anchorOffsetCp = block.charOffset
                pendingLocatorAfter = ""
                pendingLocatorProgression = 0f
                return
            }
        }

        // 3. Progression fallback
        if (pendingLocatorProgression > 0f && anchorOffsetCp > ch.textLength) {
            anchorOffsetCp = (ch.textLength * pendingLocatorProgression).toInt().coerceIn(0, ch.textLength)
        }
        pendingLocatorAfter = ""
        pendingLocatorProgression = 0f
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

    /** Extracts surrounding snippet strictly using O(log p) [CodePointIndex]. */
    private fun extractBeforeAfterCp(chapterIdx: Int, codePointOffset: Int): Pair<String, String> {
        val joined = chapterJoinedText[chapterIdx].orEmpty()
        if (joined.isEmpty()) return "" to ""
        val cpIdx = chapterCodePointIndex[chapterIdx]
        val utf16Idx = cpIdx?.codePointToUtf16(codePointOffset)
            ?: ChineseTextLayout.codePointToUtf16Index(joined, codePointOffset)
        val beforeStartCp = (codePointOffset - 32).coerceAtLeast(0)
        val beforeStartUtf16 = cpIdx?.codePointToUtf16(beforeStartCp)
            ?: ChineseTextLayout.codePointToUtf16Index(joined, beforeStartCp)
        val afterEndCp = codePointOffset + 32
        val afterEndUtf16 = cpIdx?.codePointToUtf16(afterEndCp)
            ?: ChineseTextLayout.codePointToUtf16Index(joined, afterEndCp)
        return joined.substring(beforeStartUtf16, utf16Idx) to joined.substring(utf16Idx, afterEndUtf16)
    }

    private fun findSliceForOffset(chapterIdx: Int, codePointOffset: Int): Int {
        val slices = scrollSliceCache[chapterIdx] ?: return 0
        if (slices.isEmpty()) return 0
        val target = codePointOffset.coerceAtLeast(0)
        for (i in slices.indices) {
            if (target < slices[i].fragment.endCharOffset || i == slices.lastIndex) return i
        }
        return 0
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

        val tocTitle = _tocState.value
            .lastOrNull { it.index < safeChapter || (it.index == safeChapter && it.charOffset <= anchorOffsetCp) }
            ?.title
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
            // Each laid-out chapter expands into ~1-screen-high slices; pending chapters keep a stable placeholder key.
            val chunks = ArrayList<ScrollChunkData>(chapterCount * 2)
            for (idx in 0 until chapterCount) {
                val slices = scrollSliceCache[idx]
                if (!slices.isNullOrEmpty()) {
                    chunks.addAll(slices)
                } else {
                    chunks += ScrollChunkData(
                        key = "scroll-ch-$idx-s-0",
                        chapterIndex = idx,
                        chapterTitle = chapterCache[idx]?.title
                            ?: _tocState.value.firstOrNull { it.index == idx }?.title
                            ?: "第 ${idx + 1} 章",
                        totalCodePoints = chapterCache[idx]?.textLength?.coerceAtLeast(1) ?: 1,
                        fragment = PageFragmentResult(emptyList(), 0, 0, 0f, null),
                        sliceIndex = 0,
                        pageKey = PageKey(idx, 0, layoutRevision)
                    )
                }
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

            var prevChIdx = -1
            var prevPgIdx = -1
            val prevPages = when {
                pages.isNotEmpty() && current.currentPage - step >= 0 -> {
                    val p = current.currentPage - step
                    prevChIdx = current.chapterIndex
                    prevPgIdx = p
                    if (isDual) listOfNotNull(pages.getOrNull(p), pages.getOrNull(p + 1))
                    else listOfNotNull(pages.getOrNull(p))
                }
                current.chapterIndex > 0 -> {
                    val prevChPages = chapterTableCache[current.chapterIndex - 1]?.pages.orEmpty()
                    if (prevChPages.isNotEmpty()) {
                        val p = if (isDual && prevChPages.size >= 2) prevChPages.lastIndex - (prevChPages.lastIndex % 2) else prevChPages.lastIndex
                        prevChIdx = current.chapterIndex - 1
                        prevPgIdx = p
                        if (isDual) listOfNotNull(prevChPages.getOrNull(p), prevChPages.getOrNull(p + 1))
                        else listOfNotNull(prevChPages.getOrNull(p))
                    } else emptyList()
                }
                else -> emptyList()
            }

            var nextChIdx = -1
            var nextPgIdx = -1
            val nextPages = when {
                pages.isNotEmpty() && current.currentPage + step < pages.size -> {
                    val n = current.currentPage + step
                    nextChIdx = current.chapterIndex
                    nextPgIdx = n
                    if (isDual) listOfNotNull(pages.getOrNull(n), pages.getOrNull(n + 1))
                    else listOfNotNull(pages.getOrNull(n))
                }
                current.chapterIndex + 1 < chapterCount -> {
                    val nextChPages = chapterTableCache[current.chapterIndex + 1]?.pages.orEmpty()
                    if (nextChPages.isNotEmpty()) {
                        nextChIdx = current.chapterIndex + 1
                        nextPgIdx = 0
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
                prevChapterIndex = prevChIdx,
                prevPageIndex = prevPgIdx,
                nextChapterIndex = nextChIdx,
                nextPageIndex = nextPgIdx,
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

    override fun openLink(href: String, chapterIndex: Int) {
        val raw = href.trim()
        if (raw.isEmpty()) return
        val basePath = lazyArchive.spinePaths.getOrNull(chapterIndex) ?: return
        runCatching {
            val targetUri = URI(basePath).resolve(URI(raw)).normalize()
            val targetPath = targetUri.path.orEmpty().removePrefix("/")
            val targetChapter = lazyArchive.spinePaths.indexOfFirst { candidate ->
                candidate.removePrefix("/") == targetPath ||
                    candidate.removePrefix("./") == targetPath ||
                    candidate.endsWith("/$targetPath")
            }
            if (targetChapter >= 0) {
                goTo(
                    Locator(
                        chapterId = "chapter-$targetChapter",
                        charOffset = 0,
                        progression = computeProgress(targetChapter, 0),
                        href = lazyArchive.spinePaths[targetChapter],
                        fragment = targetUri.fragment.orEmpty()
                    ),
                    userInitiated = true
                )
            }
        }
    }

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
            scrollSliceCache.containsKey(chapter)
        } else {
            chapterTableCache.containsKey(chapter)
        }
        if (isTargetCached) {
            resolvePendingAnchorIfNeeded(chapter)
            val cachedPage = findPageForOffsetFromCache(chapter, anchorOffsetCp)
            if (_preferences.value.isVerticalScroll) {
                val sliceIdx = findSliceForOffset(chapter, anchorOffsetCp)
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chapter, anchorOffsetCp, targetSliceIndex = sliceIdx)
            }
            publishPosition(chapter, cachedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = false)
        } else {
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = true)
        }
    }

    /** Serialized suspending navigation returning [NavResult] when the target chapter/page is ready. */
    override suspend fun goTo(target: Locator): NavResult = commandMutex.withLock {
        if (closed) return@withLock NavResult.Failed("会话已关闭")
        if (target.formatVersion > Locator.CURRENT_VERSION) {
            return@withLock NavResult.Failed("Locator 版本不支持")
        }
        val byHref = if (target.href.isNotBlank()) {
            lazyArchive.spinePaths.indexOfFirst { it.equals(target.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            target.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: return@withLock NavResult.Failed("章节无效")
        }

        anchorChapter = chapter
        anchorOffsetCp = target.charOffset.coerceAtLeast(0)
        anchorFragment = target.fragment
        anchorBefore = target.before
        anchorAfter = target.after
        pendingLocatorAfter = target.after
        pendingLocatorProgression = target.progression

        if (!hasViewport) {
            publishPosition(chapter, 0, isUserNavigation = true)
            return@withLock NavResult.Arrived(_position.value)
        }

        return@withLock withContext(layoutDispatcher) {
            markLayoutThread()
            if (closed) return@withContext NavResult.Failed("会话已关闭")
            val ch = loadChapter(chapter) ?: return@withContext NavResult.Failed("无法解析章节")
            resolvePendingAnchorIfNeeded(chapter)
            val key = currentLayoutKey()
            val space = buildSpace(key)
            if (key.isVerticalScroll) {
                val slices = scrollSliceCache[chapter] ?: run {
                    val table = layoutEngine.paginateChapter(chapter, ch.blocks, space, shouldCancel = { closed })
                    table.pages.mapIndexed { sIdx, page ->
                        ScrollChunkData(
                            key = "scroll-ch-$chapter-s-$sIdx",
                            chapterIndex = chapter,
                            chapterTitle = ch.title,
                            totalCodePoints = ch.textLength.coerceAtLeast(1),
                            fragment = page,
                            sliceIndex = sIdx,
                            pageKey = PageKey(chapter, sIdx, layoutRevision)
                        )
                    }.also { scrollSliceCache[chapter] = it }
                }
                val sliceIdx = findSliceForOffset(chapter, anchorOffsetCp)
                appliedLayoutKey = key
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chapter, anchorOffsetCp, targetSliceIndex = sliceIdx)
                publishPosition(chapter, sliceIdx, isUserNavigation = true)
                _engineState.value = EngineState.Ready
                publishRenderState(isPaginating = false)
                NavResult.Arrived(_position.value)
            } else {
                val table = chapterTableCache[chapter] ?: layoutEngine.paginateChapter(
                    chapterIndex = chapter,
                    blocks = ch.blocks,
                    space = space,
                    shouldCancel = { closed }
                ).also { chapterTableCache[chapter] = it }
                appliedLayoutKey = key
                val pageIdx = findPageForOffsetFromCache(chapter, anchorOffsetCp)
                publishPosition(chapter, pageIdx, isUserNavigation = true)
                _engineState.value = EngineState.Ready
                publishRenderState(isPaginating = false)
                NavResult.Arrived(_position.value)
            }
        }
    }

    override suspend fun goToTocItemSuspending(tocItem: TocItem): NavResult {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (chapterCount - 1).coerceAtLeast(0))
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }
        val offset = if (tocItem.charOffset > 0) {
            tocItem.charOffset
        } else if (tocItem.fragment.isNotBlank()) {
            chapterCache[chIdx]?.blocks?.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        return goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = offset,
                progression = computeProgress(chIdx, offset),
                href = chHref,
                fragment = tocItem.fragment
            )
        )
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

    /** Line-level vertical scroll tracking: converts exact Y offset to code-point offset without cancelling prefetch. */
    override fun onScrollOffsetChanged(chapterIndex: Int, scrollOffsetPx: Int) {
        if (closed) return
        val slices = scrollSliceCache[chapterIndex] ?: return
        val firstSlice = slices.firstOrNull() ?: return
        val offsetCp = firstSlice.fragment.findCharOffsetAtY(scrollOffsetPx.toFloat())
        val chapterChanged = anchorChapter != chapterIndex
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, 0, isUserNavigation = true)
        if (chapterChanged) {
            scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
        }
    }

    /** Slice-level vertical scroll tracking: called on scroll stop or throttled (>=250ms). */
    override fun onVisibleSlice(chapterIndex: Int, sliceIndex: Int, offsetPx: Int) {
        if (closed) return
        val slice = scrollSliceCache[chapterIndex]?.getOrNull(sliceIndex) ?: return
        val offsetCp = slice.fragment.findCharOffsetAtY(offsetPx.toFloat())
        val chapterChanged = anchorChapter != chapterIndex
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, sliceIndex, isUserNavigation = true)
        if (chapterChanged) {
            scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
        }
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
        val cpIdx = chapterCodePointIndex[chapterIndex]
        val uStart = cpIdx?.codePointToUtf16(safeStart) ?: ChineseTextLayout.codePointToUtf16Index(joined, safeStart)
        val uEnd = cpIdx?.codePointToUtf16(safeEnd) ?: ChineseTextLayout.codePointToUtf16Index(joined, safeEnd)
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
        markLayoutThread()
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
    }.flowOn(layoutDispatcher)

    override fun close() {
        closed = true
        layoutJob?.cancel()
        chapterLayoutJobs.values.forEach { it.cancel() }
        chapterLayoutJobs.clear()
        sessionScope.cancel()
        layoutDispatcher.close()
        _selection.value = null
        chapterCache.clear()
        chapterTableCache.clear()
        scrollSliceCache.clear()
        chapterJoinedText.clear()
        chapterCodePointIndex.clear()
        chapterBlocksById.clear()
        chapterBlockIds.clear()
        lazyArchive.close()
        onClosed(bookId)
    }

    /** Computes and caches the book's body baseline font-size scale from initial chapters (>= 2000 chars). */
    fun updateBookContextBaseline(chapters: List<EpubChapter>) {
        val baseline = StylePolicy.computeBaseline(chapters)
        currentBookContext = BookContext(baselineFontScale = baseline)
    }

    /** Resolves a footnote href (same-file `#id` or cross-file `notes.xhtml#n3`). */
    override suspend fun resolveFootnote(href: String, currentChapterIndex: Int): List<EpubBlock>? =
        withContext(layoutDispatcher) {
            if (closed) return@withContext null
            markLayoutThread()
            val frag = href.substringAfter('#', "").trim()
            val filePart = href.substringBefore('#', "").trim()
            val targetChapter = if (filePart.isEmpty()) {
                loadChapter(currentChapterIndex)
            } else {
                val normalized = filePart.trimStart('/')
                val resolvedIdx = lazyArchive.spinePaths.indexOfFirst {
                    it.equals(normalized, ignoreCase = true) ||
                        it.endsWith("/$normalized", ignoreCase = true) ||
                        it.substringAfterLast('/').equals(normalized.substringAfterLast('/'), ignoreCase = true)
                }.takeIf { it >= 0 } ?: currentChapterIndex
                loadChapter(resolvedIdx)
            } ?: return@withContext null
            if (frag.isNotEmpty()) {
                targetChapter.footnotes[frag]?.let { return@withContext it }
                targetChapter.blocks.firstOrNull { frag in it.anchorIds }?.let { return@withContext listOf(it) }
            }
            null
        }

    /** Finds the occurrence of [probe] in [haystack] closest to [targetOffset] (Section 6). */
    private fun findClosestIndex(haystack: String, probe: String, targetOffset: Int): Int {
        if (probe.isEmpty() || haystack.isEmpty()) return -1
        var bestIdx = -1
        var bestDist = Int.MAX_VALUE
        var idx = haystack.indexOf(probe)
        while (idx >= 0) {
            val dist = kotlin.math.abs(idx - targetOffset)
            if (dist < bestDist) {
                bestDist = dist
                bestIdx = idx
            }
            idx = haystack.indexOf(probe, idx + 1)
        }
        return bestIdx
    }

    /** Retains only chapters within [windowRadius] of [centerChapter] to bound memory growth. */
    fun pruneCachesAround(centerChapter: Int, windowRadius: Int = 2) {
        val keepRange = (centerChapter - windowRadius)..(centerChapter + windowRadius)
        chapterCache.keys.filter { it !in keepRange }.forEach { chapterCache.remove(it) }
        chapterTableCache.keys.filter { it !in keepRange }.forEach { chapterTableCache.remove(it) }
        scrollSliceCache.keys.filter { it !in keepRange }.forEach { scrollSliceCache.remove(it) }
        chapterJoinedText.keys.filter { it !in keepRange }.forEach { chapterJoinedText.remove(it) }
        chapterCodePointIndex.keys.filter { it !in keepRange }.forEach { chapterCodePointIndex.remove(it) }
        chapterBlockIds.keys.filter { it !in keepRange }.forEach { prunedCh ->
            chapterBlockIds.remove(prunedCh)?.forEach { blockId -> chapterBlocksById.remove(blockId) }
        }
        lazyArchive.pruneChaptersAround(centerChapter, windowRadius)
    }
}
