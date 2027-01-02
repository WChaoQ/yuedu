package com.yuedu.reader.engine

import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

/**
 * Stable identity key for a laid-out page across horizontal paging, vertical slicing,
 * and `Picture` / bitmap caches. Always includes [chapterIndex] so identically formatted
 * pages from different chapters never collide.
 */
data class PageKey(
    val chapterIndex: Int,
    val pageIndex: Int,
    val layoutRevision: Int
)

/** Explicit result returned by suspending navigation requests (replaces 500ms fallback timers). */
sealed interface NavResult {
    data class Arrived(val position: ReadingPosition) : NavResult
    data class Failed(val reason: String) : NavResult
}

/**
 * Screen- and font-size-independent reading position locator.
 *
 * [charOffset] is strictly a Unicode code-point offset within the chapter so
 * surrogate pairs (emoji, CJK Extension B) never drift across devices or font changes.
 */
data class Locator(
    val chapterId: String,
    val charOffset: Int,
    val progression: Float,
    val snippet: String = "",
    val formatVersion: Int = CURRENT_VERSION,
    val href: String = "",
    val before: String = "",
    val after: String = snippet,
    val fragment: String = ""
) {
    fun serialize(): String = JSONObject().apply {
        put("v", formatVersion)
        put("chapterId", chapterId)
        put("href", href)
        put("offset", charOffset.coerceAtLeast(0))
        put("before", before.take(32))
        put("after", (after.ifEmpty { snippet }).take(32))
        put("progress", progression.coerceIn(0f, 1f).toDouble())
        if (fragment.isNotBlank()) put("fragment", fragment)
    }.toString()

    companion object {
        const val CURRENT_VERSION = 1

        fun deserialize(raw: String?): Locator? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                return runCatching {
                    val obj = JSONObject(trimmed)
                    val version = obj.optInt("v", 1)
                    val href = obj.optString("href")
                    val chapterId = obj.optString("chapterId").ifBlank { href.ifBlank { "chapter-0" } }
                    val offset = obj.optInt("offset", 0).coerceAtLeast(0)
                    val before = obj.optString("before")
                    val after = obj.optString("after")
                    val progress = obj.optDouble("progress", 0.0).toFloat().coerceIn(0f, 1f)
                    val fragment = obj.optString("fragment")
                    Locator(
                        chapterId = chapterId,
                        charOffset = offset,
                        progression = progress,
                        snippet = after.ifEmpty { before },
                        formatVersion = version,
                        href = href,
                        before = before,
                        after = after,
                        fragment = fragment
                    )
                }.getOrNull()
            }
            val parts = raw.split('\t')
            if (parts.size < 4) return null
            val version = parts[0].toIntOrNull() ?: return null
            val chapterId = parts[1].ifBlank { return null }
            val offset = parts[2].toIntOrNull() ?: 0
            val progression = parts[3].toFloatOrNull() ?: 0f
            val snippet = parts.getOrNull(4).orEmpty()
            return Locator(
                chapterId = chapterId,
                charOffset = offset.coerceAtLeast(0),
                progression = progression.coerceIn(0f, 1f),
                snippet = snippet,
                formatVersion = version,
                after = snippet
            )
        }
    }
}

data class ReadingPosition(
    val locator: Locator,
    val progress: Float,
    val chapterIndex: Int,
    val chapterTitle: String,
    val currentPage: Int,
    val totalPages: Int,
    val isUserNavigation: Boolean = false
)

/**
 * Pure reader preferences passed to layout & rendering.
 * Note: theme/colors are intentionally kept out of [LayoutKey] so switching themes
 * only repaints display lists without clearing pagination caches.
 */
data class ReaderPreferences(
    val fontSizeSp: Float = DEFAULT_FONT_SIZE_SP.toFloat(),
    val lineHeightMultiplier: Float = DEFAULT_LINE_HEIGHT_RATIO,
    val horizontalMarginDp: Float = 28f,
    val verticalMarginDp: Float = 32f,
    val topMarginDp: Float = 28f,
    val bottomMarginDp: Float = 24f,
    val isVerticalScroll: Boolean = true,
    val isDualPage: Boolean = false,
    val longPressSelect: Boolean = true,
    val fontKey: String = FONT_SYSTEM,
    val fontFilePath: String? = null,
    val themeIndex: Int = 0
) {
    companion object {
        const val DEFAULT_FONT_SIZE_SP = 18
        const val DEFAULT_LINE_HEIGHT_RATIO = 1.9f
        const val FONT_SYSTEM = "system"
        const val FONT_SOURCE_HAN_SERIF = "source-han-serif"
    }
}

data class TextSelection(
    val text: String,
    val start: Locator,
    val end: Locator,
    val chapterIndex: Int = start.chapterId.removePrefix("chapter-").toIntOrNull() ?: 0,
    val startOffsetCp: Int = start.charOffset,
    val endOffsetCp: Int = end.charOffset
)

data class Sentence(
    val text: String,
    val locator: Locator
)

data class TocItem(
    val id: String,
    val title: String,
    val index: Int,
    val fragment: String = "",
    val level: Int = 0,
    val charOffset: Int = 0
)

/** One-shot scroll command emitted by the engine for vertical scroll mode. */
data class ScrollCommand(
    val seq: Long,
    val chapterIndex: Int,
    val targetCharOffsetCp: Int = 0,
    val targetSliceIndex: Int = 0
)

/** Explicit lifecycle state of the reader engine for loading/progress feedback. */
sealed interface EngineState {
    data class Opening(val stage: String) : EngineState
    data object Ready : EngineState
    data object Paginating : EngineState
    data class Failed(val reason: String) : EngineState
}

/** A single page entry inside the horizontal pager window. */
data class PagerPageItem(
    val key: PageKey,
    val fragment: PageFragmentResult
)

/** Immutable viewport layout output consumed by the UI renderer (no Composable in engine). */
data class ReaderRenderState(
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val chapterIndex: Int = 0,
    val currentPage: Int = 0,
    val visiblePages: List<PageFragmentResult> = emptyList(),
    val prevPages: List<PageFragmentResult> = emptyList(),
    val nextPages: List<PageFragmentResult> = emptyList(),
    val prevChapterIndex: Int = chapterIndex,
    val prevPageIndex: Int = 0,
    val nextChapterIndex: Int = chapterIndex,
    val nextPageIndex: Int = 0,
    val scrollChunks: List<ScrollChunkData> = emptyList(),
    val scrollCommand: ScrollCommand? = null,
    val layoutRevision: Int = 0,
    val isPaginating: Boolean = false,
    val imageFile: File? = null
)

data class ScrollChunkData(
    val key: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val totalCodePoints: Int,
    val fragment: PageFragmentResult,
    val sliceIndex: Int = 0,
    val pageKey: PageKey = PageKey(chapterIndex, sliceIndex, 0)
)

interface ReaderEngine {
    suspend fun open(
        bookFile: File,
        canonicalBookId: String? = null,
        onStage: ((String) -> Unit)? = null
    ): OpenResult
}

sealed interface OpenResult {
    data class Success(
        val session: BookSession,
        val metadata: BookMetadata? = null
    ) : OpenResult
    data class Corrupt(val reason: String) : OpenResult
    data class DrmProtected(val reason: String) : OpenResult
}

/**
 * Pure session interface: emits immutable [ReaderRenderState] display lists
 * without embedding any `@Composable` UI inside the engine contract.
 */
interface BookSession : AutoCloseable {
    val bookId: String
    val toc: List<TocItem>
    val tocState: StateFlow<List<TocItem>>
        get() = kotlinx.coroutines.flow.MutableStateFlow(toc)
    val position: StateFlow<ReadingPosition>
    val selection: StateFlow<TextSelection?>
    val renderState: StateFlow<ReaderRenderState>
    val preferences: StateFlow<ReaderPreferences>
    val engineState: StateFlow<EngineState>
        get() = _defaultReadyState

    /**
     * Suspends until the target page/slice is laid out and ready to render.
     * A newer call cancels any in-flight previous navigation request.
     */
    suspend fun goTo(target: Locator): NavResult =
        runCatching {
            goTo(target, userInitiated = true)
            NavResult.Arrived(position.value)
        }.getOrElse { NavResult.Failed(it.message ?: "Navigation failed") }

    suspend fun goToTocItemSuspending(tocItem: TocItem): NavResult =
        runCatching {
            goToTocItem(tocItem)
            NavResult.Arrived(position.value)
        }.getOrElse { NavResult.Failed(it.message ?: "TOC navigation failed") }

    fun goTo(locator: Locator, userInitiated: Boolean = true)
    fun openLink(href: String, chapterIndex: Int) {}
    fun goToTocItem(tocItem: TocItem)
    fun nextPage()
    fun previousPage()
    fun apply(preferences: ReaderPreferences)
    fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean)
    fun onScrollChanged(chapterIndex: Int, scrollFraction: Float)
    fun onScrollOffsetChanged(chapterIndex: Int, scrollOffsetPx: Int) {
        onScrollChanged(chapterIndex, 0f)
    }
    fun onVisibleSlice(chapterIndex: Int, sliceIndex: Int, offsetPx: Int) {
        onScrollOffsetChanged(chapterIndex, offsetPx)
    }
    fun consumeScrollCommand(seq: Long) {}
    fun readImageBytes(entryPath: String): ByteArray? = null
    fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float)
    fun updateSelection(chapterIndex: Int, startOffsetCp: Int, endOffsetCp: Int) {}
    fun clearSelection()
    fun sentences(from: Locator): Flow<Sentence>
    suspend fun resolveFootnote(href: String, currentChapterIndex: Int): List<EpubBlock>? = null
}

fun interface BookSessionFactory {
    fun create(bookId: String): BookSession
}

private val _defaultReadyState: StateFlow<EngineState> = kotlinx.coroutines.flow.MutableStateFlow(EngineState.Ready)
