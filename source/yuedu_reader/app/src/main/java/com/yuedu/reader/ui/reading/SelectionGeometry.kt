package com.yuedu.reader.ui.reading

import androidx.compose.ui.geometry.Offset
import com.yuedu.reader.engine.ChineseTextLayout
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.FloatRect
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.TextSelection
import kotlin.math.abs

/**
 * Screen-relative bounding box of the currently selected text range,
 * used to anchor the floating selection action bar right above/below the selection.
 */
data class SelectionAnchor(
    val leftPx: Float,
    val topPx: Float,
    val rightPx: Float,
    val bottomPx: Float,
    val containerWidthPx: Float,
    val containerHeightPx: Float
)

internal enum class DraggingHandle { NONE, START, END }

internal data class PageSelectionGeometry(
    val rects: List<FloatRect>,
    val startHandle: Offset?,
    val endHandle: Offset?
)

internal fun computePageSelectionGeometry(
    fragment: PageFragmentResult,
    selection: TextSelection?
): PageSelectionGeometry {
    if (selection == null) return PageSelectionGeometry(emptyList(), null, null)
    val selStart = minOf(selection.startOffsetCp, selection.endOffsetCp)
    val selEnd = maxOf(selection.startOffsetCp, selection.endOffsetCp)
    if (selEnd <= selStart) return PageSelectionGeometry(emptyList(), null, null)

    val rects = mutableListOf<FloatRect>()
    var startHandle: Offset? = null
    var endHandle: Offset? = null

    for (item in fragment.items) {
        if (item !is DrawItem.TextItem) continue
        if (item.chapterIndex != selection.chapterIndex) continue
        val text = item.text
        if (text.isEmpty()) continue
        val itemLenCp = text.codePointCount(0, text.length)
        val itemStartCp = item.sourceStartOffset
        val itemEndCp = itemStartCp + itemLenCp
        val ovStart = maxOf(selStart, itemStartCp)
        val ovEnd = minOf(selEnd, itemEndCp)
        if (ovEnd <= ovStart) continue

        val startUtf16 = ChineseTextLayout.codePointToUtf16Index(text, ovStart - itemStartCp)
        val endUtf16 = ChineseTextLayout.codePointToUtf16Index(text, ovEnd - itemStartCp)
        val positions = item.charPositions
        val left = if (startUtf16 in positions.indices) positions[startUtf16] else item.x
        val right = when {
            endUtf16 in positions.indices -> positions[endUtf16]
            positions.isNotEmpty() -> item.rect.right
            else -> item.rect.right
        }.coerceIn(left + 2f, item.rect.right.coerceAtLeast(left + 2f))

        val rect = FloatRect(left, item.rect.top, right, item.rect.bottom)
        rects += rect
        if (ovStart == selStart && startHandle == null) {
            startHandle = Offset(left, item.rect.bottom)
        }
        if (ovEnd == selEnd) {
            endHandle = Offset(right, item.rect.bottom)
        }
    }

    if (startHandle == null && rects.isNotEmpty()) {
        val first = rects.first()
        startHandle = Offset(first.left, first.bottom)
    }
    if (endHandle == null && rects.isNotEmpty()) {
        val last = rects.last()
        endHandle = Offset(last.right, last.bottom)
    }
    return PageSelectionGeometry(rects, startHandle, endHandle)
}

internal fun hitTestCodePoint(
    fragment: PageFragmentResult,
    x: Float,
    y: Float
): Pair<Int, Int>? {
    val textItems = fragment.items.filterIsInstance<DrawItem.TextItem>()
    if (textItems.isEmpty()) return null
    val item = textItems.firstOrNull { y >= it.rect.top && y <= it.rect.bottom }
        ?: textItems.minByOrNull { line ->
            val cy = (line.rect.top + line.rect.bottom) / 2f
            abs(y - cy)
        } ?: return null

    val text = item.text
    if (text.isEmpty()) return item.chapterIndex to item.sourceStartOffset
    val positions = item.charPositions
    var bestUtf16 = 0
    if (positions.size >= text.length) {
        var bestDist = Float.MAX_VALUE
        for (i in 0..text.length) {
            val px = positions.getOrElse(i) { positions.last() }
            val d = abs(x - px)
            if (d < bestDist) {
                bestDist = d
                bestUtf16 = i
            }
        }
    }
    val cpInLine = ChineseTextLayout.utf16ToCodePointIndex(text, bestUtf16.coerceIn(0, text.length))
    return item.chapterIndex to (item.sourceStartOffset + cpInLine)
}
