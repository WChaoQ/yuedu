package com.yuedu.reader.engine

import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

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
 * [fontKey] identifies the active typeface (e.g. "serif", "sans", or imported file path)
 * and is included in layout cache keys so font switches trigger re-measurement immediately.
 */
data class ReaderPreferences(
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.8f,
    val horizontalMarginDp: Float = 28f,
    val verticalMarginDp: Float = 32f,
    val topMarginDp: Float = 40f,
    val bottomMarginDp: Float = 24f,
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val longPressSelect: Boolean = true,
    val fontKey: String = FONT_SERIF,
    val fontFilePath: String? = null,
    val themeIndex: Int = 0
) {
    companion object {
        const val FONT_SERIF = "serif"
        const val FONT_SANS = "sans"
    }
}

data class TextSelection(
    val text: String,
    val start: Locator,
    val end: Locator
)

data class Sentence(
    val text: String,
    val locator: Locator
)

data class TocItem(
    val id: String,
    val title: String,
    val index: Int,
    val fragment: String = ""
)

/** Immutable viewport layout output consumed by the UI renderer (no Composable in engine). */
data class ReaderRenderState(
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val chapterIndex: Int = 0,
    val currentPage: Int = 0,
    val visiblePages: List<PageFragmentResult> = emptyList(),
    val scrollChunks: List<ScrollChunkData> = emptyList(),
    val imageFile: File? = null
)

data class ScrollChunkData(
    val key: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val totalCodePoints: Int,
    val fragment: PageFragmentResult
)

interface ReaderEngine {
    suspend fun open(bookFile: File, canonicalBookId: String? = null): OpenResult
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
    val position: StateFlow<ReadingPosition>
    val selection: StateFlow<TextSelection?>
    val renderState: StateFlow<ReaderRenderState>
    val preferences: StateFlow<ReaderPreferences>

    fun goTo(locator: Locator, userInitiated: Boolean = true)
    fun goToTocItem(tocItem: TocItem)
    fun nextPage()
    fun previousPage()
    fun apply(preferences: ReaderPreferences)
    fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean)
    fun onScrollChanged(chapterIndex: Int, scrollFraction: Float)
    fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float)
    fun clearSelection()
    fun sentences(from: Locator): Flow<Sentence>
}

fun interface BookSessionFactory {
    fun create(bookId: String): BookSession
}
