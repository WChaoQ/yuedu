package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.EpubPackageParser
import com.yuedu.reader.engine.InlineSpan
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.ReaderPreferences
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

/**
 * Dedicated UI renderer for immutable [PageFragmentResult] display lists.
 *
 * Key guarantees:
 * - Draws each character at its exact [DrawItem.TextItem.charPositions] so justified
 *   alignment and CLREQ punctuation compression render identically to hit-testing.
 * - Fully renders [InlineSpan] styling (bold, italic, underline, strikethrough,
 *   monospace, superscript, subscript, links, and theme-adapted inline colors).
 * - Resolves and applies the selected Typeface (Serif, Sans, or imported TTF/OTF).
 * - Ensures wide-screen content width matches the exact inner Canvas width (no clipping).
 */
@Composable
fun ReaderPageView(
    session: BookSession,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onCenterTap: () -> Unit
) {
    val renderState by session.renderState.collectAsState()
    val prefs by session.preferences.collectAsState()
    val density = LocalDensity.current
    val painter = remember { DisplayListPainter() }
    val bitmapCache = remember(session.bookId) { ConcurrentHashMap<String, Bitmap>() }

    suspend fun loadBitmap(bookFile: File?, entryPath: String): Bitmap? {
        if (bookFile == null) return null
        bitmapCache[entryPath]?.let { return it }
        return withContext(Dispatchers.IO) {
            val bytes = EpubPackageParser.readEntryBytes(bookFile, entryPath) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )?.also { bmp ->
                if (bitmapCache.size > 16) bitmapCache.keys.firstOrNull()?.let(bitmapCache::remove)
                bitmapCache[entryPath] = bmp
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val isDual = isWide && !prefs.isVerticalScroll && maxWidth >= 720.dp
        val hMarginDp = if (isDual) 36f else prefs.horizontalMarginDp
        val columnWidthDp = if (isDual) (maxWidth / 2f) else maxWidth
        // Clamp outer column width to 640dp max, then subtract margins ONCE so Canvas & layout agree.
        val outerColumnWidthDp = columnWidthDp.value.coerceAtMost(640f)
        val innerContentWidthPx = ((outerColumnWidthDp - hMarginDp * 2f) * density.density)
            .coerceAtLeast(160f * density.density)
        val innerContentHeightPx = ((maxHeight.value - prefs.topMarginDp - prefs.bottomMarginDp) * density.density)
            .coerceAtLeast(220f * density.density)

        LaunchedEffect(innerContentWidthPx, innerContentHeightPx, density.density, isDual) {
            session.updateViewport(innerContentWidthPx, innerContentHeightPx, density.density, isDual)
        }

        if (renderState.isVerticalScroll) {
            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = renderState.chapterIndex.coerceIn(
                    0,
                    (renderState.scrollChunks.size - 1).coerceAtLeast(0)
                )
            )
            LaunchedEffect(listState, renderState.scrollChunks.size) {
                if (renderState.scrollChunks.isEmpty()) return@LaunchedEffect
                snapshotFlow {
                    val idx = listState.firstVisibleItemIndex
                    val firstVisible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == idx }
                    val itemHeight = firstVisible?.size?.takeIf { it > 0 } ?: 1
                    val fraction = (listState.firstVisibleItemScrollOffset.toFloat() / itemHeight).coerceIn(0f, 1f)
                    idx to fraction
                }
                    .distinctUntilChanged()
                    .collect { (idx, fraction) ->
                        val chunk = renderState.scrollChunks.getOrNull(idx) ?: return@collect
                        session.onScrollChanged(chunk.chapterIndex, fraction)
                    }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onCenterTap() })
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = outerColumnWidthDp.dp)
                        .fillMaxWidth()
                        .padding(horizontal = hMarginDp.dp)
                ) {
                    itemsIndexed(renderState.scrollChunks, key = { _, c -> c.key }) { _, chunk ->
                        val loadedImages = remember(chunk.key) { mutableStateMapOf<String, Bitmap>() }
                        LaunchedEffect(chunk.key) {
                            chunk.fragment.items.filterIsInstance<DrawItem.ImageItem>().forEach { img ->
                                loadBitmap(renderState.imageFile, img.entryPath)?.let { loadedImages[img.entryPath] = it }
                            }
                        }
                        val hDp = with(density) { chunk.fragment.usedHeightPx.toDp() }.coerceAtLeast(64.dp)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(hDp)
                                .pointerInput(chunk.key) {
                                    detectTapGestures(
                                        onTap = { onCenterTap() },
                                        onLongPress = { offset ->
                                            session.onLongPress(chunk.fragment, offset.x, offset.y)
                                        }
                                    )
                                }
                        ) {
                            drawIntoCanvas { canvas ->
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = chunk.fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath
                                )
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        } else {
            val dragAccum = remember { mutableFloatStateOf(0f) }
            val edgeReservePx = with(density) { 16.dp.toPx() }
            val visiblePages = renderState.visiblePages

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(renderState.chapterIndex, isDual) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum.floatValue = 0f },
                            onDragEnd = {
                                when {
                                    dragAccum.floatValue < -40f -> session.nextPage()
                                    dragAccum.floatValue > 40f -> session.previousPage()
                                }
                            },
                            onDragCancel = { dragAccum.floatValue = 0f },
                            onHorizontalDrag = { _, amount -> dragAccum.floatValue += amount }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                visiblePages.forEachIndexed { idx, fragment ->
                    val pageKey = "${renderState.chapterIndex}-${renderState.currentPage + idx}-${prefs.fontKey}"
                    val loadedImages = remember(pageKey) { mutableStateMapOf<String, Bitmap>() }
                    LaunchedEffect(pageKey) {
                        fragment.items.filterIsInstance<DrawItem.ImageItem>().forEach { img ->
                            loadBitmap(renderState.imageFile, img.entryPath)?.let { loadedImages[img.entryPath] = it }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = outerColumnWidthDp.dp)
                                .fillMaxWidth()
                                .padding(horizontal = hMarginDp.dp)
                                .pointerInput(pageKey, isDual) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            if (offset.x < edgeReservePx) return@detectTapGestures
                                            val ratio = if (size.width > 0) offset.x / size.width.toFloat() else 0.5f
                                            when {
                                                ratio < 0.30f -> session.previousPage()
                                                ratio > 0.70f -> session.nextPage()
                                                else -> onCenterTap()
                                            }
                                        },
                                        onLongPress = { offset ->
                                            session.onLongPress(fragment, offset.x, offset.y)
                                        }
                                    )
                                }
                        ) {
                            drawIntoCanvas { canvas ->
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private class DisplayListPainter {
    private val paintCache = HashMap<Int, TextPaint>()
    private val typefaceCache = HashMap<String, Typeface>()
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tempRect = RectF()
    private val LINK_BLUE = 0xFF0B57D0.toInt()
    private val LINK_BLUE_DARK = 0xFFA8C7FA.toInt()

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SANS -> Typeface.SANS_SERIF
            ReaderPreferences.FONT_SERIF -> Typeface.SERIF
            else -> {
                if (!fontFilePath.isNullOrBlank()) {
                    typefaceCache.getOrPut(fontFilePath) {
                        runCatching { Typeface.createFromFile(File(fontFilePath)) }.getOrDefault(Typeface.SERIF)
                    }
                } else Typeface.SERIF
            }
        }
    }

    private fun paintFor(
        fontKey: String,
        fontFilePath: String?,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        colorInt: Int,
        underline: Boolean,
        strikethrough: Boolean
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
        return paint
    }

    fun drawFragment(
        canvas: android.graphics.Canvas,
        fragment: PageFragmentResult,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?
    ) {
        for (item in fragment.items) {
            when (item) {
                is DrawItem.Background -> {
                    shapePaint.color = item.colorArgb.toInt()
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    if (item.cornerRadiusPx > 0f) {
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                    } else {
                        canvas.drawRect(tempRect, shapePaint)
                    }
                }
                is DrawItem.Border -> {
                    shapePaint.color = item.colorArgb.toInt()
                    shapePaint.style = Paint.Style.FILL
                    canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                }
                is DrawItem.Decoration -> {
                    shapePaint.color = item.colorArgb.toInt()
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
                    }
                }
                is DrawItem.TextItem -> drawTextItem(canvas, item, fontKey, fontFilePath)
            }
        }
    }

    private fun drawTextItem(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        fontKey: String,
        fontFilePath: String?
    ) {
        val text = item.text
        if (text.isEmpty()) return
        val hasSpans = item.spans.isNotEmpty()
        val hasPositions = item.charPositions.size >= text.length
        val isDarkText = isLightColor(item.colorArgb.toInt())

        if (!hasSpans && !hasPositions) {
            val paint = paintFor(
                fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                item.monospace, item.colorArgb.toInt(), item.underline, item.strikethrough
            )
            canvas.drawText(text, item.x, item.baseline, paint)
            return
        }

        // Draw character-by-character using precomputed charPositions so justified spacing
        // and compressed punctuation match layout bounds and hit-testing exactly.
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val end = (i + charCount).coerceAtMost(text.length)

            val active = if (hasSpans) item.spans.filter { i in it.start until it.end } else emptyList()
            val bold = item.bold || active.any(InlineSpan::bold)
            val italic = item.italic || active.any(InlineSpan::italic)
            val mono = item.monospace || active.any(InlineSpan::monospace)
            val isLink = active.any { !it.href.isNullOrBlank() }
            val underline = item.underline || isLink || active.any(InlineSpan::underline)
            val strikethrough = item.strikethrough || active.any(InlineSpan::strikethrough)
            val isSup = active.any(InlineSpan::superscript)
            val isSub = active.any(InlineSpan::subscript)
            val spanColor = active.lastOrNull { it.colorArgb != null }?.colorArgb?.toInt()
                ?: if (isLink) (if (isDarkText) LINK_BLUE_DARK else LINK_BLUE) else item.colorArgb.toInt()

            val sizePx = if (isSup || isSub) item.fontSizePx * 0.72f else item.fontSizePx
            val baseline = when {
                isSup -> item.baseline - item.fontSizePx * 0.34f
                isSub -> item.baseline + item.fontSizePx * 0.16f
                else -> item.baseline
            }
            val x = if (hasPositions) item.charPositions[i] else item.x

            val paint = paintFor(fontKey, fontFilePath, sizePx, bold, italic, mono, spanColor, underline, strikethrough)
            canvas.drawText(text, i, end, x, baseline, paint)
            i = end
        }
    }

    private fun isLightColor(argb: Int): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (0.299 * r + 0.587 * g + 0.114 * b) > 150
    }
}
