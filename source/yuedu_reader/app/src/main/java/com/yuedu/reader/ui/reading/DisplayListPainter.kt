package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.ui.geometry.Offset
import com.yuedu.reader.engine.BorderStyle
import com.yuedu.reader.engine.ColorRole
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.EpubLayoutEngine
import com.yuedu.reader.engine.FloatRect
import com.yuedu.reader.engine.InkColor
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.engine.ReaderPreferences
import java.io.File

/**
 * Pure Android Canvas painter for immutable [PageFragmentResult] display lists.
 *
 * - Resolves all colors dynamically against [ReaderPalette] at draw time so switching
 *   themes only repaints without re-paginating or invalidating layout caches.
 * - Shares [EpubLayoutEngine.applyTextTransformForLayout] and a single 0.72x sup/sub
 *   scale with layout measurement (eliminates double 0.72×0.72 shrinking).
 */
internal class DisplayListPainter {
    private val paintCache = object : LinkedHashMap<Int, TextPaint>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, TextPaint>?): Boolean = size > 64
    }

    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handlePath = Path()
    private val tempRect = RectF()
    private val tableScrollOffsets = HashMap<String, Float>()

    fun scrollTableAt(fragment: PageFragmentResult, x: Float, y: Float, deltaX: Float): Boolean {
        val table = fragment.items.filterIsInstance<DrawItem.ScrollTable>()
            .lastOrNull { it.rect.contains(x, y) && it.contentWidth > it.rect.width + 1f }
            ?: return false
        val maxOffset = (table.contentWidth - table.rect.width).coerceAtLeast(0f)
        val old = tableScrollOffsets[table.tableBlockId] ?: 0f
        val next = (old - deltaX).coerceIn(0f, maxOffset)
        if (kotlin.math.abs(next - old) < 0.5f) return false
        tableScrollOffsets[table.tableBlockId] = next
        return true
    }


    fun drawSelectionHighlights(
        canvas: android.graphics.Canvas,
        rects: List<FloatRect>,
        palette: ReaderPalette
    ) {
        if (rects.isEmpty()) return
        shapePaint.color = palette.colorFor(ColorRole.SELECTION)
        shapePaint.style = Paint.Style.FILL
        for (r in rects) {
            tempRect.set(r.left, r.top + 1f, r.right, r.bottom - 1f)
            canvas.drawRoundRect(tempRect, 4f, 4f, shapePaint)
        }
    }

    fun drawSelectionHandles(
        canvas: android.graphics.Canvas,
        startHandle: Offset?,
        endHandle: Offset?,
        density: Float,
        palette: ReaderPalette
    ) {
        val color = palette.colorFor(ColorRole.HANDLE)
        val radius = 7.5f * density
        val strokeW = 2f * density
        shapePaint.color = color
        shapePaint.style = Paint.Style.FILL

        startHandle?.let { p ->
            shapePaint.strokeWidth = strokeW
            canvas.drawLine(p.x, p.y - 22f * density, p.x, p.y, shapePaint)
            handlePath.reset()
            handlePath.addCircle(p.x - radius * 0.85f, p.y + radius, radius, Path.Direction.CW)
            handlePath.moveTo(p.x, p.y)
            handlePath.lineTo(p.x - radius * 0.85f, p.y + radius * 0.1f)
            handlePath.lineTo(p.x, p.y + radius)
            handlePath.close()
            canvas.drawPath(handlePath, shapePaint)
        }
        endHandle?.let { p ->
            shapePaint.strokeWidth = strokeW
            canvas.drawLine(p.x, p.y - 22f * density, p.x, p.y, shapePaint)
            handlePath.reset()
            handlePath.addCircle(p.x + radius * 0.85f, p.y + radius, radius, Path.Direction.CW)
            handlePath.moveTo(p.x, p.y)
            handlePath.lineTo(p.x + radius * 0.85f, p.y + radius * 0.1f)
            handlePath.lineTo(p.x, p.y + radius)
            handlePath.close()
            canvas.drawPath(handlePath, shapePaint)
        }
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface =
        com.yuedu.reader.engine.TypefaceFactory.resolve(monospace, fontKey, fontFilePath)

    private fun paintFor(
        fontKey: String,
        fontFilePath: String?,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        colorInt: Int,
        underline: Boolean,
        strikethrough: Boolean,
        letterSpacingPx: Float = 0f
    ): TextPaint {
        val styleBits = (if (bold) 1 else 0) or
            (if (italic) 2 else 0) or
            (if (monospace) 4 else 0)
        val key = (fontKey.hashCode() * 31 + fontSizePx.toInt()) * 16 + styleBits
        val paint = paintCache.getOrPut(key) {
            val base = resolveBaseTypeface(monospace, fontKey, fontFilePath)
            val tfStyle = when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                textSize = fontSizePx
                typeface = Typeface.create(base, tfStyle)
            }
        }
        paint.textSize = fontSizePx
        paint.color = colorInt
        paint.isUnderlineText = underline
        paint.isStrikeThruText = strikethrough
        paint.letterSpacing = if (fontSizePx > 0f && letterSpacingPx != 0f) {
            (letterSpacingPx / fontSizePx).coerceIn(-0.1f, 0.5f)
        } else 0f
        return paint
    }

    private fun applyAlpha(colorInt: Int, alpha: Float): Int {
        if (alpha >= 0.999f) return colorInt
        val origA = (colorInt ushr 24) and 0xFF
        val nextA = (origA * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return (nextA shl 24) or (colorInt and 0x00FFFFFF)
    }

    fun drawFragment(
        canvas: android.graphics.Canvas,
        fragment: PageFragmentResult,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?,
        palette: ReaderPalette
    ) {
        for (item in fragment.items) {
            when (item) {
                is DrawItem.Background -> {
                    val color = palette.resolve(item.ink, isForeground = false)
                    if (((color ushr 24) and 0xFF) == 0) continue
                    shapePaint.color = color
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    if (item.cornerRadiusPx > 0f) {
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                    } else {
                        canvas.drawRect(tempRect, shapePaint)
                    }
                }
                is DrawItem.Border -> {
                    if (item.borderStyle == BorderStyle.NONE) continue
                    shapePaint.color = palette.resolve(item.ink, isForeground = true)
                    val sw = item.strokeWidthPx.coerceAtLeast(1f)
                    if (item.cornerRadiusPx > 0f) {
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = sw
                        shapePaint.pathEffect = when (item.borderStyle) {
                            BorderStyle.DASHED -> DashPathEffect(floatArrayOf(sw * 4f, sw * 2.5f), 0f)
                            BorderStyle.DOTTED -> DashPathEffect(floatArrayOf(sw * 1.2f, sw * 2f), 0f)
                            else -> null
                        }
                        tempRect.set(
                            item.rect.left + sw / 2f,
                            item.rect.top + sw / 2f,
                            item.rect.right - sw / 2f,
                            item.rect.bottom - sw / 2f
                        )
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                        shapePaint.pathEffect = null
                        shapePaint.style = Paint.Style.FILL
                    } else if (item.borderStyle == BorderStyle.DASHED || item.borderStyle == BorderStyle.DOTTED) {
                        val isHorizontal = item.rect.width >= item.rect.height
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = sw
                        shapePaint.pathEffect = if (item.borderStyle == BorderStyle.DASHED) {
                            DashPathEffect(floatArrayOf(sw * 4f, sw * 2.5f), 0f)
                        } else {
                            DashPathEffect(floatArrayOf(sw * 1.2f, sw * 2f), 0f)
                        }
                        if (isHorizontal) {
                            val cy = (item.rect.top + item.rect.bottom) / 2f
                            canvas.drawLine(item.rect.left, cy, item.rect.right, cy, shapePaint)
                        } else {
                            val cx = (item.rect.left + item.rect.right) / 2f
                            canvas.drawLine(cx, item.rect.top, cx, item.rect.bottom, shapePaint)
                        }
                        shapePaint.pathEffect = null
                        shapePaint.style = Paint.Style.FILL
                    } else if (item.borderStyle == BorderStyle.DOUBLE) {
                        shapePaint.style = Paint.Style.FILL
                        val lineW = (sw * 0.35f).coerceAtLeast(1f)
                        val isHorizontal = item.rect.width >= item.rect.height
                        if (isHorizontal) {
                            canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.top + lineW, shapePaint)
                            canvas.drawRect(item.rect.left, item.rect.bottom - lineW, item.rect.right, item.rect.bottom, shapePaint)
                        } else {
                            canvas.drawRect(item.rect.left, item.rect.top, item.rect.left + lineW, item.rect.bottom, shapePaint)
                            canvas.drawRect(item.rect.right - lineW, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                        }
                    } else {
                        shapePaint.style = Paint.Style.FILL
                        canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                    }
                }
                is DrawItem.Decoration -> {
                    shapePaint.color = palette.resolve(item.ink, isForeground = true)
                    shapePaint.strokeWidth = item.strokeWidthPx
                    canvas.drawLine(item.rect.left, item.rect.top, item.rect.right, item.rect.top, shapePaint)
                }
                is DrawItem.ImageItem -> {
                    val bmp = images[item.entryPath]
                    if (bmp != null) {
                        val scale = minOf(item.rect.width / bmp.width, item.rect.height / bmp.height)
                        val drawW = bmp.width * scale
                        val drawH = bmp.height * scale
                        val left = item.rect.left + (item.rect.width - drawW) / 2f
                        val top = item.rect.top + (item.rect.height - drawH) / 2f
                        tempRect.set(left, top, left + drawW, top + drawH)
                        canvas.drawBitmap(bmp, null, tempRect, null)
                    } else if (item.rect.width > 12f && item.rect.height > 12f) {
                        val phColor = palette.colorFor(ColorRole.PLACEHOLDER)
                        tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                        shapePaint.color = applyAlpha(phColor, 0.12f)
                        shapePaint.style = Paint.Style.FILL
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.color = applyAlpha(phColor, 0.40f)
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = 1.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.style = Paint.Style.FILL
                        val label = item.alt.ifBlank { "图片" }
                        val phPaint = paintFor(
                            fontKey, fontFilePath,
                            fontSizePx = (item.rect.height * 0.16f).coerceIn(14f, 32f),
                            bold = false, italic = false, monospace = false,
                            colorInt = phColor,
                            underline = false, strikethrough = false
                        )
                        val maxTextW = (item.rect.width - 24f).coerceAtLeast(16f)
                        val measured = phPaint.measureText(label)
                        val drawLabel = if (measured > maxTextW && label.length > 4) {
                            val ratio = (maxTextW / measured).coerceIn(0.1f, 1f)
                            val count = (label.length * ratio).toInt().coerceAtLeast(1)
                            label.take(count) + "…"
                        } else label
                        val textW = phPaint.measureText(drawLabel)
                        val tx = item.rect.left + (item.rect.width - textW) / 2f
                        val fm = phPaint.fontMetrics
                        val ty = item.rect.top + (item.rect.height - (fm.ascent + fm.descent)) / 2f
                        canvas.drawText(drawLabel, tx, ty, phPaint)
                    }
                }
                is DrawItem.ScrollTable -> {
                    canvas.save()
                    canvas.clipRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    canvas.translate(item.rect.left, item.rect.top)
                    val horizontalOffset = (tableScrollOffsets[item.tableBlockId] ?: 0f)
                        .coerceIn(0f, (item.contentWidth - item.rect.width).coerceAtLeast(0f))
                    canvas.translate(-horizontalOffset, 0f)
                    drawFragment(
                        canvas = canvas,
                        fragment = PageFragmentResult(item.items, 0, 0, item.rect.height, null),
                        images = images,
                        fontKey = fontKey,
                        fontFilePath = fontFilePath,
                        palette = palette
                    )
                    canvas.restore()
                }
                is DrawItem.TextItem -> drawTextItem(canvas, item, images, fontKey, fontFilePath, palette)
            }
        }
    }

    private data class ResolvedCharStyle(
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val underline: Boolean,
        val strikethrough: Boolean,
        val isSup: Boolean,
        val isSub: Boolean,
        val colorInt: Int,
        val fontScale: Float = 1f,
        val backgroundArgb: Long? = null,
        val letterSpacingEm: Float = 0f,
        val smallCaps: Boolean = false,
        val textTransform: String? = null,
        val isLink: Boolean = false
    )

    private fun resolveStyleAt(
        item: DrawItem.TextItem,
        index: Int,
        baseTextColor: Int,
        palette: ReaderPalette
    ): ResolvedCharStyle {
        val active = item.spans
        var bold = item.bold
        var italic = item.italic
        var mono = item.monospace
        var isLink = false
        var underline = item.underline
        var strikethrough = item.strikethrough
        var isSup = false
        var isSub = false
        var overrideColor: Long? = null
        var bgArgb: Long? = null
        var fontScale = 1f
        var letterSpacingEm = 0f
        var smallCaps = item.smallCaps
        var textTransform = item.textTransform
        for (s in active) {
            if (index in s.start until s.end) {
                if (s.bold) bold = true
                if (s.italic) italic = true
                if (s.monospace) mono = true
                if (!s.href.isNullOrBlank()) isLink = true
                if (s.underline) underline = true
                if (s.strikethrough) strikethrough = true
                if (s.superscript) isSup = true
                if (s.subscript) isSub = true
                if (s.colorArgb != null) overrideColor = s.colorArgb
                if (s.backgroundArgb != null) bgArgb = s.backgroundArgb
                if (s.superscript || s.subscript) {
                    // Single 0.72 scale matching EpubLayoutEngine.runStyleAt (fixes 0.72 * 0.72 bug)
                    fontScale = minOf(fontScale, 0.72f)
                } else if (s.fontScale != 1f && s.fontScale > 0f) {
                    fontScale = s.fontScale
                }
                if (s.letterSpacingEm != 0f) letterSpacingEm = s.letterSpacingEm
                if (s.smallCaps) smallCaps = true
                if (s.textTransform != null) textTransform = s.textTransform
            }
        }
        val colorInt = when {
            overrideColor != null -> palette.resolve(InkColor.Book(overrideColor, on = bgArgb), isForeground = true)
            isLink -> palette.colorFor(ColorRole.LINK)
            else -> baseTextColor
        }
        return ResolvedCharStyle(
            bold = bold,
            italic = italic,
            mono = mono,
            underline = underline && !isLink,
            strikethrough = strikethrough,
            isSup = isSup,
            isSub = isSub,
            colorInt = applyAlpha(colorInt, item.alpha),
            fontScale = fontScale.coerceIn(0.5f, 2.5f),
            backgroundArgb = bgArgb,
            letterSpacingEm = letterSpacingEm,
            smallCaps = smallCaps,
            textTransform = textTransform,
            isLink = isLink
        )
    }

    private fun drawTextItem(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?,
        palette: ReaderPalette
    ) {
        val text = item.text
        if (text.isEmpty()) return
        val hasSpans = item.spans.isNotEmpty()
        val hasPositions = item.charPositions.size >= text.length
        val baseTextColor = applyAlpha(palette.resolve(item.ink, isForeground = true), item.alpha)

        if (!hasSpans && !item.isJustified) {
            val effectiveSize = if (item.smallCaps) item.fontSizePx * 0.88f else item.fontSizePx
            val displayText = EpubLayoutEngine.applyTextTransformForLayout(text, item.textTransform, item.smallCaps)
            val paint = paintFor(
                fontKey, fontFilePath, effectiveSize, item.bold, item.italic,
                item.monospace, baseTextColor, item.underline, item.strikethrough,
                letterSpacingPx = item.letterSpacingPx
            )
            canvas.drawText(displayText, item.x, item.baseline, paint)
            return
        }

        if (!item.isJustified) {
            var runStart = 0
            while (runStart < text.length) {
                val style = resolveStyleAt(item, runStart, baseTextColor, palette)
                var runEnd = runStart + Character.charCount(text.codePointAt(runStart))
                while (runEnd < text.length) {
                    val nextStyle = resolveStyleAt(item, runEnd, baseTextColor, palette)
                    if (nextStyle != style) break
                    runEnd += Character.charCount(text.codePointAt(runEnd))
                }
                val sizePx = item.fontSizePx * style.fontScale
                val baseline = when {
                    style.isSup -> item.baseline - item.fontSizePx * 0.34f
                    style.isSub -> item.baseline + item.fontSizePx * 0.16f
                    else -> item.baseline
                }
                val x = if (hasPositions) item.charPositions[runStart] else item.x
                val effectiveSize = if (style.smallCaps) sizePx * 0.88f else sizePx
                val lsPx = if (style.letterSpacingEm != 0f) style.letterSpacingEm * effectiveSize else item.letterSpacingPx
                val paint = paintFor(
                    fontKey, fontFilePath, effectiveSize, style.bold, style.italic,
                    style.mono, style.colorInt, style.underline, style.strikethrough,
                    letterSpacingPx = lsPx
                )
                if (style.isLink && (runStart == 0 ||
                    !resolveStyleAt(item, runStart - 1, baseTextColor, palette).isLink)
                ) {
                    drawLinkGlyph(canvas, x, baseline, sizePx, style.colorInt)
                }
                style.backgroundArgb?.let { bg ->
                    val resolvedBg = palette.resolve(InkColor.Book(bg), isForeground = false)
                    if (((resolvedBg ushr 24) and 0xFF) != 0) {
                        val runWidth = if (hasPositions && runEnd < text.length) {
                            (item.charPositions[runEnd] - x).coerceAtLeast(paint.measureText(text, runStart, runEnd))
                        } else {
                            paint.measureText(text, runStart, runEnd)
                        }
                        shapePaint.color = resolvedBg
                        shapePaint.style = Paint.Style.FILL
                        val top = baseline - sizePx * 0.92f
                        val bottom = baseline + sizePx * 0.24f
                        tempRect.set(x, top, x + runWidth, bottom)
                        canvas.drawRoundRect(tempRect, 4f, 4f, shapePaint)
                    }
                }
                val runText = text.substring(runStart, runEnd)
                if (runText.contains('\uFFFC')) {
                    var ci = runStart
                    while (ci < runEnd) {
                        val cp = text.codePointAt(ci)
                        val cc = Character.charCount(cp)
                        val cx = if (hasPositions && ci in item.charPositions.indices) item.charPositions[ci] else x
                        if (cp == 0xFFFC) {
                            val imgSpan = item.spans.firstOrNull { ci in it.start until it.end && it.inlineImagePath != null }
                            val bmp = imgSpan?.inlineImagePath?.let { images[it] }
                            if (bmp != null) {
                                drawInlineBitmap(canvas, bmp, imgSpan, cx, baseline, sizePx, baseTextColor, palette.isDark)
                            }
                        } else {
                            canvas.drawText(text, ci, ci + cc, cx, baseline, paint)
                        }
                        ci += cc
                    }
                } else {
                    val transformed = EpubLayoutEngine.applyTextTransformForLayout(runText, style.textTransform, style.smallCaps)
                    canvas.drawText(transformed, x, baseline, paint)
                }
                runStart = runEnd
            }
            drawRubyAndEmphasis(canvas, item, fontKey, fontFilePath, baseTextColor)
            return
        }

        // P1 perf: fast single drawText path for justified lines with no inline spans & uniform spacing.
        if (!hasSpans && hasPositions && text.length >= 2 && !text.contains('\uFFFC')) {
            val step0 = item.charPositions[1] - item.charPositions[0]
            var uniform = step0 > 0f
            for (k in 2 until text.length) {
                if (kotlin.math.abs((item.charPositions[k] - item.charPositions[k - 1]) - step0) > 0.75f) {
                    uniform = false
                    break
                }
            }
            if (uniform) {
                val naturalW = paintFor(
                    fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                    item.monospace, baseTextColor, item.underline, item.strikethrough,
                    letterSpacingPx = item.letterSpacingPx
                ).measureText(text)
                val targetW = (item.charPositions.last() - item.charPositions.first()) + (naturalW / text.length)
                val extraPerChar = ((targetW - naturalW) / text.length).coerceAtLeast(0f)
                val fastPaint = paintFor(
                    fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                    item.monospace, baseTextColor, item.underline, item.strikethrough,
                    letterSpacingPx = item.letterSpacingPx + extraPerChar
                )
                val displayText = EpubLayoutEngine.applyTextTransformForLayout(text, item.textTransform, item.smallCaps)
                canvas.drawText(displayText, item.x - extraPerChar * 0.5f, item.baseline, fastPaint)
                return
            }
        }

        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val end = (i + charCount).coerceAtMost(text.length)

            val style = if (hasSpans) resolveStyleAt(item, i, baseTextColor, palette)
            else ResolvedCharStyle(item.bold, item.italic, item.monospace, item.underline, item.strikethrough, false, false, baseTextColor)

            val sizePx = item.fontSizePx * style.fontScale
            val baseline = when {
                style.isSup -> item.baseline - item.fontSizePx * 0.34f
                style.isSub -> item.baseline + item.fontSizePx * 0.16f
                else -> item.baseline
            }
            val x = if (hasPositions) item.charPositions[i] else item.x
            val effectiveSize = if (style.smallCaps) sizePx * 0.88f else sizePx
            val lsPx = if (style.letterSpacingEm != 0f) style.letterSpacingEm * effectiveSize else item.letterSpacingPx
            val paint = paintFor(
                fontKey, fontFilePath, effectiveSize, style.bold, style.italic,
                style.mono, style.colorInt, style.underline, style.strikethrough,
                letterSpacingPx = lsPx
            )
            if (style.isLink && (i == 0 ||
                !resolveStyleAt(item, i - 1, baseTextColor, palette).isLink)
            ) {
                drawLinkGlyph(canvas, x, baseline, sizePx, style.colorInt)
            }
            style.backgroundArgb?.let { bg ->
                val resolvedBg = palette.resolve(InkColor.Book(bg), isForeground = false)
                if (((resolvedBg ushr 24) and 0xFF) != 0) {
                    val glyphW = paint.measureText(text, i, end)
                    shapePaint.color = resolvedBg
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(x, baseline - sizePx * 0.92f, x + glyphW, baseline + sizePx * 0.24f)
                    canvas.drawRect(tempRect, shapePaint)
                }
            }
            if (cp == 0xFFFC) {
                val imgSpan = item.spans.firstOrNull { i in it.start until it.end && it.inlineImagePath != null }
                val bmp = imgSpan?.inlineImagePath?.let { images[it] }
                if (bmp != null) {
                    drawInlineBitmap(canvas, bmp, imgSpan, x, baseline, sizePx, baseTextColor, palette.isDark)
                }
            } else {
                val glyph = EpubLayoutEngine.applyTextTransformForLayout(text.substring(i, end), style.textTransform, style.smallCaps)
                canvas.drawText(glyph, x, baseline, paint)
            }
            i = end
        }
        drawRubyAndEmphasis(canvas, item, fontKey, fontFilePath, baseTextColor)
    }

    private fun drawLinkGlyph(
        canvas: android.graphics.Canvas,
        textX: Float,
        baseline: Float,
        fontSizePx: Float,
        color: Int
    ) {
        // Material-style link mark sized to the text run, not a tiny superscript.
        val size = (fontSizePx * 0.82f).coerceIn(12f, 22f)
        val left = textX - size - (fontSizePx * 0.12f)
        val top = baseline - size * 0.78f
        val oldColor = shapePaint.color
        val oldStyle = shapePaint.style
        val oldStroke = shapePaint.strokeWidth
        shapePaint.color = color
        shapePaint.style = Paint.Style.STROKE
        shapePaint.strokeWidth = (size * 0.14f).coerceAtLeast(1f)
        // Two interlocking rounded strokes, matching the MD3 "link" affordance.
        shapePaint.strokeCap = Paint.Cap.ROUND
        tempRect.set(left + size * 0.02f, top + size * 0.10f, left + size * 0.70f, top + size * 0.56f)
        canvas.drawRoundRect(tempRect, size * 0.22f, size * 0.22f, shapePaint)
        tempRect.set(left + size * 0.30f, top + size * 0.44f, left + size * 0.98f, top + size * 0.90f)
        canvas.drawRoundRect(tempRect, size * 0.22f, size * 0.22f, shapePaint)
        shapePaint.color = oldColor
        shapePaint.style = oldStyle
        shapePaint.strokeWidth = oldStroke
    }

    private fun drawInlineBitmap(
        canvas: android.graphics.Canvas,
        bmp: Bitmap,
        imgSpan: com.yuedu.reader.engine.InlineSpan,
        x: Float,
        baseline: Float,
        sizePx: Float,
        tintColor: Int,
        isDark: Boolean
    ) {
        val drawH = (imgSpan.imageHeightEm ?: 1.0f) * sizePx
        val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f }
            ?: (bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
        val drawW = imgSpan.imageWidthEm?.let { it * sizePx } ?: (drawH * aspect.coerceIn(0.25f, 4f))
        val top = when (imgSpan.verticalAlign) {
            "middle" -> baseline - sizePx * 0.35f - drawH / 2f
            "super" -> baseline - sizePx * 0.34f - drawH * 0.85f
            "sub" -> baseline + sizePx * 0.16f - drawH * 0.85f
            else -> baseline - drawH * 0.88f
        }
        tempRect.set(x, top, x + drawW, top + drawH)
        if (isDark && bmp.width <= 128 && bmp.height <= 128 && bmp.hasAlpha()) {
            val prevFilter = shapePaint.colorFilter
            shapePaint.colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(bmp, null, tempRect, shapePaint)
            shapePaint.colorFilter = prevFilter
        } else {
            canvas.drawBitmap(bmp, null, tempRect, null)
        }
    }

    private fun drawRubyAndEmphasis(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        fontKey: String,
        fontFilePath: String?,
        baseTextColor: Int
    ) {
        val text = item.text
        if (item.spans.isEmpty() || item.charPositions.size < text.length) return
        for (sp in item.spans) {
            val s = sp.start.coerceIn(0, text.length - 1)
            val e = sp.end.coerceIn(s + 1, text.length)
            if (!sp.rubyText.isNullOrBlank()) {
                val x0 = item.charPositions[s]
                val x1 = if (e < item.charPositions.size) item.charPositions[e] else item.rect.right
                val rubySize = (item.fontSizePx * 0.5f).coerceAtLeast(8f)
                val rubyPaint = paintFor(
                    fontKey, fontFilePath, rubySize,
                    bold = false, italic = false, monospace = false,
                    colorInt = baseTextColor, underline = false, strikethrough = false
                )
                val rw = rubyPaint.measureText(sp.rubyText)
                val rx = x0 + ((x1 - x0) - rw) / 2f
                val ry = item.baseline - item.fontSizePx * 0.92f
                canvas.drawText(sp.rubyText, rx, ry, rubyPaint)
            }
            if (sp.emphasisDot) {
                shapePaint.color = baseTextColor
                shapePaint.style = Paint.Style.FILL
                val dotRadius = (item.fontSizePx * 0.085f).coerceAtLeast(1.8f)
                var ci = s
                while (ci < e) {
                    val cp = text.codePointAt(ci)
                    val cc = Character.charCount(cp)
                    if (!Character.isWhitespace(cp)) {
                        val cx0 = item.charPositions[ci]
                        val cx1 = if (ci + cc < item.charPositions.size) item.charPositions[ci + cc] else (cx0 + item.fontSizePx)
                        canvas.drawCircle((cx0 + cx1) / 2f, item.baseline + item.fontSizePx * 0.24f, dotRadius, shapePaint)
                    }
                    ci += cc
                }
            }
        }
    }
}
