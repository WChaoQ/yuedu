package com.yuedu.reader.engine

import java.text.BreakIterator
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Pure-Kotlin native CSS-subset box layout & BreakToken pagination engine.
 *
 * Zero WebView, zero StaticLayout, zero Android View dependencies — runs directly on JVM
 * for deterministic layout unit tests and browser-reference regression checks.
 *
 * Architecture inspired by native box-layout & fragmentation engines (crengine / CLREQ):
 * - Single layout path serves both horizontal paging (`heightPx = viewportHeight`)
 *   and vertical continuous scrolling (`heightPx = Float.POSITIVE_INFINITY`).
 * - Emits immutable [DrawItem] display lists so drawing never touches DOM/CSS.
 */
data class FloatRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    fun contains(x: Float, y: Float): Boolean = x in left..right && y in top..bottom
}

data class FontMetricsPx(
    val ascent: Float,   // negative distance above baseline
    val descent: Float   // positive distance below baseline
) {
    val lineHeight: Float get() = (descent - ascent).coerceAtLeast(1f)
}

/**
 * Text measurement contract separating pure layout from platform shaping.
 * On Android, implemented via `Paint.measureText` / `Paint.getTextWidths`;
 * on JVM tests, implemented with deterministic metrics.
 */
interface TextShaper {
    fun setFont(fontKey: String, fontFilePath: String?) = Unit
    fun measureText(text: String, fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean, letterSpacingPx: Float): Float
    fun measureCharWidths(text: String, fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean, letterSpacingPx: Float): FloatArray
    fun fontMetrics(fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean): FontMetricsPx
}

/** Deterministic JVM shaper for pure unit testing without Android framework dependencies. */
class JvmFallbackTextShaper : TextShaper {
    override fun measureText(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): Float {
        if (text.isEmpty()) return 0f
        val widths = measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        var sum = 0f
        for (w in widths) sum += w
        return sum
    }

    override fun measureCharWidths(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        val out = FloatArray(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val count = Character.charCount(cp)
            val em = if (monospace) {
                0.6f
            } else {
                when {
                    cp in 0x2E80..0x9FFF || cp in 0xAC00..0xD7AF ||
                        cp in 0xF900..0xFAFF || cp in 0xFF00..0xFFEF ||
                        cp in 0x3000..0x303F || cp in 0x20000..0x2FFFF -> 1.0f
                    cp in 0x1F300..0x1FAFF -> 1.1f
                    cp == ' '.code -> 0.30f
                    cp in 'A'.code..'Z'.code -> 0.65f
                    cp in '0'.code..'9'.code -> 0.55f
                    else -> 0.50f
                }
            }
            val w = fontSizePx * em + letterSpacingPx
            out[i] = w
            if (count == 2 && i + 1 < text.length) out[i + 1] = 0f
            i += count
        }
        return out
    }

    override fun fontMetrics(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean
    ): FontMetricsPx = FontMetricsPx(ascent = -fontSizePx * 0.85f, descent = fontSizePx * 0.2f)
}

/** Layout viewport space. Use `heightPx = Float.POSITIVE_INFINITY` for vertical scroll. */
data class ConstraintSpace(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val fontSizePx: Float,
    val lineHeightMultiplier: Float,
    val themeFgArgb: Long = 0xFF1F1F1FL,
    val themeBgArgb: Long = 0xFFFFFFFFL,
    val orphans: Int = 2,
    val widows: Int = 2,
    val ignoreBreaksAndOrphans: Boolean = false,
    val bookContext: BookContext = BookContext()
) {
    val isInfiniteHeight: Boolean get() = heightPx.isInfinite()
}

/** Immutable continuation marker pointing to the exact next block + UTF-16 char index. */
data class BreakToken(
    val blockIndex: Int,
    val charIndex: Int,
    val childToken: BreakToken? = null
)

/** Immutable display-list item produced by [EpubLayoutEngine]. */
sealed interface DrawItem {
    val rect: FloatRect

    data class Background(
        override val rect: FloatRect,
        val colorArgb: Long,
        val cornerRadiusPx: Float = 0f,
        val ink: InkColor = InkColor.Book(colorArgb)
    ) : DrawItem

    data class Border(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float,
        val borderStyle: BorderStyle = BorderStyle.SOLID,
        val cornerRadiusPx: Float = 0f,
        val ink: InkColor = InkColor.Role(ColorRole.RULE)
    ) : DrawItem

    data class TextItem(
        override val rect: FloatRect,
        val text: String,
        val x: Float,
        val baseline: Float,
        val fontSizePx: Float,
        val colorArgb: Long,
        val bold: Boolean,
        val italic: Boolean,
        val monospace: Boolean,
        val letterSpacingPx: Float,
        val chapterIndex: Int,
        val blockId: String,
        val sourceStartOffset: Int,
        val charPositions: FloatArray,
        val underline: Boolean = false,
        val strikethrough: Boolean = false,
        val spans: List<InlineSpan> = emptyList(),
        val isCompressedEndPunct: Boolean = false,
        val isJustified: Boolean = false,
        val smallCaps: Boolean = false,
        val textTransform: String? = null,
        val ink: InkColor = InkColor.Role(ColorRole.TEXT),
        val alpha: Float = 1f
    ) : DrawItem {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is TextItem) return false
            return rect == other.rect && text == other.text && x == other.x &&
                baseline == other.baseline && fontSizePx == other.fontSizePx &&
                colorArgb == other.colorArgb && bold == other.bold && italic == other.italic &&
                monospace == other.monospace && chapterIndex == other.chapterIndex &&
                blockId == other.blockId && sourceStartOffset == other.sourceStartOffset
        }

        override fun hashCode(): Int {
            var r = rect.hashCode()
            r = 31 * r + text.hashCode()
            r = 31 * r + sourceStartOffset
            return r
        }
    }

    data class ImageItem(
        override val rect: FloatRect,
        val entryPath: String,
        val alt: String
    ) : DrawItem

    data class ScrollTable(
        override val rect: FloatRect,
        val contentWidth: Float,
        val items: List<DrawItem>,
        val tableBlockId: String,
        val startRow: Int
    ) : DrawItem

    data class Decoration(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float,
        val ink: InkColor = InkColor.Role(ColorRole.RULE)
    ) : DrawItem
}

data class PageFragmentResult(
    val items: List<DrawItem>,
    val startCharOffset: Int,
    val endCharOffset: Int,
    val usedHeightPx: Float,
    val nextBreakToken: BreakToken?
) {
    /** Finds the code-point offset of the first visible item at or below [scrollOffsetPx]. */
    fun findCharOffsetAtY(scrollOffsetPx: Float): Int {
        if (items.isEmpty()) return startCharOffset
        val y = scrollOffsetPx.coerceAtLeast(0f)
        for (item in items) {
            if (item is DrawItem.TextItem && item.rect.bottom > y) {
                return item.sourceStartOffset
            }
        }
        val lastText = items.lastOrNull { it is DrawItem.TextItem } as? DrawItem.TextItem
        return lastText?.sourceStartOffset ?: startCharOffset
    }

    /** Finds the top Y pixel offset matching [targetCharOffsetCp] for scrollToItem restoration. */
    fun findYForCharOffset(targetCharOffsetCp: Int): Int {
        if (items.isEmpty() || targetCharOffsetCp <= 0) return 0
        for (item in items) {
            if (item is DrawItem.TextItem) {
                val endCp = item.sourceStartOffset + item.text.codePointCount(0, item.text.length)
                if (targetCharOffsetCp < endCp) {
                    return item.rect.top.toInt().coerceAtLeast(0)
                }
            }
        }
        return 0
    }
}

data class ChapterLayoutTable(
    val chapterIndex: Int,
    val pages: List<PageFragmentResult>,
    val tokens: List<BreakToken>
)

private data class MeasuredLine(
    val text: String,
    val startChar: Int,
    val endChar: Int,
    val widthPx: Float,
    val isLastLineOfParagraph: Boolean,
    val endsWithCompressedPunct: Boolean
)

/**
 * Pure-Kotlin CLREQ-aware layout & pagination engine.
 */
class EpubLayoutEngine(
    private val shaper: TextShaper,
    private val imageSizeProvider: ((String) -> Pair<Int, Int>?)? = null
) {

    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     */
    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     * When [lineCache] is provided, each block is line-broken only once across all pages.
     */
    fun layout(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken? = null,
        shouldCancel: () -> Boolean = { false }
    ): PageFragmentResult = layoutInternal(chapterIndex, blocks, space, resume, lineCache = null, startLineIdx = 0, shouldCancel = shouldCancel)

    private fun layoutInternal(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken?,
        lineCache: HashMap<Int, List<MeasuredLine>>?,
        startLineIdx: Int,
        shouldCancel: () -> Boolean = { false }
    ): PageFragmentResult {
        if (blocks.isEmpty()) {
            return PageFragmentResult(emptyList(), 0, 0, 0f, null)
        }
        val items = mutableListOf<DrawItem>()
        var y = 0f
        var prevMarginBottom = 0f
        var firstOffset = -1
        var lastOffset = 0
        val startBlock = (resume?.blockIndex ?: 0).coerceIn(0, blocks.lastIndex)
        var startChar = (resume?.charIndex ?: 0).coerceAtLeast(0)
        var nextToken: BreakToken? = null

        val isDarkBg = isDarkColor(space.themeBgArgb)

        for (bIdx in startBlock until blocks.size) {
            if (shouldCancel()) break
            val block = blocks[bIdx]
            val style = StylePolicy.apply(block.style, block, space.bookContext)
            val isResumedBlock = (bIdx == startBlock && startChar > 0)

            // 1. Forced page break before block (ignored in vertical slice mode)
            if (!space.ignoreBreaksAndOrphans && !isResumedBlock && style.pageBreakBefore && items.isNotEmpty() && !space.isInfiniteHeight) {
                nextToken = BreakToken(bIdx, 0)
                break
            }

            val fontPx = (space.fontSizePx * style.fontSizeScale).coerceIn(10f * space.density, 44f * space.density)
            val lineHeightRatio = when (block) {
                is EpubBlock.Heading -> max(1.2f, space.lineHeightMultiplier * 0.75f)
                is EpubBlock.Preformatted -> StylePolicy.PRE_LINE_HEIGHT
                else -> space.lineHeightMultiplier // Body text & tables ALWAYS follow reader's setting
            }
            val lineHeightPx = fontPx * lineHeightRatio
            val rawMarginTop = if (isResumedBlock) 0f else StylePolicy.clampVerticalMargin(style.marginTopEm * fontPx, fontPx, space.heightPx)
            // Discard top margin at start of page unless forced break
            val collapsedTop = if (items.isEmpty() && !style.pageBreakBefore) 0f
            else max(rawMarginTop, prevMarginBottom)
            val marginBottom = StylePolicy.clampVerticalMargin(style.marginBottomEm * fontPx, fontPx, space.heightPx)
            val (leftMargin, rightMargin) = StylePolicy.clampHorizontalMargins(
                style.marginLeftEm * fontPx,
                style.marginRightEm * fontPx,
                space.widthPx
            )

            // Blank spacer paragraphs (1em tall, discarded at top of page — Section 3.7)
            if (block is EpubBlock.Paragraph && block.isBlankSpacer) {
                if (items.isNotEmpty() || space.isInfiniteHeight) {
                    val spacerH = space.fontSizePx
                    if (space.isInfiniteHeight || y + spacerH <= space.heightPx) {
                        y += spacerH
                    }
                }
                prevMarginBottom = 0f
                continue
            }

            when (block) {
                is EpubBlock.MediaPlaceholder -> {
                    val h = fontPx * 2.4f
                    val totalH = collapsedTop + h
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val boxTop = y + collapsedTop
                    val boxRect = FloatRect(leftMargin, boxTop, space.widthPx - rightMargin, boxTop + h)
                    items += DrawItem.Background(
                        rect = boxRect,
                        colorArgb = applyAlpha(space.themeFgArgb, 0.06f),
                        cornerRadiusPx = 6f * space.density,
                        ink = InkColor.Role(ColorRole.CODE_BACKGROUND)
                    )
                    items += DrawItem.Border(
                        rect = boxRect,
                        colorArgb = applyAlpha(space.themeFgArgb, 0.2f),
                        strokeWidthPx = max(1f, 0.8f * space.density),
                        cornerRadiusPx = 6f * space.density,
                        ink = InkColor.Role(ColorRole.RULE)
                    )
                    val labelW = shaper.measureText(block.label, fontPx * 0.88f, false, false, false, 0f)
                    val lx = leftMargin + ((space.widthPx - leftMargin - rightMargin) - labelW).coerceAtLeast(0f) / 2f
                    val metrics = shaper.fontMetrics(fontPx * 0.88f, false, false, false)
                    val base = boxTop + (h - metrics.lineHeight) / 2f - metrics.ascent
                    items += DrawItem.TextItem(
                        rect = boxRect,
                        text = block.label,
                        x = lx,
                        baseline = base,
                        fontSizePx = fontPx * 0.88f,
                        colorArgb = space.themeFgArgb,
                        bold = false,
                        italic = false,
                        monospace = false,
                        letterSpacingPx = 0f,
                        chapterIndex = chapterIndex,
                        blockId = block.id,
                        sourceStartOffset = block.charOffset,
                        charPositions = computeNaturalPositions(block.label, lx, fontPx * 0.88f, false, false, false, 0f),
                        ink = InkColor.Role(ColorRole.TEXT_SECONDARY)
                    )
                    y = boxTop + h
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ContainerBox -> {
                    val childResume = if (bIdx == startBlock) resume?.childToken else null
                    val padL = style.paddingLeftEm * fontPx
                    val padR = style.paddingRightEm * fontPx
                    val padT = if (childResume != null) 0f else style.paddingTopEm * fontPx
                    val padB = style.paddingBottomEm * fontPx
                    val innerW = (space.widthPx - leftMargin - rightMargin - padL - padR).coerceAtLeast(fontPx * 4f)
                    val boxStartY = y + collapsedTop
                    val availH = if (space.isInfiniteHeight) Float.POSITIVE_INFINITY
                    else (space.heightPx - boxStartY - padT - padB).coerceAtLeast(fontPx * 2f)
                    val subSpace = space.copy(
                        widthPx = innerW,
                        heightPx = availH,
                        ignoreBreaksAndOrphans = space.ignoreBreaksAndOrphans
                    )
                    val subFrag = layoutInternal(chapterIndex, block.children, subSpace, childResume, null, 0, shouldCancel)
                    val boxH = padT + subFrag.usedHeightPx + if (subFrag.nextBreakToken == null) padB else 0f
                    if (!space.isInfiniteHeight && items.isNotEmpty() && boxStartY + boxH > space.heightPx && subFrag.items.isEmpty()) {
                        nextToken = BreakToken(bIdx, 0, childToken = childResume)
                        break
                    }
                    val boxRect = FloatRect(leftMargin, boxStartY, space.widthPx - rightMargin, boxStartY + boxH)
                    val radiusPx = style.borderRadiusEm * fontPx
                    val rawBg = style.backgroundColorArgb
                    if (rawBg != null && ((rawBg ushr 24) and 0xFFL) >= 0x10L) {
                        items += DrawItem.Background(
                            rect = boxRect,
                            colorArgb = rawBg,
                            cornerRadiusPx = radiusPx,
                            ink = InkColor.Book(rawBg)
                        )
                    }
                    if (style.borderStyle != BorderStyle.NONE) {
                        val bw = max(style.borderWidthEm, maxOf(style.borderTopWidthEm, style.borderRightWidthEm, style.borderBottomWidthEm, style.borderLeftWidthEm)) * fontPx
                        val effectiveBw = if (bw > 0f) bw.coerceAtLeast(1f) else 0f
                        if (effectiveBw > 0f) {
                            val bColor = style.borderColorArgb ?: applyAlpha(space.themeFgArgb, 0.25f)
                            val bInk = if (style.borderColorArgb != null) InkColor.Book(style.borderColorArgb) else InkColor.Role(ColorRole.RULE)
                            items += DrawItem.Border(
                                rect = boxRect,
                                colorArgb = bColor,
                                strokeWidthPx = effectiveBw,
                                borderStyle = style.borderStyle,
                                cornerRadiusPx = radiusPx,
                                ink = bInk
                            )
                        }
                    }
                    val dx = leftMargin + padL
                    val dy = boxStartY + padT
                    for (subItem in subFrag.items) {
                        val sr = subItem.rect
                        val shifted = FloatRect(sr.left + dx, sr.top + dy, sr.right + dx, sr.bottom + dy)
                        items += when (subItem) {
                            is DrawItem.Background -> subItem.copy(rect = shifted)
                            is DrawItem.Border -> subItem.copy(rect = shifted)
                            is DrawItem.Decoration -> subItem.copy(rect = shifted)
                            is DrawItem.ImageItem -> subItem.copy(rect = shifted)
                            is DrawItem.ScrollTable -> subItem.copy(rect = shifted)
                            is DrawItem.TextItem -> subItem.copy(
                                rect = shifted,
                                x = subItem.x + dx,
                                baseline = subItem.baseline + dy,
                                charPositions = FloatArray(subItem.charPositions.size) { k -> subItem.charPositions[k] + dx }
                            )
                        }
                    }
                    if (firstOffset < 0 && subFrag.items.isNotEmpty()) firstOffset = subFrag.startCharOffset
                    if (subFrag.items.isNotEmpty()) lastOffset = max(lastOffset, subFrag.endCharOffset)
                    y = boxStartY + boxH
                    prevMarginBottom = if (subFrag.nextBreakToken == null) marginBottom else 0f
                    if (subFrag.nextBreakToken != null) {
                        nextToken = BreakToken(bIdx, 0, childToken = subFrag.nextBreakToken)
                        break
                    }
                }

                is EpubBlock.HorizontalRule -> {
                    val ruleH = max(1f * space.density, 1f)
                    val totalH = collapsedTop + ruleH + 8f * space.density
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val ruleY = y + collapsedTop + 4f * space.density
                    items += DrawItem.Decoration(
                        rect = FloatRect(leftMargin, ruleY, space.widthPx - rightMargin, ruleY + ruleH),
                        colorArgb = applyAlpha(space.themeFgArgb, 0.22f),
                        strokeWidthPx = ruleH,
                        ink = InkColor.Role(ColorRole.RULE)
                    )
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ImageBlock -> {
                    val availW = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(1f)
                    val intrinsic = imageSizeProvider?.invoke(block.entryPath)
                    val aspect = when {
                        intrinsic != null && intrinsic.first > 0 && intrinsic.second > 0 ->
                            intrinsic.first.toFloat() / intrinsic.second.toFloat()
                        block.aspectHint != null && block.aspectHint > 0f -> block.aspectHint
                        else -> null
                    }
                    // No artificial 48dp/64dp minimum floor: preserve small ornaments/icons, scale down only to fit viewport.
                    val effectiveWidthRatio = block.widthRatio ?: style.maxWidthRatio
                    var targetW = if (effectiveWidthRatio != null) {
                        (availW * effectiveWidthRatio).coerceIn(1f, availW)
                    } else if (intrinsic != null && intrinsic.first > 0) {
                        (intrinsic.first * space.density).coerceIn(1f, availW)
                    } else {
                        availW
                    }
                    val maxImgH = (space.heightPx.takeIf { it.isFinite() } ?: (480f * space.density)) * 0.85f
                    val imgH = if (aspect != null) {
                        val naturalH = targetW / aspect
                        if (naturalH > maxImgH && maxImgH > 0f) {
                            targetW = (maxImgH * aspect).coerceIn(1f, availW)
                            maxImgH
                        } else {
                            naturalH.coerceAtLeast(1f)
                        }
                    } else {
                        (space.heightPx.takeIf { it.isFinite() } ?: (360f * space.density))
                            .let { (it * 0.45f).coerceIn(1f, 360f * space.density) }
                    }
                    val totalH = collapsedTop + imgH
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val imgLeft = when {
                        style.marginLeftAuto && style.marginRightAuto && targetW < space.widthPx ->
                            ((space.widthPx - targetW) / 2f).coerceAtLeast(0f)
                        style.marginLeftAuto && targetW < space.widthPx ->
                            (space.widthPx - targetW - rightMargin).coerceAtLeast(0f)
                        style.textAlign == TextAlignMode.CENTER -> leftMargin + (availW - targetW) / 2f
                        style.textAlign == TextAlignMode.END -> space.widthPx - rightMargin - targetW
                        else -> leftMargin
                    }
                    val imgRight = (imgLeft + targetW).coerceAtLeast(imgLeft + 1f)
                    items += DrawItem.ImageItem(
                        rect = FloatRect(imgLeft, y + collapsedTop, imgRight, y + totalH),
                        entryPath = block.entryPath,
                        alt = block.alt
                    )
                    if (firstOffset < 0) firstOffset = block.charOffset
                    lastOffset = max(lastOffset, block.charOffset)
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.Table -> {
                    val rows = block.rows
                    if (rows.isEmpty()) {
                        startChar = 0
                        continue
                    }
                    val rowStartChars = IntArray(rows.size)
                    var accChars = 0
                    for (rIdx in rows.indices) {
                        rowStartChars[rIdx] = accChars
                        val rowTextLen = rows[rIdx].cells.joinToString("\t") { it.text }.length
                        accChars += rowTextLen + if (rIdx < rows.lastIndex) 1 else 0
                    }
                    val startRow = if (isResumedBlock) {
                        val idx = rowStartChars.indexOfFirst { it >= startChar }
                        if (idx >= 0) idx else rows.size
                    } else 0
                    if (startRow >= rows.size) {
                        startChar = 0
                        continue
                    }

                    val tableWidth = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(fontPx * 6f)
                    // Build grid placement honoring both colspan and rowspan
                    data class PlacedCell(
                        val cell: EpubTableCell,
                        val rowIdx: Int,
                        val col: Int,
                        val colspan: Int,
                        val rowspan: Int,
                        val cIdx: Int
                    )
                    val occupiedGrid = HashSet<Pair<Int, Int>>()
                    val placedByRow = Array(rows.size) { mutableListOf<PlacedCell>() }
                    var maxColCount = 1
                    for (rIdx in rows.indices) {
                        var col = 0
                        rows[rIdx].cells.forEachIndexed { cIdx, cell ->
                            while ((rIdx to col) in occupiedGrid) col++
                            val cSpan = cell.colspan.coerceAtLeast(1)
                            val rSpan = cell.rowspan.coerceAtLeast(1).coerceAtMost(rows.size - rIdx)
                            for (dr in 0 until rSpan) {
                                for (dc in 0 until cSpan) {
                                    occupiedGrid += (rIdx + dr) to (col + dc)
                                }
                            }
                            placedByRow[rIdx] += PlacedCell(cell, rIdx, col, cSpan, rSpan, cIdx)
                            if (col + cSpan > maxColCount) maxColCount = col + cSpan
                            col += cSpan
                        }
                    }
                    val colCount = maxColCount.coerceAtLeast(1)
                    val maxContentW = FloatArray(colCount) { fontPx * 2.5f }
                    for (rIdx in rows.indices) {
                        for (pc in placedByRow[rIdx]) {
                            val cell = pc.cell
                            val w = shaper.measureText(cell.text, fontPx * 0.92f, cell.isHeader || cell.style.bold, cell.style.italic, false, 0f)
                            val perCol = ((w + fontPx * 1.1f) / pc.colspan).coerceAtLeast(fontPx * 2.5f)
                            for (k in pc.col until (pc.col + pc.colspan).coerceAtMost(colCount)) {
                                if (perCol > maxContentW[k]) maxContentW[k] = perCol
                            }
                        }
                    }
                    // Section 3.1: minReadableW = min(maxContentW, 6em); cap single col at 16em when scrolling
                    val minReadableW = FloatArray(colCount) { i -> min(maxContentW[i], fontPx * 6f) }
                    val sumMax = maxContentW.sum()
                    val sumMin = minReadableW.sum()
                    val needsScroll = sumMin > tableWidth
                    val colWidths = when {
                        sumMax <= tableWidth && sumMax > 0f -> {
                            val scale = tableWidth / sumMax
                            FloatArray(colCount) { i -> maxContentW[i] * scale }
                        }
                        !needsScroll && sumMin > 0f -> {
                            val extra = (tableWidth - sumMin).coerceAtLeast(0f)
                            val diffs = FloatArray(colCount) { i -> (maxContentW[i] - minReadableW[i]).coerceAtLeast(0f) }
                            val diffSum = diffs.sum().coerceAtLeast(1f)
                            FloatArray(colCount) { i -> minReadableW[i] + extra * (diffs[i] / diffSum) }
                        }
                        else -> {
                            FloatArray(colCount) { i -> maxContentW[i].coerceIn(fontPx * 3f, fontPx * 16f) }
                        }
                    }
                    val renderedTableW = if (needsScroll) colWidths.sum() else tableWidth
                    val tableItems = if (needsScroll) mutableListOf<DrawItem>() else items
                    val tableOriginX = if (needsScroll) 0f else leftMargin

                    val cellFontPx = (fontPx * 0.92f).coerceAtLeast(10f * space.density)
                    val cellLineH = cellFontPx * space.lineHeightMultiplier
                    val cellPadH = cellFontPx * 0.45f
                    val cellPadV = cellFontPx * 0.35f
                    val borderColor = applyAlpha(space.themeFgArgb, 0.24f)
                    val headerBg = applyAlpha(space.themeFgArgb, 0.07f)
                    val stripeBg = applyAlpha(space.themeFgArgb, 0.03f)
                    val borderW = max(1f * space.density * 0.7f, 1f)
                    val metrics = shaper.fontMetrics(cellFontPx, false, false, false)
                    val baselineOffset = (cellLineH - metrics.lineHeight) / 2f - metrics.ascent

                    var curY = y + collapsedTop
                    val tableStartY = curY
                    var emittedAnyRow = false

                    // Optional caption before first row
                    if (!isResumedBlock && !block.caption.isNullOrBlank()) {
                        val capLines = breakLinesCLREQ(
                            text = block.caption,
                            maxLineWidthPx = tableWidth,
                            firstLineIndentPx = 0f,
                            fontSizePx = cellFontPx,
                            bold = true,
                            italic = false,
                            monospace = false,
                            letterSpacingPx = 0f
                        )
                        val capH = capLines.size * cellLineH + cellPadV
                        if (!space.isInfiniteHeight && items.isNotEmpty() && curY + capH > space.heightPx) {
                            nextToken = BreakToken(bIdx, 0)
                            break
                        }
                        for (cl in capLines) {
                            val cp = computeNaturalPositions(cl.text, leftMargin, cellFontPx, true, false, false, 0f)
                            items += DrawItem.TextItem(
                                rect = FloatRect(leftMargin, curY, leftMargin + tableWidth, curY + cellLineH),
                                text = cl.text,
                                x = leftMargin,
                                baseline = curY + baselineOffset,
                                fontSizePx = cellFontPx,
                                colorArgb = space.themeFgArgb,
                                bold = true,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f,
                                chapterIndex = chapterIndex,
                                blockId = block.id,
                                sourceStartOffset = block.charOffset,
                                charPositions = cp,
                                ink = InkColor.Role(ColorRole.TEXT)
                            )
                            curY += cellLineH
                        }
                        curY += cellPadV
                    }

                    var pausedAtRow = -1
                    for (rIdx in startRow until rows.size) {
                        val row = rows[rIdx]
                        val placedCells = placedByRow[rIdx]
                        val cellLinesList = ArrayList<List<MeasuredLine>>(placedCells.size)
                        val cellSubFragments = ArrayList<PageFragmentResult?>(placedCells.size)
                        val cellXList = FloatArray(placedCells.size)
                        val cellWList = FloatArray(placedCells.size)
                        var maxRowH = cellLineH + cellPadV * 2f

                        placedCells.forEachIndexed { listIdx, pc ->
                            val cell = pc.cell
                            var cellX = tableOriginX
                            for (k in 0 until pc.col.coerceAtMost(colCount)) cellX += colWidths[k]
                            var cellW = 0f
                            for (k in pc.col until (pc.col + pc.colspan).coerceAtMost(colCount)) cellW += colWidths[k]
                            cellW = cellW.coerceAtLeast(cellFontPx * 2f)
                            cellXList[listIdx] = cellX
                            cellWList[listIdx] = cellW
                            val innerW = (cellW - cellPadH * 2f).coerceAtLeast(cellFontPx)

                            if (cell.blocks.isNotEmpty() && cell.blocks.any { it !is EpubBlock.Paragraph }) {
                                // Recursive layout for cells containing images, nested tables, lists, headings
                                val subSpace = space.copy(
                                    widthPx = innerW,
                                    heightPx = Float.POSITIVE_INFINITY,
                                    fontSizePx = cellFontPx,
                                    lineHeightMultiplier = space.lineHeightMultiplier
                                )
                                val subFrag = layoutInternal(chapterIndex, cell.blocks, subSpace, null, null, 0, shouldCancel)
                                cellSubFragments += subFrag
                                cellLinesList.add(emptyList())
                                val subH = (subFrag.usedHeightPx + cellPadV * 2f).coerceAtLeast(cellLineH + cellPadV * 2f)
                                if (pc.rowspan == 1 && subH > maxRowH) maxRowH = subH
                            } else {
                                cellSubFragments += null
                                val cBold = cell.isHeader || cell.style.bold
                                val cLines = if (cell.text.isNotEmpty()) {
                                    breakLinesCLREQ(
                                        text = cell.text,
                                        maxLineWidthPx = innerW,
                                        firstLineIndentPx = 0f,
                                        fontSizePx = cellFontPx,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        spans = cell.spans,
                                        baseStyle = cell.style.copy(bold = cBold)
                                    )
                                } else emptyList()
                                cellLinesList.add(cLines)
                                val textH = cLines.size.coerceAtLeast(1) * cellLineH + cellPadV * 2f
                                if (pc.rowspan == 1 && textH > maxRowH) maxRowH = textH
                            }
                        }

                        val rowH = maxRowH
                        // Fix Bug #6: ensure forward progress even if caption + first row exceeds page height.
                        if (!space.isInfiniteHeight && emittedAnyRow && curY + rowH > space.heightPx) {
                            pausedAtRow = rIdx
                            break
                        } else if (!space.isInfiniteHeight && !emittedAnyRow && items.isNotEmpty() && curY + rowH > space.heightPx) {
                            if (startRow > 0 || (block.caption.isNullOrBlank())) {
                                pausedAtRow = rIdx
                                break
                            }
                            // Force at least the first row on this page when caption + first row > page height
                        }

                        // Row background (header or subtle zebra stripe)
                        val bg = when {
                            row.isHeader || row.cells.all { it.isHeader } -> headerBg
                            rIdx % 2 == 1 -> stripeBg
                            else -> null
                        }
                        if (bg != null) {
                            tableItems += DrawItem.Background(
                                rect = FloatRect(tableOriginX, curY, tableOriginX + renderedTableW, curY + rowH),
                                colorArgb = bg,
                                ink = InkColor.Role(ColorRole.TABLE_HEADER)
                            )
                        }

                        // Cell content & vertical borders
                        var cellTextOffset = rowStartChars[rIdx]
                        placedCells.forEachIndexed { listIdx, pc ->
                            val cell = pc.cell
                            val cx = cellXList[listIdx]
                            val cw = cellWList[listIdx]
                            val subFrag = cellSubFragments[listIdx]
                            if (subFrag != null) {
                                val dx = cx + cellPadH
                                val dy = curY + cellPadV
                                for (subItem in subFrag.items) {
                                    val sr = subItem.rect
                                    val shiftedRect = FloatRect(sr.left + dx, sr.top + dy, sr.right + dx, sr.bottom + dy)
                                    tableItems += when (subItem) {
                                        is DrawItem.Background -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.Border -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.Decoration -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.ImageItem -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.ScrollTable -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.TextItem -> subItem.copy(
                                            rect = shiftedRect,
                                            x = subItem.x + dx,
                                            baseline = subItem.baseline + dy,
                                            charPositions = FloatArray(subItem.charPositions.size) { k -> subItem.charPositions[k] + dx }
                                        )
                                    }
                                }
                            } else {
                                val cLines = cellLinesList[listIdx]
                                val cBold = cell.isHeader || cell.style.bold
                                val cColor = CssStylesheet.adaptColorForTheme(cell.style.colorArgb, space.themeFgArgb, space.themeBgArgb) ?: space.themeFgArgb
                                var ly = curY + cellPadV
                                for (line in cLines) {
                                    val lSpans = sliceSpans(cell.spans, line.startChar, line.endChar, space.themeFgArgb, space.themeBgArgb)
                                    val lx = when (cell.style.textAlign) {
                                        TextAlignMode.CENTER -> cx + cellPadH + ((cw - cellPadH * 2f) - line.widthPx).coerceAtLeast(0f) / 2f
                                        TextAlignMode.END -> cx + cw - cellPadH - line.widthPx
                                        else -> cx + cellPadH
                                    }
                                    val cp = computeNaturalPositions(
                                        text = line.text,
                                        startX = lx,
                                        fontSizePx = cellFontPx,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        compressLastPunct = line.endsWithCompressedPunct,
                                        spans = lSpans,
                                        baseStyle = cell.style.copy(bold = cBold)
                                    )
                                    val cInk: InkColor = cell.style.colorArgb?.let {
                                        if (StylePolicy.isNearBlack(it)) InkColor.Role(ColorRole.TEXT)
                                        else InkColor.Book(it, cell.style.backgroundColorArgb)
                                    } ?: InkColor.Role(ColorRole.TEXT)
                                    tableItems += DrawItem.TextItem(
                                        rect = FloatRect(cx, ly, cx + cw, ly + cellLineH),
                                        text = line.text,
                                        x = lx,
                                        baseline = ly + baselineOffset,
                                        fontSizePx = cellFontPx,
                                        colorArgb = cColor,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        chapterIndex = chapterIndex,
                                        blockId = block.id,
                                        sourceStartOffset = block.charOffset + cellTextOffset + line.startChar,
                                        charPositions = cp,
                                        spans = lSpans,
                                        ink = cInk
                                    )
                                    ly += cellLineH
                                }
                            }
                            if (pc.col > 0) {
                                tableItems += DrawItem.Border(
                                    rect = FloatRect(cx, curY, cx + borderW, curY + rowH),
                                    colorArgb = borderColor,
                                    strokeWidthPx = borderW,
                                    ink = InkColor.Role(ColorRole.RULE)
                                )
                            }
                            cellTextOffset += cell.text.length + 1
                        }

                        // Horizontal row bottom border
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, curY + rowH - borderW, tableOriginX + renderedTableW, curY + rowH),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        if (firstOffset < 0) firstOffset = block.charOffset + rowStartChars[rIdx]
                        lastOffset = max(lastOffset, block.charOffset + rowStartChars[rIdx])
                        curY += rowH
                        emittedAnyRow = true
                    }

                    // Outer table border (top/left/right)
                    if (emittedAnyRow) {
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, tableStartY, tableOriginX + renderedTableW, tableStartY + borderW),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, tableStartY, tableOriginX + borderW, curY),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX + renderedTableW - borderW, tableStartY, tableOriginX + renderedTableW, curY),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        if (needsScroll) {
                            val localItems = tableItems.map { ti ->
                                val r = ti.rect
                                val lr = FloatRect(r.left, r.top - tableStartY, r.right, r.bottom - tableStartY)
                                when (ti) {
                                    is DrawItem.Background -> ti.copy(rect = lr)
                                    is DrawItem.Border -> ti.copy(rect = lr)
                                    is DrawItem.Decoration -> ti.copy(rect = lr)
                                    is DrawItem.ImageItem -> ti.copy(rect = lr)
                                    is DrawItem.ScrollTable -> ti.copy(rect = lr)
                                    is DrawItem.TextItem -> ti.copy(
                                        rect = lr,
                                        baseline = ti.baseline - tableStartY
                                    )
                                }
                            }
                            items += DrawItem.ScrollTable(
                                rect = FloatRect(leftMargin, tableStartY, leftMargin + tableWidth, curY),
                                contentWidth = renderedTableW,
                                items = localItems,
                                tableBlockId = block.id,
                                startRow = startRow
                            )
                        }
                    }

                    y = curY
                    prevMarginBottom = marginBottom
                    if (pausedAtRow >= 0) {
                        nextToken = BreakToken(bIdx, rowStartChars[pausedAtRow])
                        break
                    }
                }

                else -> {
                    val fullText = block.plainText
                    if (fullText.isEmpty()) {
                        startChar = 0
                        continue
                    }
                    if (startChar >= fullText.length) {
                        startChar = 0
                        continue
                    }

                    val rawBoxAvailW = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(fontPx * 4f)
                    val boxWidth = style.maxWidthRatio?.let { (space.widthPx * it).coerceIn(fontPx * 4f, rawBoxAvailW) } ?: rawBoxAvailW
                    val boxLeft = when {
                        style.marginLeftAuto && style.marginRightAuto && boxWidth < space.widthPx ->
                            ((space.widthPx - boxWidth) / 2f).coerceAtLeast(0f)
                        style.marginLeftAuto && boxWidth < space.widthPx ->
                            (space.widthPx - boxWidth - rightMargin).coerceAtLeast(0f)
                        else -> leftMargin
                    }
                    val boxRight = (boxLeft + boxWidth).coerceAtMost(space.widthPx)

                    val quoteBarPad = if (block is EpubBlock.BlockQuote) 12f * space.density else 0f
                    val padLeft = if (style.paddingLeftEm > 0f) style.paddingLeftEm * fontPx
                        else if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val padRight = if (style.paddingRightEm > 0f) style.paddingRightEm * fontPx
                        else if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val padTop = if (style.paddingTopEm > 0f) style.paddingTopEm * fontPx
                        else if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val padBottom = if (style.paddingBottomEm > 0f) style.paddingBottomEm * fontPx
                        else if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val prePadV = padTop
                    val markerReserve = if (block is EpubBlock.ListItem && block.marker.isNotEmpty()) fontPx * 1.45f else 0f
                    val isHangingIndent = style.textIndentEm < 0f && block !is EpubBlock.ListItem
                    val hangingIndentPx = if (isHangingIndent) (-style.textIndentEm).coerceAtMost(4f) * fontPx else 0f
                    val contentLeft = boxLeft + quoteBarPad + padLeft + markerReserve
                    val contentWidth = (boxRight - contentLeft - padRight)
                        .coerceAtLeast(fontPx * 4f)
                    val firstIndentPx = if (!isResumedBlock && style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val letterSpacingPx = style.letterSpacingEm * fontPx
                    val isMono = style.monospace || block is EpubBlock.Preformatted
                    val metrics = shaper.fontMetrics(fontPx, style.bold, style.italic, isMono)

                    val fullFirstIndentPx = if (style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val allBlockSpans = blockSpans(block)
                    val allBlockLines = if (lineCache != null) {
                        lineCache.getOrPut(bIdx) {
                            breakLinesCLREQ(
                                text = fullText,
                                maxLineWidthPx = contentWidth,
                                firstLineIndentPx = fullFirstIndentPx,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                spans = allBlockSpans,
                                baseStyle = style
                            )
                        }
                    } else null
                    val cachedSliceStart = if (allBlockLines != null && bIdx == startBlock) {
                        if (startLineIdx > 0) startLineIdx
                        else allBlockLines.indexOfFirst { it.endChar > startChar }.let { if (it < 0) allBlockLines.size else it }
                    } else 0
                    val lines = if (allBlockLines != null) {
                        if (cachedSliceStart >= allBlockLines.size) emptyList()
                        else allBlockLines.subList(cachedSliceStart, allBlockLines.size)
                    } else {
                        val subSpans = sliceSpans(allBlockSpans, startChar, fullText.length, space.themeFgArgb, space.themeBgArgb)
                        breakLinesCLREQ(
                            text = fullText.substring(startChar),
                            maxLineWidthPx = contentWidth,
                            firstLineIndentPx = firstIndentPx,
                            fontSizePx = fontPx,
                            bold = style.bold,
                            italic = style.italic,
                            monospace = isMono,
                            letterSpacingPx = letterSpacingPx,
                            spans = subSpans,
                            baseStyle = style
                        )
                    }
                    val lineOffsetBase = if (allBlockLines != null) 0 else startChar
                    if (lines.isEmpty()) {
                        startChar = 0
                        continue
                    }

                    val availableH = space.heightPx - y - collapsedTop - padTop - padBottom
                    val maxLinesFit = if (space.isInfiniteHeight) {
                        lines.size
                    } else {
                        (availableH / lineHeightPx).toInt()
                    }

                    // Heading keep-with-next: avoid stranding heading at bottom of page without body lines
                    if (!space.ignoreBreaksAndOrphans && !space.isInfiniteHeight && block is EpubBlock.Heading && items.isNotEmpty() && lines.size <= 3) {
                        val neededForHeadingAnd2Lines = lines.size * lineHeightPx + space.fontSizePx * space.lineHeightMultiplier * 2f
                        if (neededForHeadingAnd2Lines > availableH) {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                    }

                    val linesToPlace: Int
                    if (space.isInfiniteHeight || maxLinesFit >= lines.size) {
                        linesToPlace = lines.size
                    } else if (maxLinesFit <= 0) {
                        if (items.isEmpty()) {
                            // Rule 7 relaxation: guarantee at least 1 line per page
                            linesToPlace = 1
                        } else {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                    } else if (space.ignoreBreaksAndOrphans) {
                        linesToPlace = maxLinesFit.coerceAtLeast(1)
                    } else {
                        // Orphan/widow control (default 2)
                        var candidate = maxLinesFit
                        val remainingAfter = lines.size - candidate
                        if (candidate < space.orphans && items.isNotEmpty()) {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                        if (remainingAfter < space.widows && candidate - 1 >= space.orphans) {
                            candidate -= (space.widows - remainingAfter)
                        }
                        linesToPlace = candidate.coerceAtLeast(1)
                    }

                    val blockTop = y + collapsedTop
                    val blockTextHeight = linesToPlace * lineHeightPx
                    val blockBottom = blockTop + blockTextHeight + padTop + padBottom
                    val radiusPx = if (style.borderRadiusEm > 0f) {
                        (style.borderRadiusEm * fontPx).coerceIn(0f, 16f * space.density)
                    } else if (block is EpubBlock.Preformatted) {
                        6f * space.density
                    } else 0f

                    // Optional block background (preformatted or CSS background; transparentize light bg in dark theme)
                    val rawBg = style.backgroundColorArgb
                    val resolvedBg = when {
                        block is EpubBlock.Preformatted -> applyAlpha(space.themeFgArgb, 0.06f)
                        rawBg != null && isDarkBg && isLightColor(rawBg) -> null
                        else -> rawBg
                    }
                    if (resolvedBg != null) {
                        val bgInk = if (block is EpubBlock.Preformatted) {
                            InkColor.Role(ColorRole.CODE_BACKGROUND)
                        } else {
                            InkColor.Book(resolvedBg)
                        }
                        items += DrawItem.Background(
                            rect = FloatRect(boxLeft, blockTop, boxRight, blockBottom),
                            colorArgb = resolvedBg,
                            cornerRadiusPx = radiusPx,
                            ink = bgInk
                        )
                    }

                    // Blockquote left bar(s), supporting nested quote depth
                    if (block is EpubBlock.BlockQuote) {
                        val depth = style.quoteDepth.coerceIn(1, 4)
                        val barW = 3f * space.density
                        val barStep = 7f * space.density
                        for (d in 0 until depth) {
                            val bx = (boxLeft - d * barStep).coerceAtLeast(0f)
                            items += DrawItem.Border(
                                rect = FloatRect(bx, blockTop + 2f * space.density, bx + barW, blockBottom - 2f * space.density),
                                colorArgb = applyAlpha(space.themeFgArgb, 0.25f),
                                strokeWidthPx = barW
                            )
                        }
                    }

                    // Optional CSS block border (per-side widths, colors, style, and corner radius)
                    if (style.borderStyle != BorderStyle.NONE && block !is EpubBlock.BlockQuote) {
                        val fallbackColor = CssStylesheet.adaptColorForTheme(style.borderColorArgb, space.themeFgArgb, space.themeBgArgb)
                            ?: applyAlpha(space.themeFgArgb, 0.25f)
                        val topW = if (style.borderTopWidthEm > 0f) style.borderTopWidthEm else style.borderWidthEm
                        val rightW = if (style.borderRightWidthEm > 0f) style.borderRightWidthEm else style.borderWidthEm
                        val bottomW = if (style.borderBottomWidthEm > 0f) style.borderBottomWidthEm else style.borderWidthEm
                        val leftW = if (style.borderLeftWidthEm > 0f) style.borderLeftWidthEm else style.borderWidthEm
                        val topC = CssStylesheet.adaptColorForTheme(style.borderTopColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val rightC = CssStylesheet.adaptColorForTheme(style.borderRightColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val bottomC = CssStylesheet.adaptColorForTheme(style.borderBottomColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val leftC = CssStylesheet.adaptColorForTheme(style.borderLeftColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor

                        val allSidesSame = topW > 0f && topW == rightW && topW == bottomW && topW == leftW &&
                            topC == rightC && topC == bottomC && topC == leftC && radiusPx > 0f
                        if (allSidesSame) {
                            val bw = (topW * fontPx).coerceIn(1f, 6f * space.density)
                            items += DrawItem.Border(
                                rect = FloatRect(boxLeft, blockTop, boxRight, blockBottom),
                                colorArgb = topC,
                                strokeWidthPx = bw,
                                borderStyle = style.borderStyle,
                                cornerRadiusPx = radiusPx
                            )
                        } else {
                            if (topW > 0f) {
                                val bw = (topW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockTop, boxRight, blockTop + bw), topC, bw, style.borderStyle)
                            }
                            if (bottomW > 0f) {
                                val bw = (bottomW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockBottom - bw, boxRight, blockBottom), bottomC, bw, style.borderStyle)
                            }
                            if (leftW > 0f) {
                                val bw = (leftW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockTop, boxLeft + bw, blockBottom), leftC, bw, style.borderStyle)
                            }
                            if (rightW > 0f) {
                                val bw = (rightW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxRight - bw, blockTop, boxRight, blockBottom), rightC, bw, style.borderStyle)
                            }
                        }
                    }

                    val blockInk: InkColor = when {
                        style.colorArgb != null -> InkColor.Book(style.colorArgb, on = style.backgroundColorArgb)
                        block is EpubBlock.BlockQuote -> InkColor.Role(ColorRole.TEXT_SECONDARY)
                        else -> InkColor.Role(ColorRole.TEXT)
                    }
                    val blockAlpha = (if (block is EpubBlock.BlockQuote) 0.88f else 1f) * style.opacity.coerceIn(0.05f, 1f)
                    val adaptedFg = CssStylesheet.adaptColorForTheme(
                        style.colorArgb,
                        space.themeFgArgb,
                        space.themeBgArgb
                    ) ?: space.themeFgArgb
                    val baseTextColor = if (block is EpubBlock.BlockQuote) applyAlpha(adaptedFg, 0.85f) else adaptedFg
                    val textColor = if (style.opacity < 0.999f) applyAlpha(baseTextColor, style.opacity) else baseTextColor

                    var curY = blockTop + prePadV
                    val baselineOffset = (lineHeightPx - metrics.lineHeight) / 2f - metrics.ascent
                    var cpCursorUtf16 = 0
                    var cpCursorOffset = 0

                    for (lIdx in 0 until linesToPlace) {
                        val line = lines[lIdx]
                        val isFirstLine = (lIdx == 0 && !isResumedBlock)
                        val lineIndent = when {
                            isHangingIndent -> if (isFirstLine) 0f else hangingIndentPx
                            isFirstLine -> firstIndentPx
                            else -> 0f
                        }
                        val availableLineW = (contentWidth - lineIndent).coerceAtLeast(fontPx * 2f)
                        val startX: Float
                        val charPositions: FloatArray

                        val absLineStartForPos = lineOffsetBase + line.startChar
                        val absLineEndForPos = lineOffsetBase + line.endChar
                        val posSpans = sliceSpans(allBlockSpans, absLineStartForPos, absLineEndForPos, space.themeFgArgb, space.themeBgArgb)
                        val shouldJustify = style.textAlign == TextAlignMode.JUSTIFY &&
                            !line.isLastLineOfParagraph &&
                            line.text.length > 1

                        if (shouldJustify) {
                            startX = contentLeft + lineIndent
                            charPositions = computeJustifiedPositions(
                                text = line.text,
                                startX = startX,
                                targetWidth = availableLineW,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                compressLastPunct = line.endsWithCompressedPunct,
                                spans = posSpans,
                                baseStyle = style
                            )
                        } else {
                            startX = when (style.textAlign) {
                                TextAlignMode.CENTER -> contentLeft + lineIndent + (availableLineW - line.widthPx).coerceAtLeast(0f) / 2f
                                TextAlignMode.END -> contentLeft + lineIndent + (availableLineW - line.widthPx).coerceAtLeast(0f)
                                else -> contentLeft + lineIndent
                            }
                            charPositions = computeNaturalPositions(
                                text = line.text,
                                startX = startX,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                compressLastPunct = line.endsWithCompressedPunct,
                                spans = posSpans,
                                baseStyle = style
                            )
                        }

                        // List item marker drawn before first line
                        if (block is EpubBlock.ListItem && isFirstLine && block.marker.isNotEmpty()) {
                            val markerX = boxLeft + quoteBarPad + padLeft
                            val markerPositions = computeNaturalPositions(
                                text = block.marker,
                                startX = markerX,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f
                            )
                            items += DrawItem.TextItem(
                                rect = FloatRect(markerX, curY, markerX + markerReserve, curY + lineHeightPx),
                                text = block.marker,
                                x = markerX,
                                baseline = curY + baselineOffset,
                                fontSizePx = fontPx,
                                colorArgb = textColor,
                                bold = style.bold,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f,
                                chapterIndex = chapterIndex,
                                blockId = block.id,
                                sourceStartOffset = block.charOffset,
                                charPositions = markerPositions,
                                ink = blockInk
                            )
                        }

                        val absLineStart = lineOffsetBase + line.startChar
                        val absLineEnd = lineOffsetBase + line.endChar
                        val clampedLineStart = absLineStart.coerceIn(0, fullText.length)
                        if (clampedLineStart > cpCursorUtf16) {
                            cpCursorOffset += fullText.codePointCount(cpCursorUtf16, clampedLineStart)
                            cpCursorUtf16 = clampedLineStart
                        } else if (clampedLineStart < cpCursorUtf16) {
                            cpCursorOffset = fullText.codePointCount(0, clampedLineStart)
                            cpCursorUtf16 = clampedLineStart
                        }
                        val sourceOffset = block.charOffset + cpCursorOffset
                        if (firstOffset < 0) firstOffset = sourceOffset
                        lastOffset = sourceOffset + line.text.codePointCount(0, line.text.length)
                        val lineSpans = sliceSpans(blockSpans(block), absLineStart, absLineEnd, space.themeFgArgb, space.themeBgArgb)

                        items += DrawItem.TextItem(
                            rect = FloatRect(contentLeft, curY, contentLeft + contentWidth, curY + lineHeightPx),
                            text = line.text,
                            x = startX,
                            baseline = curY + baselineOffset,
                            fontSizePx = fontPx,
                            colorArgb = textColor,
                            bold = style.bold,
                            italic = style.italic,
                            monospace = isMono,
                            letterSpacingPx = letterSpacingPx,
                            chapterIndex = chapterIndex,
                            blockId = block.id,
                            sourceStartOffset = sourceOffset,
                            charPositions = charPositions,
                            underline = style.underline,
                            strikethrough = style.strikethrough,
                            spans = lineSpans,
                            isCompressedEndPunct = line.endsWithCompressedPunct,
                            isJustified = shouldJustify,
                            smallCaps = style.smallCaps,
                            textTransform = style.textTransform,
                            ink = blockInk,
                            alpha = blockAlpha
                        )
                        curY += lineHeightPx
                    }

                    y = blockBottom
                    prevMarginBottom = marginBottom

                    if (linesToPlace < lines.size) {
                        val resumeChar = lineOffsetBase + lines[linesToPlace].startChar
                        nextToken = BreakToken(bIdx, resumeChar)
                        break
                    }

                    if (!space.ignoreBreaksAndOrphans && !space.isInfiniteHeight && style.pageBreakAfter && bIdx + 1 < blocks.size) {
                        nextToken = BreakToken(bIdx + 1, 0)
                        break
                    }
                }
            }
            startChar = 0
        }

        val safeFirst = if (firstOffset < 0) 0 else firstOffset
        return PageFragmentResult(
            items = items,
            startCharOffset = safeFirst,
            endCharOffset = max(safeFirst, lastOffset),
            usedHeightPx = y,
            nextBreakToken = nextToken
        )
    }

    /**
     * Paginates an entire chapter into a deterministic page table.
     * - No hard 2000-page cap (only cycle / non-progress protection).
     * - Breaks each paragraph into lines once via [lineCache] (O(n) instead of O(n²)).
     * - Checks [shouldCancel] on every page boundary so stale jobs stop immediately.
     */
    /** Returns true iff break token [n] is strictly after [o], recursing into [BreakToken.childToken]. */
    private fun isAfter(n: BreakToken, o: BreakToken): Boolean {
        if (n.blockIndex != o.blockIndex) return n.blockIndex > o.blockIndex
        if (n.charIndex != o.charIndex) return n.charIndex > o.charIndex
        val nc = n.childToken ?: return false
        val oc = o.childToken ?: return true
        return isAfter(nc, oc)
    }

    fun paginateChapter(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        shouldCancel: () -> Boolean = { false }
    ): ChapterLayoutTable {
        val pages = mutableListOf<PageFragmentResult>()
        val tokens = mutableListOf<BreakToken>()
        val lineCache = HashMap<Int, List<MeasuredLine>>(blocks.size)
        var token: BreakToken? = BreakToken(0, 0)
        while (token != null && !shouldCancel()) {
            tokens += token
            val startLine = if (lineCache.containsKey(token.blockIndex)) {
                val cached = lineCache[token.blockIndex].orEmpty()
                val idx = cached.indexOfFirst { it.startChar >= token.charIndex }
                if (idx >= 0) idx else cached.size
            } else 0
            val page = layoutInternal(chapterIndex, blocks, space, token, lineCache, startLine, shouldCancel)
            pages += page
            val next = page.nextBreakToken
            if (next == null || next == token) break
            // Strict recursive forward-progress guard (handles ContainerBox childToken)
            if (!isAfter(next, token)) break
            token = next
        }
        return ChapterLayoutTable(chapterIndex, pages, tokens)
    }

    /**
     * CLREQ-compliant greedy line breaker with:
     * - No line-start forbidden punctuation (避头点)
     * - No line-end forbidden punctuation (避尾点)
     * - Trailing punctuation compression up to 0.5em
     * - Surrogate-pair safety
     */
    private data class RunStyle(
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val fontScale: Float
    )

    private fun runStyleAt(spans: List<InlineSpan>, index: Int, bold: Boolean, italic: Boolean, mono: Boolean): RunStyle {
        var b = bold
        var it = italic
        var m = mono
        var scale = 1f
        for (s in spans) {
            if (index in s.start until s.end) {
                if (s.bold) b = true
                if (s.italic) it = true
                if (s.monospace) m = true
                if (s.superscript || s.subscript) scale = minOf(scale, 0.72f)
                else if (s.fontScale != 1f) scale = s.fontScale
            }
        }
        return RunStyle(b, it, m, scale)
    }

    private fun measureCharWidthsWithSpans(
        text: String,
        spans: List<InlineSpan>,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        if (spans.isEmpty() || text.isEmpty()) {
            return shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        }
        val out = FloatArray(text.length)
        var i = 0
        while (i < text.length) {
            val st = runStyleAt(spans, i, bold, italic, monospace)
            var j = i + Character.charCount(text.codePointAt(i))
            while (j < text.length && runStyleAt(spans, j, bold, italic, monospace) == st) {
                j += Character.charCount(text.codePointAt(j))
            }
            val w = shaper.measureCharWidths(
                text.substring(i, j),
                fontSizePx * st.fontScale,
                st.bold,
                st.italic,
                st.mono,
                letterSpacingPx
            )
            // Fix Bug #2: replace U+FFFC glyph width with actual inline image width
            for (k in 0 until w.size) {
                val absIdx = i + k
                if (text[absIdx] == '\uFFFC') {
                    val imgSpan = spans.firstOrNull { absIdx in it.start until it.end && it.inlineImagePath != null }
                    if (imgSpan != null) {
                        val imgH = (imgSpan.imageHeightEm ?: 1f) * fontSizePx
                        val intrinsic = imgSpan.inlineImagePath?.let { path -> imageSizeProvider?.invoke(path) }
                        val intrinsicAspect = intrinsic?.takeIf { it.first > 0 && it.second > 0 }
                            ?.let { (it.first.toFloat() / it.second.toFloat()).coerceIn(0.25f, 4f) }
                        val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f }
                            ?: intrinsicAspect ?: 1f
                        val imgW = imgSpan.imageWidthEm?.let { it * fontSizePx } ?: (imgH * aspect)
                        w[k] = imgW.coerceAtLeast(fontSizePx * 0.5f)
                    }
                }
            }
            System.arraycopy(w, 0, out, i, w.size)
            i = j
        }
        return out
    }

    private fun breakLinesCLREQ(
        text: String,
        maxLineWidthPx: Float,
        firstLineIndentPx: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): List<MeasuredLine> {
        val lines = mutableListOf<MeasuredLine>()
        // Character boundaries protect grapheme clusters; Latin word boundaries are selected
        // explicitly below so a locale iterator cannot pull a whole word back unnecessarily.
        val charBreakIterator = BreakIterator.getCharacterInstance(Locale.ROOT).apply { setText(text) }
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
        val len = text.length
        var start = 0
        var isFirst = true

        while (start < len) {
            val lineMax = (maxLineWidthPx - if (isFirst) firstLineIndentPx else 0f).coerceAtLeast(fontSizePx * 2f)
            var width = 0f
            var i = start
            var hitNewline = false

            while (i < len) {
                val ch = text[i]
                if (ch == '\n') {
                    hitNewline = true
                    break
                }
                val cw = widths[i]
                if (width + cw > lineMax && i > start) {
                    // Try trailing punctuation compression up to 0.5em before breaking
                    val compressible = ch in COMPRESSIBLE_END_PUNCT
                    if (compressible && width + cw - fontSizePx * 0.5f <= lineMax) {
                        width += cw - fontSizePx * 0.5f
                        i += if (Character.isHighSurrogate(ch) && i + 1 < len) 2 else 1
                        lines += MeasuredLine(
                            text = text.substring(start, i),
                            startChar = start,
                            endChar = i,
                            widthPx = width,
                            isLastLineOfParagraph = (i >= len),
                            endsWithCompressedPunct = true
                        )
                        start = i
                        isFirst = false
                        width = -1f
                        break
                    }
                    break
                }
                width += cw
                i++
            }

            if (width < 0f) continue // already emitted compressed line

            if (hitNewline) {
                lines += MeasuredLine(
                    text = text.substring(start, i),
                    startChar = start,
                    endChar = i,
                    widthPx = width,
                    isLastLineOfParagraph = true,
                    endsWithCompressedPunct = false
                )
                start = i + 1
                isFirst = true
                continue
            }

            var end = i
            if (end < len) {
                // Avoid splitting surrogate pairs or grapheme clusters (combining marks / emoji ZWJ sequences)
                if (Character.isLowSurrogate(text[end])) end--
                if (!charBreakIterator.isBoundary(end)) {
                    val prevGrapheme = charBreakIterator.preceding(end)
                    if (prevGrapheme > start) end = prevGrapheme
                }
                // Prefer the last actual word boundary on this line. If the first word itself
                // is wider than the viewport, fall back to a grapheme boundary rather than
                // producing an empty line or looping forever.
                if (end < len && end > start &&
                    isAsciiWordChar(text[end - 1]) && isAsciiWordChar(text[end])
                ) {
                    var lastWordBoundary = -1
                    var scan = start
                    while (scan < end) {
                        val cp = text.codePointAt(scan)
                        val next = scan + Character.charCount(cp)
                        if (Character.isWhitespace(cp) || cp == '-'.code || cp == '/'.code ||
                            cp == 0x2010 || cp == 0x2013 || cp == 0x00AD
                        ) {
                            lastWordBoundary = next
                        }
                        scan = next
                    }
                    if (lastWordBoundary > start) end = lastWordBoundary
                }
                // Do not carry a wrapped line's trailing spaces to the next line as leading
                // indentation; keep their source offsets attached to the preceding line.
                while (end < len) {
                    val cp = text.codePointAt(end)
                    if (!Character.isWhitespace(cp) || cp == '\\n'.code || cp == '\\r'.code) break
                    end += Character.charCount(cp)
                }
                // Apply CLREQ kinsoku rules: pull back if next char is forbidden at line start
                // or previous char is forbidden at line end
                var pullbacks = 0
                while (end > start + 1 && pullbacks < 4) {
                    val prev = text[end - 1]
                    val next = text[end]
                    if (next in ChineseTextLayout.NO_LINE_START || prev in ChineseTextLayout.NO_LINE_END) {
                        end--
                        if (end > start && Character.isLowSurrogate(text[end])) end--
                        pullbacks++
                    } else {
                        break
                    }
                }
                // Recompute width of adjusted slice
                var adjW = 0f
                for (k in start until end) adjW += widths[k]
                width = adjW
            }

            if (end <= start) end = (start + 1).coerceAtMost(len)
            val isLast = end >= len
            lines += MeasuredLine(
                text = text.substring(start, end),
                startChar = start,
                endChar = end,
                widthPx = width,
                isLastLineOfParagraph = isLast,
                endsWithCompressedPunct = false
            )
            start = end
            isFirst = false
        }
        return lines
    }

    private fun computeNaturalPositions(
        text: String,
        startX: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        compressLastPunct: Boolean = false,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): FloatArray {
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
        }
        pos[text.length] = x
        return pos
    }

    /**
     * CLREQ justified alignment:
     * Distribute extra horizontal space to Latin word spaces first, then CJK inter-character gaps.
     */
    private fun computeJustifiedPositions(
        text: String,
        startX: Float,
        targetWidth: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        compressLastPunct: Boolean = false,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): FloatArray {
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        var naturalW = 0f
        for (w in widths) naturalW += w
        val extra = (targetWidth - naturalW).coerceAtLeast(0f)

        // Only distribute extra justify space at word spaces and CJK boundaries —
        // NEVER stretch spacing inside Latin/ASCII words or inside grapheme clusters.
        val spaceIndices = mutableListOf<Int>()
        val cjkBoundaryIndices = HashSet<Int>()
        for (i in 0 until text.lastIndex) {
            val cur = text[i]
            val nxt = text[i + 1]
            if (cur == ' ') {
                spaceIndices += i
            } else if (!isAsciiWordChar(cur) || !isAsciiWordChar(nxt)) {
                val curCp = text.codePointAt(i)
                val isSurrogateMiddle = Character.isHighSurrogate(cur) && Character.isLowSurrogate(nxt)
                val isCombiningNext = Character.getType(text.codePointAt(i + 1)).let {
                    it == Character.NON_SPACING_MARK.toInt() || it == Character.COMBINING_SPACING_MARK.toInt()
                }
                if (!isSurrogateMiddle && !isCombiningNext && (curCp >= 0x2E80 || text.codePointAt(i + 1) >= 0x2E80)) {
                    cjkBoundaryIndices += i
                }
            }
        }

        val perSpaceExtra = if (spaceIndices.isNotEmpty()) {
            (extra * 0.65f / spaceIndices.size).coerceAtMost(fontSizePx * 0.45f)
        } else 0f
        val remainingExtra = (extra - perSpaceExtra * spaceIndices.size).coerceAtLeast(0f)
        val perCjkGapExtra = if (cjkBoundaryIndices.isNotEmpty()) {
            (remainingExtra / cjkBoundaryIndices.size).coerceAtMost(fontSizePx * 0.35f)
        } else 0f

        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
            if (i < text.lastIndex) {
                if (text[i] == ' ') x += perSpaceExtra
                if (i in cjkBoundaryIndices) x += perCjkGapExtra
            }
        }
        pos[text.length] = x
        return pos
    }


    private fun blockSpans(block: EpubBlock): List<InlineSpan> = when (block) {
        is EpubBlock.Heading -> block.spans
        is EpubBlock.Paragraph -> block.spans
        is EpubBlock.BlockQuote -> block.spans
        is EpubBlock.ListItem -> block.spans
        else -> emptyList()
    }

    private fun sliceSpans(
        spans: List<InlineSpan>,
        lineStart: Int,
        lineEnd: Int,
        @Suppress("UNUSED_PARAMETER") themeFgArgb: Long,
        @Suppress("UNUSED_PARAMETER") themeBgArgb: Long
    ): List<InlineSpan> {
        if (spans.isEmpty() || lineEnd <= lineStart) return emptyList()
        return spans.mapNotNull { span ->
            val ovStart = maxOf(span.start, lineStart)
            val ovEnd = minOf(span.end, lineEnd)
            if (ovEnd <= ovStart) return@mapNotNull null
            // Keep raw book color in span so theme changes repaint via ReaderPalette without re-layout.
            span.copy(
                start = ovStart - lineStart,
                end = ovEnd - lineStart
            )
        }
    }

    private fun isDarkColor(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return (0.299 * r + 0.587 * g + 0.114 * b) < 110
    }

    private fun isLightColor(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return (0.299 * r + 0.587 * g + 0.114 * b) > 200
    }

    private fun applyAlpha(argb: Long, alpha: Float): Long {
        val a = (alpha.coerceIn(0f, 1f) * 255f).toInt().toLong()
        return (a shl 24) or (argb and 0x00FFFFFFL)
    }

    private fun isAsciiWordChar(ch: Char): Boolean =
        ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '\'' || ch == '-'

    companion object {
        private val COMPRESSIBLE_END_PUNCT = setOf('，', '。', '、', '；', '：', '）', '」', '』', '】', '》', '〉', '”', '’')

        /** Shared text-transform helper so layout measurement and Canvas drawing use identical characters. */
        internal fun applyTextTransformForLayout(text: String, textTransform: String?, smallCaps: Boolean): String {
            if (text.isEmpty()) return text
            val transformed = when (textTransform?.lowercase(Locale.ROOT)) {
                "uppercase" -> text.uppercase(Locale.ROOT)
                "lowercase" -> text.lowercase(Locale.ROOT)
                "capitalize" -> text.replace(Regex("""(?<=^|[\s\p{Punct}])(\p{Ll})""")) { it.value.uppercase(Locale.ROOT) }
                else -> text
            }
            return if (smallCaps) transformed.uppercase(Locale.ROOT) else transformed
        }
    }
}
