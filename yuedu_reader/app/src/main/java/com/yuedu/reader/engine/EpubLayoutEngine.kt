package com.yuedu.reader.engine

import kotlin.math.ceil
import kotlin.math.max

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
    val themeFgArgb: Long,
    val themeBgArgb: Long,
    val orphans: Int = 2,
    val widows: Int = 2
) {
    val isInfiniteHeight: Boolean get() = heightPx.isInfinite()
}

/** Immutable continuation marker pointing to the exact next block + UTF-16 char index. */
data class BreakToken(
    val blockIndex: Int,
    val charIndex: Int
)

/** Immutable display-list item produced by [EpubLayoutEngine]. */
sealed interface DrawItem {
    val rect: FloatRect

    data class Background(
        override val rect: FloatRect,
        val colorArgb: Long,
        val cornerRadiusPx: Float = 0f
    ) : DrawItem

    data class Border(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float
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
        val isCompressedEndPunct: Boolean = false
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

    data class Decoration(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float
    ) : DrawItem
}

data class PageFragmentResult(
    val items: List<DrawItem>,
    val startCharOffset: Int,
    val endCharOffset: Int,
    val usedHeightPx: Float,
    val nextBreakToken: BreakToken?
)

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
class EpubLayoutEngine(private val shaper: TextShaper) {

    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     */
    fun layout(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken? = null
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
            val block = blocks[bIdx]
            val style = block.style
            val isResumedBlock = (bIdx == startBlock && startChar > 0)

            // 1. Forced page break before block
            if (!isResumedBlock && style.pageBreakBefore && items.isNotEmpty() && !space.isInfiniteHeight) {
                nextToken = BreakToken(bIdx, 0)
                break
            }

            val fontPx = (space.fontSizePx * style.fontSizeScale).coerceIn(10f * space.density, 44f * space.density)
            val lineHeightRatio = when (block) {
                is EpubBlock.Heading -> style.lineHeightRatio ?: 1.35f
                is EpubBlock.Preformatted -> style.lineHeightRatio ?: 1.45f
                is EpubBlock.BlockQuote, is EpubBlock.ListItem, is EpubBlock.Paragraph -> space.lineHeightMultiplier
                else -> space.lineHeightMultiplier
            }
            val lineHeightPx = fontPx * lineHeightRatio
            val rawMarginTop = if (isResumedBlock) 0f else style.marginTopEm * fontPx
            // Discard top margin at start of page unless forced break
            val collapsedTop = if (items.isEmpty() && !style.pageBreakBefore) 0f
            else max(rawMarginTop, prevMarginBottom)
            val marginBottom = style.marginBottomEm * fontPx
            val leftMargin = style.marginLeftEm * fontPx
            val rightMargin = style.marginRightEm * fontPx

            when (block) {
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
                        strokeWidthPx = ruleH
                    )
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ImageBlock -> {
                    val imgH = (space.heightPx.takeIf { it.isFinite() } ?: (360f * space.density))
                        .let { (it * 0.45f).coerceIn(120f * space.density, 360f * space.density) }
                    val totalH = collapsedTop + imgH
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val imgLeft = leftMargin
                    val imgRight = (space.widthPx - rightMargin).coerceAtLeast(imgLeft + 40f)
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

                    val quoteBarPad = if (block is EpubBlock.BlockQuote) 12f * space.density else 0f
                    val prePadH = if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val prePadV = if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val markerReserve = if (block is EpubBlock.ListItem) fontPx * 1.45f else 0f
                    val contentLeft = leftMargin + quoteBarPad + prePadH + markerReserve
                    val contentWidth = (space.widthPx - contentLeft - rightMargin - prePadH)
                        .coerceAtLeast(fontPx * 4f)
                    val firstIndentPx = if (!isResumedBlock && style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val letterSpacingPx = style.letterSpacingEm * fontPx
                    val isMono = style.monospace || block is EpubBlock.Preformatted
                    val metrics = shaper.fontMetrics(fontPx, style.bold, style.italic, isMono)

                    val remaining = fullText.substring(startChar)
                    val lines = breakLinesCLREQ(
                        text = remaining,
                        maxLineWidthPx = contentWidth,
                        firstLineIndentPx = firstIndentPx,
                        fontSizePx = fontPx,
                        bold = style.bold,
                        italic = style.italic,
                        monospace = isMono,
                        letterSpacingPx = letterSpacingPx
                    )
                    if (lines.isEmpty()) {
                        startChar = 0
                        continue
                    }

                    val availableH = space.heightPx - y - collapsedTop - prePadV * 2f
                    val maxLinesFit = if (space.isInfiniteHeight) {
                        lines.size
                    } else {
                        (availableH / lineHeightPx).toInt()
                    }

                    // Heading keep-with-next: avoid stranding heading at bottom of page without body lines
                    if (!space.isInfiniteHeight && block is EpubBlock.Heading && items.isNotEmpty() && lines.size <= 3) {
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
                    val blockBottom = blockTop + blockTextHeight + prePadV * 2f

                    // Optional block background (preformatted or CSS background; transparentize light bg in dark theme)
                    val rawBg = style.backgroundColorArgb
                    val resolvedBg = when {
                        block is EpubBlock.Preformatted -> applyAlpha(space.themeFgArgb, 0.06f)
                        rawBg != null && isDarkBg && isLightColor(rawBg) -> null
                        else -> rawBg
                    }
                    if (resolvedBg != null) {
                        items += DrawItem.Background(
                            rect = FloatRect(leftMargin, blockTop, space.widthPx - rightMargin, blockBottom),
                            colorArgb = resolvedBg,
                            cornerRadiusPx = if (block is EpubBlock.Preformatted) 6f * space.density else 0f
                        )
                    }

                    // Blockquote left bar
                    if (block is EpubBlock.BlockQuote) {
                        items += DrawItem.Border(
                            rect = FloatRect(leftMargin, blockTop + 2f * space.density, leftMargin + 3f * space.density, blockBottom - 2f * space.density),
                            colorArgb = applyAlpha(space.themeFgArgb, 0.25f),
                            strokeWidthPx = 3f * space.density
                        )
                    }

                    val adaptedFg = CssStylesheet.adaptColorForTheme(
                        style.colorArgb,
                        space.themeFgArgb,
                        space.themeBgArgb
                    ) ?: space.themeFgArgb
                    val textColor = if (block is EpubBlock.BlockQuote) applyAlpha(adaptedFg, 0.85f) else adaptedFg

                    var curY = blockTop + prePadV
                    val baselineOffset = (lineHeightPx - metrics.lineHeight) / 2f - metrics.ascent

                    for (lIdx in 0 until linesToPlace) {
                        val line = lines[lIdx]
                        val isFirstLine = (lIdx == 0 && !isResumedBlock)
                        val lineIndent = if (isFirstLine) firstIndentPx else 0f
                        val availableLineW = contentWidth - lineIndent
                        val startX: Float
                        val charPositions: FloatArray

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
                                compressLastPunct = line.endsWithCompressedPunct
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
                                compressLastPunct = line.endsWithCompressedPunct
                            )
                        }

                        // List item marker drawn before first line
                        if (block is EpubBlock.ListItem && isFirstLine) {
                            val markerX = leftMargin + quoteBarPad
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
                                charPositions = markerPositions
                            )
                        }

                        val sourceOffset = block.charOffset + fullText.codePointCount(0, startChar + line.startChar)
                        if (firstOffset < 0) firstOffset = sourceOffset
                        lastOffset = sourceOffset + line.text.codePointCount(0, line.text.length)

                        val absLineStart = startChar + line.startChar
                        val absLineEnd = startChar + line.endChar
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
                            spans = lineSpans,
                            isCompressedEndPunct = line.endsWithCompressedPunct
                        )
                        curY += lineHeightPx
                    }

                    y = blockBottom
                    prevMarginBottom = marginBottom

                    if (linesToPlace < lines.size) {
                        val resumeChar = startChar + lines[linesToPlace].startChar
                        nextToken = BreakToken(bIdx, resumeChar)
                        break
                    }

                    if (!space.isInfiniteHeight && style.pageBreakAfter && bIdx + 1 < blocks.size) {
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

    /** Paginates an entire chapter into a deterministic page table. */
    fun paginateChapter(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace
    ): ChapterLayoutTable {
        val pages = mutableListOf<PageFragmentResult>()
        val tokens = mutableListOf<BreakToken>()
        var token: BreakToken? = BreakToken(0, 0)
        var guard = 0
        while (token != null && guard < 2000) {
            tokens += token
            val page = layout(chapterIndex, blocks, space, token)
            pages += page
            val next = page.nextBreakToken
            if (next == null || next == token) break
            token = next
            guard++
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
    private fun breakLinesCLREQ(
        text: String,
        maxLineWidthPx: Float,
        firstLineIndentPx: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): List<MeasuredLine> {
        val lines = mutableListOf<MeasuredLine>()
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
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
                // Avoid splitting surrogate pair
                if (Character.isLowSurrogate(text[end])) end--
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
        compressLastPunct: Boolean = false
    ): FloatArray {
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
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
        compressLastPunct: Boolean = false
    ): FloatArray {
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        var naturalW = 0f
        for (w in widths) naturalW += w
        val extra = (targetWidth - naturalW).coerceAtLeast(0f)

        val spaceIndices = mutableListOf<Int>()
        val cjkGapCount = (text.length - 1).coerceAtLeast(0)
        for (i in 0 until text.lastIndex) {
            if (text[i] == ' ') spaceIndices += i
        }

        val perSpaceExtra = if (spaceIndices.isNotEmpty()) {
            (extra * 0.65f / spaceIndices.size).coerceAtMost(fontSizePx * 0.45f)
        } else 0f
        val remainingExtra = (extra - perSpaceExtra * spaceIndices.size).coerceAtLeast(0f)
        val perCharExtra = if (cjkGapCount > 0) (remainingExtra / cjkGapCount).coerceAtMost(fontSizePx * 0.35f) else 0f

        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
            if (i < text.lastIndex) {
                x += perCharExtra
                if (text[i] == ' ') x += perSpaceExtra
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
        themeFgArgb: Long,
        themeBgArgb: Long
    ): List<InlineSpan> {
        if (spans.isEmpty() || lineEnd <= lineStart) return emptyList()
        return spans.mapNotNull { span ->
            val ovStart = maxOf(span.start, lineStart)
            val ovEnd = minOf(span.end, lineEnd)
            if (ovEnd <= ovStart) return@mapNotNull null
            val adaptedColor = CssStylesheet.adaptColorForTheme(span.colorArgb, themeFgArgb, themeBgArgb)
            span.copy(
                start = ovStart - lineStart,
                end = ovEnd - lineStart,
                colorArgb = adaptedColor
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

    companion object {
        private val COMPRESSIBLE_END_PUNCT = setOf('，', '。', '、', '；', '：', '）', '」', '』', '】', '》', '〉', '”', '’')
    }
}
