package com.yuedu.reader.engine

import kotlin.math.min

/**
 * Per-book context supplied to [StylePolicy] for font-size normalization and color decisions.
 */
data class BookContext(
    val baselineFontScale: Float = 1.0f,
    val bodyColorArgb: Long? = null
)

/**
 * Pure-Kotlin style reconciliation layer sitting between CSS cascade and layout.
 *
 * Implements the compromise typography rule:
 *   body text follows the reader's settings; structure & emphasis follow the book.
 */
object StylePolicy {
    const val MIN_SCALE = 0.75f
    const val SOFT_CAP_START = 1.4f
    const val COMPRESSION_FACTOR = 0.25f
    const val HARD_CAP = 1.6f
    const val MIN_HEADING_FALLBACK = 1.15f
    const val HEADING_SHRINK_STEP = 0.9f
    const val MAX_HEADING_LINES_BEFORE_SHRINK = 3

    // Ratios are relative to the reader-controlled body size (1.0 = body text).
    const val HEADING_1_SCALE = 1.60f
    const val HEADING_2_SCALE = 1.38f
    const val HEADING_3_SCALE = 1.22f
    const val HEADING_4_SCALE = 1.10f
    const val HEADING_5_6_SCALE = 1.02f
    const val CAPTION_SCALE = 0.82f
    const val FOOTNOTE_SCALE = 0.82f
    const val PRE_LINE_HEIGHT = 1.45f
    const val HEADING_LINE_HEIGHT = 1.35f

    const val MAX_HORIZONTAL_MARGIN_RATIO = 0.25f
    const val MAX_VERTICAL_MARGIN_EM = 2.0f
    const val MAX_VERTICAL_MARGIN_PAGE_RATIO = 0.15f
    const val MAX_LETTER_SPACING_EM = 0.2f

    const val BASELINE_SAMPLE_TARGET_CHARS = 2000

    /**
     * Normalizes an un-clamped book font scale relative to [baseline], preserving small/medium
     * hierarchy and softly compressing oversized headings toward [HARD_CAP].
     */
    fun displayScale(bookScale: Float, baseline: Float): Float {
        val safeBaseline = if (baseline > 0.01f && baseline.isFinite()) baseline else 1.0f
        val safeBook = if (bookScale > 0.01f && bookScale.isFinite()) bookScale else safeBaseline
        val r = safeBook / safeBaseline
        return when {
            r < MIN_SCALE -> MIN_SCALE
            r <= SOFT_CAP_START -> r
            else -> min(SOFT_CAP_START + (r - SOFT_CAP_START) * COMPRESSION_FACTOR, HARD_CAP)
        }
    }

    /**
     * Computes the relative scale to store on [InlineSpan.fontScale]:
     * `displayScale(inlineRawScale) / displayScale(blockRawScale)`.
     */
    fun relativeInlineScale(inlineRawScale: Float, blockRawScale: Float, baseline: Float): Float {
        val blockDisplay = displayScale(blockRawScale, baseline).coerceAtLeast(0.01f)
        val inlineDisplay = displayScale(inlineRawScale, baseline)
        return (inlineDisplay / blockDisplay).coerceIn(0.6f, 2.0f)
    }

    /**
     * Treats near-black author text colors (e.g. #000, #333) as "unspecified" so the active
     * reader theme foreground color applies cleanly.
     */
    fun isNearBlack(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return r <= 0x44 && g <= 0x44 && b <= 0x44
    }

    /**
     * Determines the dominant body paragraph font-size scale across the sampled chapters.
     * Accumulates character counts from body paragraphs until at least [BASELINE_SAMPLE_TARGET_CHARS]
     * characters have been observed. Falls back to 1.0f if insufficient body text exists.
     */
    fun computeBaseline(chapters: List<EpubChapter>): Float {
        val weights = HashMap<Int, Long>()
        var totalChars = 0L
        for (chapter in chapters) {
            for (block in chapter.blocks) {
                totalChars += accumulateBodyScale(block, weights)
            }
            if (totalChars >= BASELINE_SAMPLE_TARGET_CHARS) break
        }
        if (totalChars < BASELINE_SAMPLE_TARGET_CHARS || weights.isEmpty()) return 1.0f
        val bestKey = weights.maxByOrNull { it.value }?.key ?: return 1.0f
        return (bestKey / 100f).coerceIn(0.4f, 3.0f)
    }

    /**
     * Computes baseline from a flat list of blocks (e.g. incrementally across chapters).
     */
    fun accumulateBodyScale(block: EpubBlock, weights: MutableMap<Int, Long>): Long {
        return when (block) {
            is EpubBlock.Paragraph -> {
                if (block.isBlankSpacer || block.isCaption) return 0L
                val len = block.codePointLength.toLong()
                if (len <= 0L) return 0L
                val bucket = Math.round(block.style.fontSizeScale.coerceIn(0.3f, 4.0f) * 100f)
                weights[bucket] = (weights[bucket] ?: 0L) + len
                len
            }
            is EpubBlock.ContainerBox -> {
                var sum = 0L
                for (child in block.children) sum += accumulateBodyScale(child, weights)
                sum
            }
            else -> 0L
        }
    }

    /**
     * Applies the compromise typography policy to a block's raw cascaded [BlockStyle].
     * Replaces the old `if (space.useBookStyles) ... else ...` branching in layout.
     */
    fun apply(raw: BlockStyle, block: EpubBlock, ctx: BookContext): BlockStyle {
        val isHeading = block is EpubBlock.Heading
        val isPre = block is EpubBlock.Preformatted
        val isCaption = block is EpubBlock.Paragraph && block.isCaption

        val isBodyOrList = (block is EpubBlock.Paragraph && !isCaption) || block is EpubBlock.ListItem
        val normalizedScale = when {
            isHeading -> when ((block as EpubBlock.Heading).level) {
                1 -> HEADING_1_SCALE
                2 -> HEADING_2_SCALE
                3 -> HEADING_3_SCALE
                4 -> HEADING_4_SCALE
                else -> HEADING_5_6_SCALE
            }
            isBodyOrList -> 1.0f
            isCaption -> CAPTION_SCALE
            isPre -> min(displayScale(raw.fontSizeScale, ctx.baselineFontScale), 0.92f)
            else -> displayScale(raw.fontSizeScale, ctx.baselineFontScale)
        }

        val resolvedLineHeight: Float? = when {
            isHeading -> HEADING_LINE_HEIGHT
            isPre -> PRE_LINE_HEIGHT
            else -> null // Body text ALWAYS follows reader's lineHeightMultiplier
        }

        val resolvedLetterSpacing = when {
            isHeading -> raw.letterSpacingEm.coerceIn(0f, MAX_LETTER_SPACING_EM)
            else -> 0f // Body letter-spacing reset to 0
        }

        // Near-black body text color treated as unspecified (uses theme text color).
        val resolvedColor = raw.colorArgb?.takeUnless { isNearBlack(it) }

        // Avoid double-indenting paragraphs that already start with full-width ideographic space.
        val startsWithFullWidthSpace = block.plainText.startsWith('\u3000')
        val resolvedIndent = if (startsWithFullWidthSpace && raw.textIndentEm > 0f) {
            0f
        } else {
            raw.textIndentEm
        }

        // Cap vertical margins to 2em per side (viewport 15% cap applied during layout).
        val resolvedMarginTop = raw.marginTopEm.coerceIn(-MAX_VERTICAL_MARGIN_EM, MAX_VERTICAL_MARGIN_EM)
        val resolvedMarginBottom = raw.marginBottomEm.coerceIn(-MAX_VERTICAL_MARGIN_EM, MAX_VERTICAL_MARGIN_EM)

        return raw.copy(
            fontSizeScale = normalizedScale,
            lineHeightRatio = resolvedLineHeight,
            letterSpacingEm = resolvedLetterSpacing,
            colorArgb = resolvedColor,
            textIndentEm = resolvedIndent,
            marginTopEm = resolvedMarginTop,
            marginBottomEm = resolvedMarginBottom
        )
    }

    /**
     * Clamps combined left + right horizontal margin (in px) to at most 25% of [viewportWidthPx].
     */
    fun clampHorizontalMargins(
        leftPx: Float,
        rightPx: Float,
        viewportWidthPx: Float
    ): Pair<Float, Float> {
        val maxTotal = (viewportWidthPx * MAX_HORIZONTAL_MARGIN_RATIO).coerceAtLeast(0f)
        val posL = leftPx.coerceAtLeast(0f)
        val posR = rightPx.coerceAtLeast(0f)
        val sum = posL + posR
        if (sum <= maxTotal || sum <= 0f) return leftPx to rightPx
        val factor = maxTotal / sum
        return (if (leftPx > 0f) leftPx * factor else leftPx) to
            (if (rightPx > 0f) rightPx * factor else rightPx)
    }

    /**
     * Clamps a single vertical margin (in px) to `min(2em, 15% of page height)`.
     */
    fun clampVerticalMargin(marginPx: Float, fontPx: Float, pageHeightPx: Float): Float {
        val emCap = MAX_VERTICAL_MARGIN_EM * fontPx
        val pageCap = if (pageHeightPx.isFinite()) pageHeightPx * MAX_VERTICAL_MARGIN_PAGE_RATIO else emCap
        val cap = min(emCap, pageCap).coerceAtLeast(0f)
        return marginPx.coerceIn(-cap, cap)
    }
}
