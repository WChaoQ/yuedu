package com.yuedu.reader.engine

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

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
 * - Uses SHA-256 [canonicalBookId] when supplied by importer/repository.
 * - Paginates lazily (current chapter +/- 1) on a session-owned coroutine scope.
 * - Emits immutable [ReaderRenderState] display lists consumed by [ReaderPageView].
 */
class RealReaderEngine(
    private val textShaperFactory: () -> TextShaper = { AndroidTextShaper() }
) : ReaderEngine, BookSessionFactory {
    private val sessions = ConcurrentHashMap<String, RealBookSession>()

    override suspend fun open(bookFile: File, canonicalBookId: String?): OpenResult =
        kotlinx.coroutines.withContext(Dispatchers.IO) {
            when (val result = EpubPackageParser.parse(bookFile)) {
                is EpubPackageParser.ParseResult.Corrupt -> OpenResult.Corrupt(result.reason)
                is EpubPackageParser.ParseResult.DrmProtected -> OpenResult.DrmProtected(result.reason)
                is EpubPackageParser.ParseResult.Success -> {
                    val bookId = canonicalBookId?.takeIf(String::isNotBlank)
                        ?: ImportHashHelper.sha256(bookFile)
                    val session = RealBookSession(bookId, bookFile, result.book, textShaperFactory())
                    sessions[bookId] = session
                    OpenResult.Success(session, result.book.metadata)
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
    private val book: EpubBookData,
    private val shaper: TextShaper
) : BookSession {
    @Volatile
    private var closed = false

    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val layoutEngine = EpubLayoutEngine(shaper)

    override val toc: List<TocItem> = book.toc

    private val _preferences = MutableStateFlow(ReaderPreferences())
    override val preferences: StateFlow<ReaderPreferences> = _preferences.asStateFlow()

    private val _selection = MutableStateFlow<TextSelection?>(null)
    override val selection: StateFlow<TextSelection?> = _selection.asStateFlow()

    private val _renderState = MutableStateFlow(ReaderRenderState(imageFile = bookFile))
    override val renderState: StateFlow<ReaderRenderState> = _renderState.asStateFlow()

    private val _position = MutableStateFlow(initialPosition())
    override val position: StateFlow<ReadingPosition> = _position.asStateFlow()

    private var viewport = ViewportState(900f, 1600f, 2.75f, false)

    @Volatile
    private var appliedLayoutKey: LayoutKey? = null

    @Volatile
    private var layoutGeneration = 0
    private var layoutJob: Job? = null

    private val chapterTableCache = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollChunkCache = ConcurrentHashMap<Int, ScrollChunkData>()
    private val chapterJoinedText = HashMap<Int, String>()
    private val chapterBlocksById = HashMap<String, EpubBlock>()

    init {
        book.chapters.forEachIndexed { chIdx, ch ->
            chapterJoinedText[chIdx] = ch.blocks.joinToString("") { it.plainText }
            ch.blocks.forEach { block -> chapterBlocksById[block.id] = block }
        }
        // Fast initial layout for chapter 0 only so opening is near-instant
        val space = buildSpace(currentLayoutKey())
        val ch0 = book.chapters.firstOrNull()
        if (ch0 != null) {
            chapterTableCache[0] = layoutEngine.paginateChapter(0, ch0.blocks, space)
        }
        updatePosition(0, 0, isUserNavigation = false)
        publishRenderState()
    }

    private fun initialPosition() = ReadingPosition(
        locator = Locator("chapter-0", 0, 0f, href = book.chapters.firstOrNull()?.href.orEmpty()),
        progress = 0f,
        chapterIndex = 0,
        chapterTitle = book.chapters.firstOrNull()?.title.orEmpty(),
        currentPage = 0,
        totalPages = 1,
        isUserNavigation = false
    )

    private fun ensureOpen() {
        check(!closed) { "BookSession is already closed" }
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

    private fun scheduleLayout(
        targetChapter: Int = _position.value.chapterIndex,
        targetOffsetCp: Int = _position.value.locator.charOffset,
        userInitiated: Boolean = false
    ) {
        if (closed) return
        val desiredKey = currentLayoutKey()
        val prefs = _preferences.value
        shaper.setFont(prefs.fontKey, prefs.fontFilePath)

        val needWindow = windowChapters(targetChapter)
        val hasAllWindow = needWindow.all { ch ->
            if (desiredKey.isVerticalScroll) scrollChunkCache.containsKey(ch)
            else chapterTableCache.containsKey(ch)
        }
        if (desiredKey == appliedLayoutKey && hasAllWindow) {
            updatePosition(targetChapter, findPageForOffset(targetChapter, targetOffsetCp), isUserNavigation = userInitiated)
            publishRenderState()
            return
        }

        val gen = ++layoutGeneration
        val keyChanged = desiredKey != appliedLayoutKey
        layoutJob?.cancel()
        layoutJob = sessionScope.launch {
            if (closed || gen != layoutGeneration) return@launch
            if (keyChanged) {
                chapterTableCache.clear()
                scrollChunkCache.clear()
            }
            val space = buildSpace(desiredKey)
            val infSpace = space.copy(heightPx = Float.POSITIVE_INFINITY)

            for (chIdx in needWindow) {
                if (closed || gen != layoutGeneration) return@launch
                val ch = book.chapters.getOrNull(chIdx) ?: continue
                if (!chapterTableCache.containsKey(chIdx)) {
                    chapterTableCache[chIdx] = layoutEngine.paginateChapter(chIdx, ch.blocks, space)
                }
                if (desiredKey.isVerticalScroll && !scrollChunkCache.containsKey(chIdx)) {
                    val frag = layoutEngine.layout(chIdx, ch.blocks, infSpace, BreakToken(0, 0))
                    scrollChunkCache[chIdx] = ScrollChunkData(
                        key = "scroll-ch-$chIdx-${desiredKey.hashCode()}",
                        chapterIndex = chIdx,
                        chapterTitle = ch.title,
                        totalCodePoints = ch.textLength.coerceAtLeast(1),
                        fragment = frag
                    )
                }
            }

            if (closed || gen != layoutGeneration) return@launch
            // Record appliedLayoutKey ONLY AFTER layout succeeds!
            appliedLayoutKey = desiredKey
            val safePage = findPageForOffset(targetChapter, targetOffsetCp)
            updatePosition(targetChapter, safePage, isUserNavigation = userInitiated)
            publishRenderState()
        }
    }

    private fun windowChapters(center: Int): List<Int> {
        if (book.chapters.isEmpty()) return emptyList()
        val start = (center - 1).coerceAtLeast(0)
        val end = (center + 1).coerceAtMost(book.chapters.lastIndex)
        return (start..end).toList()
    }

    private fun ensureChapterPaginatedSync(chapterIdx: Int): List<PageFragmentResult> {
        val safeIdx = chapterIdx.coerceIn(0, (book.chapters.size - 1).coerceAtLeast(0))
        chapterTableCache[safeIdx]?.let { return it.pages }
        val ch = book.chapters.getOrNull(safeIdx) ?: return listOf(PageFragmentResult(emptyList(), 0, 0, 0f, null))
        val space = buildSpace(currentLayoutKey())
        val table = layoutEngine.paginateChapter(safeIdx, ch.blocks, space)
        chapterTableCache[safeIdx] = table
        return table.pages.ifEmpty { listOf(PageFragmentResult(emptyList(), 0, 0, 0f, null)) }
    }

    private fun computeProgress(chapterIdx: Int, charOffsetCp: Int): Float {
        val base = book.chapterStartOffsets.getOrElse(chapterIdx) { 0 }
        return ((base + charOffsetCp).toFloat() / book.totalChars).coerceIn(0f, 1f)
    }

    /** Extracts surrounding snippet strictly using Unicode code-point offsets. */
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

    private fun findPageForOffset(chapterIdx: Int, codePointOffset: Int): Int {
        val pages = ensureChapterPaginatedSync(chapterIdx)
        val target = codePointOffset.coerceAtLeast(0)
        for (i in pages.indices) {
            if (target < pages[i].endCharOffset || i == pages.lastIndex) return i
        }
        return 0
    }

    private fun updatePosition(
        chapterIdx: Int,
        pageIdx: Int,
        isUserNavigation: Boolean,
        overrideOffsetCp: Int? = null,
        fragment: String = ""
    ) {
        if (book.chapters.isEmpty()) return
        val safeChapter = chapterIdx.coerceIn(0, book.chapters.lastIndex)
        val pages = ensureChapterPaginatedSync(safeChapter)
        val safePage = pageIdx.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        val page = pages[safePage]
        val offsetCp = overrideOffsetCp ?: page.startCharOffset
        val (before, after) = extractBeforeAfterCp(safeChapter, offsetCp)
        val progress = computeProgress(safeChapter, offsetCp)
        val ch = book.chapters[safeChapter]

        // Match last TOC entry whose chapterIndex <= safeChapter (or exact fragment match)
        val tocTitle = book.tocEntries
            .lastOrNull { it.chapterIndex == safeChapter && (fragment.isBlank() || it.fragment == fragment) }
            ?.title
            ?: book.tocEntries.lastOrNull { it.chapterIndex <= safeChapter }?.title
            ?: ch.title

        val totalCachedPages = chapterTableCache.values.sumOf { it.pages.size }.coerceAtLeast(pages.size)

        _position.value = ReadingPosition(
            locator = Locator(
                chapterId = "chapter-$safeChapter",
                charOffset = offsetCp,
                progression = progress,
                snippet = after,
                href = ch.href,
                before = before,
                after = after,
                fragment = fragment
            ),
            progress = progress,
            chapterIndex = safeChapter,
            chapterTitle = tocTitle,
            currentPage = safePage,
            totalPages = totalCachedPages,
            isUserNavigation = isUserNavigation
        )
    }

    private fun publishRenderState() {
        val current = _position.value
        val prefs = _preferences.value
        val isDual = viewport.isDual && !prefs.isVerticalScroll
        if (prefs.isVerticalScroll) {
            val chunks = book.chapters.indices.map { idx ->
                scrollChunkCache[idx] ?: ScrollChunkData(
                    key = "scroll-ch-$idx-pending",
                    chapterIndex = idx,
                    chapterTitle = book.chapters[idx].title,
                    totalCodePoints = book.chapters[idx].textLength.coerceAtLeast(1),
                    fragment = PageFragmentResult(emptyList(), 0, 0, 0f, null)
                )
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = true,
                isDualPage = false,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = emptyList(),
                scrollChunks = chunks,
                imageFile = bookFile
            )
        } else {
            val pages = ensureChapterPaginatedSync(current.chapterIndex)
            val visible = if (isDual) {
                listOfNotNull(pages.getOrNull(current.currentPage), pages.getOrNull(current.currentPage + 1))
            } else {
                listOfNotNull(pages.getOrNull(current.currentPage))
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = false,
                isDualPage = isDual,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = visible,
                scrollChunks = emptyList(),
                imageFile = bookFile
            )
        }
    }

    override fun goTo(locator: Locator, userInitiated: Boolean) {
        ensureOpen()
        if (locator.formatVersion > Locator.CURRENT_VERSION) {
            EpubDiagnostics.record(bookFile.name, locator.chapterId, "Locator 版本过旧")
            return
        }
        val byHref = if (locator.href.isNotBlank()) {
            book.chapters.indexOfFirst { it.href.equals(locator.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            locator.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, book.chapters.lastIndex) ?: 0
        }

        // Convert code-point offset to UTF-16 ONLY for string probe matching
        var targetCp = locator.charOffset.coerceAtLeast(0)
        val ch = book.chapters[chapter]
        if (locator.fragment.isNotBlank()) {
            ch.blocks.firstOrNull { locator.fragment in it.anchorIds }?.let {
                targetCp = it.charOffset
            }
        } else if (locator.after.isNotBlank()) {
            val joined = chapterJoinedText[chapter].orEmpty()
            val probe = locator.after.take(12)
            val probeUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, targetCp)
            val atOffset = if (probeUtf16 in joined.indices) {
                joined.substring(probeUtf16, (probeUtf16 + probe.length).coerceAtMost(joined.length))
            } else ""
            if (atOffset != probe) {
                val foundUtf16 = joined.indexOf(probe)
                if (foundUtf16 >= 0) {
                    targetCp = ChineseTextLayout.utf16ToCodePointIndex(joined, foundUtf16)
                } else if (locator.progression > 0f && targetCp > ch.textLength) {
                    targetCp = (ch.textLength * locator.progression).toInt().coerceIn(0, ch.textLength)
                }
            }
        }

        updatePosition(chapter, findPageForOffset(chapter, targetCp), isUserNavigation = userInitiated, fragment = locator.fragment)
        publishRenderState()
        scheduleLayout(chapter, targetCp, userInitiated = userInitiated)
    }

    override fun goToTocItem(tocItem: TocItem) {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (book.chapters.size - 1).coerceAtLeast(0))
        val ch = book.chapters.getOrNull(chIdx) ?: return
        val anchorOffsetCp = if (tocItem.fragment.isNotBlank()) {
            ch.blocks.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = anchorOffsetCp,
                progression = computeProgress(chIdx, anchorOffsetCp),
                href = ch.href,
                fragment = tocItem.fragment
            ),
            userInitiated = true
        )
    }

    override fun nextPage() {
        ensureOpen()
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = ensureChapterPaginatedSync(current.chapterIndex)
        if (current.currentPage + step < pages.size) {
            updatePosition(current.chapterIndex, current.currentPage + step, isUserNavigation = true)
            publishRenderState()
        } else if (current.chapterIndex + 1 < book.chapters.size) {
            val nextCh = current.chapterIndex + 1
            updatePosition(nextCh, 0, isUserNavigation = true)
            publishRenderState()
            scheduleLayout(nextCh, 0, userInitiated = true)
        }
    }

    override fun previousPage() {
        ensureOpen()
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        if (current.currentPage - step >= 0) {
            updatePosition(current.chapterIndex, current.currentPage - step, isUserNavigation = true)
            publishRenderState()
        } else if (current.currentPage > 0 && step == 2) {
            updatePosition(current.chapterIndex, 0, isUserNavigation = true)
            publishRenderState()
        } else if (current.chapterIndex > 0) {
            val prevCh = current.chapterIndex - 1
            val prevPages = ensureChapterPaginatedSync(prevCh)
            val target = if (step == 2 && prevPages.size >= 2) {
                prevPages.lastIndex - (prevPages.lastIndex % 2)
            } else prevPages.lastIndex
            updatePosition(prevCh, target, isUserNavigation = true)
            publishRenderState()
            scheduleLayout(prevCh, prevPages.getOrNull(target)?.startCharOffset ?: 0, userInitiated = true)
        }
    }

    override fun apply(preferences: ReaderPreferences) {
        ensureOpen()
        if (_preferences.value == preferences) return
        _preferences.value = preferences
        shaper.setFont(preferences.fontKey, preferences.fontFilePath)
        scheduleLayout()
    }

    override fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean) {
        if (closed) return
        val newVp = ViewportState(
            widthPx = widthPx.coerceAtLeast(160f * density),
            heightPx = heightPx.coerceAtLeast(220f * density),
            density = density.coerceAtLeast(0.75f),
            isDual = isDual
        )
        if (newVp == viewport) return
        viewport = newVp
        scheduleLayout()
    }

    override fun onScrollChanged(chapterIndex: Int, scrollFraction: Float) {
        if (closed) return
        val ch = book.chapters.getOrNull(chapterIndex) ?: return
        val clamped = scrollFraction.coerceIn(0f, 1f)
        val offsetCp = (ch.textLength * clamped).toInt().coerceIn(0, ch.textLength)
        val current = _position.value
        if (current.chapterIndex == chapterIndex && current.locator.charOffset == offsetCp) return
        updatePosition(chapterIndex, 0, isUserNavigation = true, overrideOffsetCp = offsetCp)
        // Prefetch neighboring chapters lazily as the user scrolls
        scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
    }

    /**
     * Whole-paragraph cross-line sentence hit-test:
     * Maps tapX -> character inside the line -> full paragraph code-point offset ->
     * segments the ENTIRE paragraph with [ChineseTextLayout.sentenceAt].
     */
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
        val chHref = book.chapters.getOrNull(chIdx)?.href.orEmpty()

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
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref)
            )
        } else {
            val sentence = ChineseTextLayout.sentenceAt(lineText, lineUtf16Idx) ?: return
            val startCp = textItem.sourceStartOffset + sentence.startCodePoint
            val endCp = textItem.sourceStartOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref)
            )
        }
    }

    override fun clearSelection() {
        if (!closed) _selection.value = null
    }

    override fun sentences(from: Locator): Flow<Sentence> = flow {
        ensureOpen()
        val startChapter = from.chapterId.removePrefix("chapter-").toIntOrNull()
            ?.coerceIn(0, book.chapters.lastIndex) ?: 0
        for (chIdx in startChapter until book.chapters.size) {
            val chapter = book.chapters[chIdx]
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
        chapterTableCache.clear()
        scrollChunkCache.clear()
    }
}
