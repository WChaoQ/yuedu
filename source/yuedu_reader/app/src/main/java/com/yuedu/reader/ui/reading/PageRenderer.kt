package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Picture
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.BorderStyle
import com.yuedu.reader.engine.ChineseTextLayout
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.FloatRect
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.ReaderPreferences
import com.yuedu.reader.engine.TextSelection
import com.yuedu.reader.ui.theme.YueduMotion
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

private enum class DraggingHandle { NONE, START, END }

private data class PageSelectionGeometry(
    val rects: List<FloatRect>,
    val startHandle: Offset?,
    val endHandle: Offset?
)

private fun computePageSelectionGeometry(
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
            positions.isNotEmpty() -> positions.last()
            else -> item.rect.right
        }.coerceAtLeast(left + 2f)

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

private fun hitTestCodePoint(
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

/**
 * Dedicated UI renderer for immutable [PageFragmentResult] display lists.
 *
 * Key guarantees:
 * - Unified gesture handling on the horizontal paging container so child Canvas NEVER
 *   swallows tap events (fixes topbar / settings / TOC toggle in horizontal mode).
 * - Renders visual text selection highlights and draggable start/end handles.
 * - Reports dynamic [SelectionAnchor] bounds so the floating selection toolbar
 *   positions right above/below the selected text instead of staying fixed at center.
 * - Pre-records pages into [Picture] objects for smooth horizontal drag translation.
 */
@Composable
fun ReaderPageView(
    session: BookSession,
    isWide: Boolean,
    controlsVisible: Boolean = false,
    pendingTocClose: Boolean = false,
    onJumpCompleted: () -> Unit = {},
    modifier: Modifier = Modifier,
    onSelectionAnchorChanged: (SelectionAnchor?) -> Unit = {},
    onCenterTap: () -> Unit
) {
    val renderState by session.renderState.collectAsState()
    val prefs by session.preferences.collectAsState()
    val selection by session.selection.collectAsState()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val painter = remember { DisplayListPainter() }
    val bitmapCache = remember(session.bookId) {
        val maxBytes = (24 * 1024 * 1024)
        object : LruCache<String, Bitmap>(maxBytes) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount.coerceAtLeast(1)
        }
    }
    val pictureCache = remember(session.bookId) { LinkedHashMap<String, Picture>(8, 0.75f, true) }
    val latestControlsVisible by rememberUpdatedState(controlsVisible)
    val latestOnCenterTap by rememberUpdatedState(onCenterTap)
    val latestSelection by rememberUpdatedState(selection)
    val latestAnchorCallback by rememberUpdatedState(onSelectionAnchorChanged)
    val latestPendingTocClose by rememberUpdatedState(pendingTocClose)
    val latestOnJumpCompleted by rememberUpdatedState(onJumpCompleted)

    LaunchedEffect(selection) {
        if (selection == null) {
            latestAnchorCallback(null)
        }
    }

    suspend fun loadBitmap(entryPath: String, targetW: Int, targetH: Int): Bitmap? {
        bitmapCache.get(entryPath)?.let { return it }
        return withContext(Dispatchers.IO) {
            val bytes = session.readImageBytes(entryPath) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val reqW = targetW.coerceAtLeast(128)
            val reqH = targetH.coerceAtLeast(128)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= reqW && bounds.outHeight / (sample * 2) >= reqH) {
                sample *= 2
            }
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )?.also { bmp ->
                bitmapCache.put(entryPath, bmp)
            }
        }
    }

    fun collectImageRequests(fragment: PageFragmentResult): List<Triple<String, Int, Int>> {
        val reqs = mutableListOf<Triple<String, Int, Int>>()
        for (item in fragment.items) {
            when (item) {
                is DrawItem.ImageItem -> {
                    reqs += Triple(item.entryPath, item.rect.width.toInt(), item.rect.height.toInt())
                }
                is DrawItem.TextItem -> {
                    for (span in item.spans) {
                        val path = span.inlineImagePath ?: continue
                        val h = item.fontSizePx.toInt().coerceAtLeast(24)
                        val w = (h * (span.inlineImageAspect?.coerceIn(0.25f, 4f) ?: 1f)).toInt().coerceAtLeast(24)
                        reqs += Triple(path, w, h)
                    }
                }
                else -> Unit
            }
        }
        return reqs
    }

    LaunchedEffect(renderState.layoutRevision, prefs.fontKey, prefs.themeIndex) {
        pictureCache.clear()
    }

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val fullWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val fullHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val isDual = isWide && !prefs.isVerticalScroll && maxWidth >= 720.dp
        val hMarginDp = if (isDual) 36f else prefs.horizontalMarginDp
        val hMarginPx = hMarginDp * density.density
        val topMarginPx = prefs.topMarginDp * density.density
        val columnWidthDp = if (isDual) (maxWidth / 2f) else maxWidth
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
            val chunkTopInViewport = remember { mutableStateMapOf<Int, Float>() }
            val chunkLeftInViewport = remember { mutableStateMapOf<Int, Float>() }

            val pendingCmd = renderState.scrollCommand
            LaunchedEffect(pendingCmd?.seq, renderState.scrollChunks, renderState.layoutRevision) {
                val cmd = pendingCmd ?: return@LaunchedEffect
                val chunk = renderState.scrollChunks.getOrNull(cmd.chapterIndex) ?: return@LaunchedEffect
                if (chunk.fragment.items.isNotEmpty() || cmd.targetCharOffsetCp == 0) {
                    val offsetPx = if (cmd.targetCharOffsetCp > 0) {
                        chunk.fragment.findYForCharOffset(cmd.targetCharOffsetCp)
                    } else 0
                    listState.scrollToItem(cmd.chapterIndex, offsetPx)
                    session.consumeScrollCommand(cmd.seq)
                    if (latestPendingTocClose) {
                        latestOnJumpCompleted()
                    }
                }
            }

            LaunchedEffect(listState, renderState.scrollChunks.size) {
                if (renderState.scrollChunks.isEmpty()) return@LaunchedEffect
                snapshotFlow {
                    Triple(
                        listState.isScrollInProgress,
                        listState.firstVisibleItemIndex,
                        listState.firstVisibleItemScrollOffset
                    )
                }
                    .filter { (isUserScrolling, _, _) -> isUserScrolling }
                    .distinctUntilChanged()
                    .collect { (_, idx, offsetPx) ->
                        val chunk = renderState.scrollChunks.getOrNull(idx) ?: return@collect
                        session.onScrollOffsetChanged(chunk.chapterIndex, offsetPx)
                    }
            }

            // Recompute anchor whenever selection or scroll chunks update
            LaunchedEffect(selection, renderState.scrollChunks, chunkTopInViewport.size) {
                val sel = selection ?: run {
                    latestAnchorCallback(null)
                    return@LaunchedEffect
                }
                val chunk = renderState.scrollChunks.firstOrNull { it.chapterIndex == sel.chapterIndex } ?: return@LaunchedEffect
                val geom = computePageSelectionGeometry(chunk.fragment, sel)
                if (geom.rects.isNotEmpty()) {
                    val offsetX = chunkLeftInViewport[sel.chapterIndex] ?: ((fullWidthPx - innerContentWidthPx) / 2f)
                    val offsetY = (chunkTopInViewport[sel.chapterIndex] ?: 0f) + topMarginPx
                    val left = geom.rects.minOf { it.left } + offsetX
                    val right = geom.rects.maxOf { it.right } + offsetX
                    val top = geom.rects.minOf { it.top } + offsetY
                    val bottom = geom.rects.maxOf { it.bottom } + offsetY
                    latestAnchorCallback(SelectionAnchor(left, top, right, bottom, fullWidthPx, fullHeightPx))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                if (latestSelection != null) session.clearSelection()
                                else latestOnCenterTap()
                            }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp),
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
                    itemsIndexed(renderState.scrollChunks, key = { _, c -> c.chapterIndex }) { _, chunk ->
                        val latestChunk by rememberUpdatedState(chunk)
                        val loadedImages = remember(chunk.chapterIndex) {
                            mutableStateMapOf<String, Bitmap>().also { map ->
                                collectImageRequests(chunk.fragment).forEach { (path, _, _) ->
                                    bitmapCache.get(path)?.let { map[path] = it }
                                }
                            }
                        }
                        val selGeom = remember(chunk.fragment, selection) {
                            computePageSelectionGeometry(chunk.fragment, selection)
                        }
                        LaunchedEffect(chunk.chapterIndex, renderState.layoutRevision, chunk.fragment.items.size) {
                            collectImageRequests(chunk.fragment).forEach { (path, w, h) ->
                                loadBitmap(path, w, h)?.let { loadedImages[path] = it }
                            }
                        }
                        val hDp = with(density) { chunk.fragment.usedHeightPx.toDp() }.coerceAtLeast(64.dp)
                        val handleHitPx = with(density) { 28.dp.toPx() }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(hDp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInParent()
                                    chunkTopInViewport[chunk.chapterIndex] = pos.y
                                    chunkLeftInViewport[chunk.chapterIndex] = (fullWidthPx - coords.size.width) / 2f
                                }
                                .pointerInput(chunk.chapterIndex, renderState.layoutRevision, prefs.fontSizeSp, prefs.lineHeightMultiplier) {
                                    detectTapGestures(
                                        onTap = {
                                            if (latestSelection != null) session.clearSelection()
                                            else latestOnCenterTap()
                                        },
                                        onLongPress = { offset ->
                                            if (!latestControlsVisible) {
                                                session.onLongPress(latestChunk.fragment, offset.x, offset.y)
                                            }
                                        }
                                    )
                                }
                                .pointerInput(chunk.chapterIndex, selection?.chapterIndex) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val curSel = latestSelection ?: return@awaitEachGesture
                                        if (curSel.chapterIndex != latestChunk.chapterIndex) return@awaitEachGesture
                                        val geom = computePageSelectionGeometry(latestChunk.fragment, curSel)
                                        val dStart = geom.startHandle?.let { hypot(down.position.x - it.x, down.position.y - it.y) } ?: Float.MAX_VALUE
                                        val dEnd = geom.endHandle?.let { hypot(down.position.x - it.x, down.position.y - it.y) } ?: Float.MAX_VALUE
                                        val handle = when {
                                            dStart <= handleHitPx && dStart <= dEnd -> DraggingHandle.START
                                            dEnd <= handleHitPx -> DraggingHandle.END
                                            else -> DraggingHandle.NONE
                                        }
                                        if (handle == DraggingHandle.NONE) return@awaitEachGesture
                                        down.consume()
                                        drag(down.id) { change ->
                                            change.consume()
                                            val hit = hitTestCodePoint(latestChunk.fragment, change.position.x, change.position.y)
                                            if (hit != null) {
                                                val s = latestSelection ?: return@drag
                                                if (handle == DraggingHandle.START) {
                                                    session.updateSelection(s.chapterIndex, hit.second, s.endOffsetCp)
                                                } else {
                                                    session.updateSelection(s.chapterIndex, s.startOffsetCp, hit.second)
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            drawIntoCanvas { canvas ->
                                painter.drawSelectionHighlights(
                                    canvas = canvas.nativeCanvas,
                                    rects = selGeom.rects,
                                    isDarkTheme = prefs.themeIndex == 3
                                )
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = latestChunk.fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath
                                )
                                painter.drawSelectionHandles(
                                    canvas = canvas.nativeCanvas,
                                    startHandle = selGeom.startHandle,
                                    endHandle = selGeom.endHandle,
                                    density = density.density,
                                    isDarkTheme = prefs.themeIndex == 3
                                )
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        } else {
            val dragOffsetX = remember { Animatable(0f) }
            val edgeReservePx = with(density) { 16.dp.toPx() }
            val handleHitPx = with(density) { 30.dp.toPx() }
            val visiblePages = renderState.visiblePages
            val prevPages = renderState.prevPages
            val nextPages = renderState.nextPages
            val latestVisiblePages by rememberUpdatedState(visiblePages)
            val latestPrevPages by rememberUpdatedState(prevPages)
            val latestNextPages by rememberUpdatedState(nextPages)

            // Track Canvas origin per page column so tap/longPress/handles align perfectly
            val pageOrigins = remember { mutableStateMapOf<Int, Offset>() }

            // Compute selection geometry across visible pages and publish anchor bounds
            val visibleGeoms = remember(visiblePages, selection) {
                visiblePages.map { computePageSelectionGeometry(it, selection) }
            }
            val latestVisibleGeoms by rememberUpdatedState(visibleGeoms)

            LaunchedEffect(visibleGeoms, pageOrigins.size, selection) {
                val sel = selection ?: run {
                    latestAnchorCallback(null)
                    return@LaunchedEffect
                }
                var minL = Float.MAX_VALUE
                var minT = Float.MAX_VALUE
                var maxR = Float.MIN_VALUE
                var maxB = Float.MIN_VALUE
                var found = false
                visibleGeoms.forEachIndexed { idx, geom ->
                    if (geom.rects.isNotEmpty()) {
                        val origin = pageOrigins[idx] ?: Offset(
                            x = if (isDual) {
                                val slotW = fullWidthPx / 2f
                                val colW = outerColumnWidthDp * density.density
                                idx * slotW + (slotW - colW) / 2f + hMarginPx
                            } else {
                                val colW = outerColumnWidthDp * density.density
                                (fullWidthPx - colW) / 2f + hMarginPx
                            },
                            y = topMarginPx
                        )
                        geom.rects.forEach { r ->
                            minL = minOf(minL, r.left + origin.x)
                            minT = minOf(minT, r.top + origin.y)
                            maxR = maxOf(maxR, r.right + origin.x)
                            maxB = maxOf(maxB, r.bottom + origin.y)
                            found = true
                        }
                    }
                }
                if (found) {
                    latestAnchorCallback(
                        SelectionAnchor(minL, minT, maxR, maxB, fullWidthPx, fullHeightPx)
                    )
                } else if (sel.text.isBlank()) {
                    latestAnchorCallback(null)
                }
            }

            // Reset drag offset when page changes (aligned with new page composition)
            LaunchedEffect(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision) {
                dragOffsetX.snapTo(0f)
                if (latestPendingTocClose && visiblePages.isNotEmpty()) {
                    latestOnJumpCompleted()
                }
            }

            // Preload adjacent pages' images into the session LRU cache
            LaunchedEffect(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, prevPages.size, nextPages.size) {
                (prevPages + nextPages).forEach { frag ->
                    collectImageRequests(frag).forEach { (path, w, h) ->
                        loadBitmap(path, w, h)
                    }
                }
            }

            // Helper to map a box-local pointer offset to the hit (pageIdx, fragment, canvasLocalX, canvasLocalY)
            fun mapOffsetToPage(offset: Offset): Triple<Int, PageFragmentResult, Offset>? {
                val pages = latestVisiblePages
                if (pages.isEmpty()) return null
                val slotW = fullWidthPx / pages.size
                val idx = (offset.x / slotW).toInt().coerceIn(0, pages.lastIndex)
                val origin = pageOrigins[idx] ?: Offset(
                    x = idx * slotW + (slotW - outerColumnWidthDp * density.density) / 2f + hMarginPx,
                    y = topMarginPx
                )
                return Triple(idx, pages[idx], Offset(offset.x - origin.x, offset.y - origin.y))
            }

            var isDraggingHandle by remember { mutableStateOf(false) }

            // Single unified gesture container — NO competing child detectTapGestures!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // 1. Handle dragging has priority when touching start/end selection handles
                    .pointerInput(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, isDual) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val curSel = latestSelection ?: return@awaitEachGesture
                            val mapped = mapOffsetToPage(down.position) ?: return@awaitEachGesture
                            val (pageIdx, _, localDown) = mapped
                            val geom = latestVisibleGeoms.getOrNull(pageIdx) ?: return@awaitEachGesture
                            val dStart = geom.startHandle?.let { hypot(localDown.x - it.x, localDown.y - it.y) } ?: Float.MAX_VALUE
                            val dEnd = geom.endHandle?.let { hypot(localDown.x - it.x, localDown.y - it.y) } ?: Float.MAX_VALUE
                            val handle = when {
                                dStart <= handleHitPx && dStart <= dEnd -> DraggingHandle.START
                                dEnd <= handleHitPx -> DraggingHandle.END
                                else -> DraggingHandle.NONE
                            }
                            if (handle == DraggingHandle.NONE) return@awaitEachGesture
                            isDraggingHandle = true
                            down.consume()
                            try {
                                drag(down.id) { change ->
                                    change.consume()
                                    val curMapped = mapOffsetToPage(change.position) ?: return@drag
                                    val hit = hitTestCodePoint(curMapped.second, curMapped.third.x, curMapped.third.y)
                                    if (hit != null) {
                                        val s = latestSelection ?: return@drag
                                        if (handle == DraggingHandle.START) {
                                            session.updateSelection(curSel.chapterIndex, hit.second, s.endOffsetCp)
                                        } else {
                                            session.updateSelection(curSel.chapterIndex, s.startOffsetCp, hit.second)
                                        }
                                    }
                                }
                            } finally {
                                isDraggingHandle = false
                            }
                        }
                    }
                    // 2. Unified tap + longPress (fixes horizontal paging tap swallowing!)
                    .pointerInput(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, isDual) {
                        detectTapGestures(
                            onTap = { offset ->
                                if (latestSelection != null) {
                                    session.clearSelection()
                                    return@detectTapGestures
                                }
                                if (latestControlsVisible) {
                                    latestOnCenterTap()
                                    return@detectTapGestures
                                }
                                if (offset.x < edgeReservePx) return@detectTapGestures
                                val ratio = if (size.width > 0) offset.x / size.width.toFloat() else 0.5f
                                when {
                                    ratio < 0.30f -> session.previousPage()
                                    ratio > 0.70f -> session.nextPage()
                                    else -> latestOnCenterTap()
                                }
                            },
                            onLongPress = { offset ->
                                if (latestControlsVisible) return@detectTapGestures
                                val mapped = mapOffsetToPage(offset) ?: return@detectTapGestures
                                session.onLongPress(mapped.second, mapped.third.x, mapped.third.y)
                            }
                        )
                    }
                    // 3. Horizontal page drag
                    .pointerInput(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, isDual) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (isDraggingHandle || latestControlsVisible || latestSelection != null) {
                                    scope.launch { dragOffsetX.animateTo(0f, YueduMotion.emphasized(180)) }
                                    return@detectHorizontalDragGestures
                                }
                                val threshold = fullWidthPx * 0.16f
                                val currentOffset = dragOffsetX.value
                                when {
                                    currentOffset < -threshold && latestNextPages.isNotEmpty() -> {
                                        scope.launch {
                                            dragOffsetX.animateTo(-fullWidthPx, YueduMotion.emphasized(200))
                                            session.nextPage()
                                        }
                                    }
                                    currentOffset > threshold && latestPrevPages.isNotEmpty() -> {
                                        scope.launch {
                                            dragOffsetX.animateTo(fullWidthPx, YueduMotion.emphasized(200))
                                            session.previousPage()
                                        }
                                    }
                                    else -> {
                                        scope.launch { dragOffsetX.animateTo(0f, YueduMotion.emphasized(200)) }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { dragOffsetX.animateTo(0f, YueduMotion.emphasized(180)) }
                            },
                            onHorizontalDrag = { _, amount ->
                                if (isDraggingHandle || latestControlsVisible || latestSelection != null) {
                                    return@detectHorizontalDragGestures
                                }
                                val target = (dragOffsetX.value + amount).coerceIn(-fullWidthPx, fullWidthPx)
                                val clamped = when {
                                    target > 0f && latestPrevPages.isEmpty() -> target * 0.15f
                                    target < 0f && latestNextPages.isEmpty() -> target * 0.15f
                                    else -> target
                                }
                                scope.launch { dragOffsetX.snapTo(clamped) }
                            }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp)
            ) {
                val tx = dragOffsetX.value

                if (tx > 0f && prevPages.isNotEmpty()) {
                    PageSpreadRow(
                        pages = prevPages,
                        pageKeyPrefix = "prev-${renderState.chapterIndex}-${renderState.currentPage}",
                        outerColumnWidthDp = outerColumnWidthDp,
                        hMarginDp = hMarginDp,
                        topMarginPx = topMarginPx,
                        layoutRevision = renderState.layoutRevision,
                        prefs = prefs,
                        selection = null,
                        painter = painter,
                        pictureCache = pictureCache,
                        bitmapCache = bitmapCache,
                        collectImageRequests = ::collectImageRequests,
                        loadBitmap = ::loadBitmap,
                        onCanvasPositioned = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationX = tx - fullWidthPx }
                    )
                }

                PageSpreadRow(
                    pages = visiblePages,
                    pageKeyPrefix = "cur-${renderState.chapterIndex}-${renderState.currentPage}",
                    outerColumnWidthDp = outerColumnWidthDp,
                    hMarginDp = hMarginDp,
                    topMarginPx = topMarginPx,
                    layoutRevision = renderState.layoutRevision,
                    prefs = prefs,
                    selection = selection,
                    painter = painter,
                    pictureCache = pictureCache,
                    bitmapCache = bitmapCache,
                    collectImageRequests = ::collectImageRequests,
                    loadBitmap = ::loadBitmap,
                    onCanvasPositioned = { idx, origin ->
                        pageOrigins[idx] = origin
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = tx }
                )

                if (tx < 0f && nextPages.isNotEmpty()) {
                    PageSpreadRow(
                        pages = nextPages,
                        pageKeyPrefix = "next-${renderState.chapterIndex}-${renderState.currentPage}",
                        outerColumnWidthDp = outerColumnWidthDp,
                        hMarginDp = hMarginDp,
                        topMarginPx = topMarginPx,
                        layoutRevision = renderState.layoutRevision,
                        prefs = prefs,
                        selection = null,
                        painter = painter,
                        pictureCache = pictureCache,
                        bitmapCache = bitmapCache,
                        collectImageRequests = ::collectImageRequests,
                        loadBitmap = ::loadBitmap,
                        onCanvasPositioned = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationX = tx + fullWidthPx }
                    )
                }
            }
        }
    }
}

@Composable
private fun PageSpreadRow(
    pages: List<PageFragmentResult>,
    pageKeyPrefix: String,
    outerColumnWidthDp: Float,
    hMarginDp: Float,
    topMarginPx: Float,
    layoutRevision: Int,
    prefs: ReaderPreferences,
    selection: TextSelection?,
    painter: DisplayListPainter,
    pictureCache: LinkedHashMap<String, Picture>,
    bitmapCache: LruCache<String, Bitmap>,
    collectImageRequests: (PageFragmentResult) -> List<Triple<String, Int, Int>>,
    loadBitmap: suspend (String, Int, Int) -> Bitmap?,
    onCanvasPositioned: ((Int, Offset) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        pages.forEachIndexed { idx, fragment ->
            val fragmentKey = "${fragment.startCharOffset}-${fragment.endCharOffset}-${fragment.items.size}-${fragment.usedHeightPx.toInt()}-$layoutRevision-${prefs.fontKey}-${prefs.fontSizeSp}-${prefs.lineHeightMultiplier}-${prefs.themeIndex}"
            val pageKey = "$pageKeyPrefix-$idx-$fragmentKey"
            val latestFragment by rememberUpdatedState(fragment)
            val loadedImages = remember(fragmentKey) {
                mutableStateMapOf<String, Bitmap>().also { map ->
                    collectImageRequests(fragment).forEach { (path, _, _) ->
                        bitmapCache.get(path)?.let { map[path] = it }
                    }
                }
            }
            val imagesVersion = remember(fragmentKey) { mutableIntStateOf(0) }
            val selGeom = remember(fragment, selection) {
                computePageSelectionGeometry(fragment, selection)
            }

            LaunchedEffect(fragmentKey) {
                collectImageRequests(fragment).forEach { (path, w, h) ->
                    if (!loadedImages.containsKey(path)) {
                        loadBitmap(path, w, h)?.let {
                            loadedImages[path] = it
                            imagesVersion.intValue++
                        }
                    }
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
                        .onGloballyPositioned { coords ->
                            if (onCanvasPositioned != null) {
                                val pos = coords.positionInParent()
                                val slotX = idx * (coords.parentCoordinates?.size?.width ?: coords.size.width)
                                val canvasX = slotX + pos.x
                                onCanvasPositioned(idx, Offset(canvasX, topMarginPx + pos.y))
                            }
                        }
                ) {
                    val picKey = "$fragmentKey-img${loadedImages.size}-v${imagesVersion.intValue}-${size.width.toInt()}x${size.height.toInt()}"
                    val picture = pictureCache[picKey] ?: run {
                        val p = Picture()
                        val recCanvas = p.beginRecording(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                        painter.drawFragment(
                            canvas = recCanvas,
                            fragment = latestFragment,
                            images = loadedImages,
                            fontKey = prefs.fontKey,
                            fontFilePath = prefs.fontFilePath
                        )
                        p.endRecording()
                        if (pictureCache.size > 12) pictureCache.keys.firstOrNull()?.let(pictureCache::remove)
                        pictureCache[picKey] = p
                        p
                    }
                    drawIntoCanvas { canvas ->
                        // Draw selection highlight behind recorded page text, then crisp handles on top
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHighlights(
                                canvas = canvas.nativeCanvas,
                                rects = selGeom.rects,
                                isDarkTheme = prefs.themeIndex == 3
                            )
                        }
                        canvas.nativeCanvas.drawPicture(picture)
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHandles(
                                canvas = canvas.nativeCanvas,
                                startHandle = selGeom.startHandle,
                                endHandle = selGeom.endHandle,
                                density = density.density,
                                isDarkTheme = prefs.themeIndex == 3
                            )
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
    private val handlePath = Path()
    private val tempRect = RectF()
    private val LINK_BLUE = 0xFF0B57D0.toInt()
    private val LINK_BLUE_DARK = 0xFFA8C7FA.toInt()

    fun drawSelectionHighlights(
        canvas: android.graphics.Canvas,
        rects: List<FloatRect>,
        isDarkTheme: Boolean
    ) {
        if (rects.isEmpty()) return
        shapePaint.color = if (isDarkTheme) 0x52A8C7FA.toInt() else 0x3D0B57D0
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
        isDarkTheme: Boolean
    ) {
        val color = if (isDarkTheme) LINK_BLUE_DARK else LINK_BLUE
        val radius = 7.5f * density
        val strokeW = 2f * density
        shapePaint.color = color
        shapePaint.style = Paint.Style.FILL

        startHandle?.let { p ->
            // Vertical caret bar
            shapePaint.strokeWidth = strokeW
            canvas.drawLine(p.x, p.y - 22f * density, p.x, p.y, shapePaint)
            // Teardrop bulb pointing up-right at bottom-left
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
                    if (item.borderStyle == BorderStyle.NONE) continue
                    shapePaint.color = item.colorArgb.toInt()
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
                    } else if (item.rect.width > 12f && item.rect.height > 12f) {
                        tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                        shapePaint.color = 0x1A808080
                        shapePaint.style = Paint.Style.FILL
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.color = 0x66808080
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = 1.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.style = Paint.Style.FILL
                        val label = item.alt.ifBlank { "图片" }
                        val phPaint = paintFor(
                            fontKey, fontFilePath,
                            fontSizePx = (item.rect.height * 0.16f).coerceIn(18f, 34f),
                            bold = false, italic = false, monospace = false,
                            colorInt = 0xFF757575.toInt(),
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
                is DrawItem.TextItem -> drawTextItem(canvas, item, images, fontKey, fontFilePath)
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
        val textTransform: String? = null
    )

    private fun resolveStyleAt(
        item: DrawItem.TextItem,
        index: Int,
        isDarkText: Boolean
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
                if (s.fontScale != 1f && s.fontScale > 0f) fontScale *= s.fontScale
                if (s.letterSpacingEm != 0f) letterSpacingEm = s.letterSpacingEm
                if (s.smallCaps) smallCaps = true
                if (s.textTransform != null) textTransform = s.textTransform
            }
        }
        val colorInt = overrideColor?.toInt()
            ?: if (isLink) (if (isDarkText) LINK_BLUE_DARK else LINK_BLUE) else item.colorArgb.toInt()
        return ResolvedCharStyle(
            bold = bold,
            italic = italic,
            mono = mono,
            underline = underline || isLink,
            strikethrough = strikethrough,
            isSup = isSup,
            isSub = isSub,
            colorInt = colorInt,
            fontScale = fontScale.coerceIn(0.5f, 2.5f),
            backgroundArgb = bgArgb,
            letterSpacingEm = letterSpacingEm,
            smallCaps = smallCaps,
            textTransform = textTransform
        )
    }

    private fun drawTextItem(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?
    ) {
        val text = item.text
        if (text.isEmpty()) return
        val hasSpans = item.spans.isNotEmpty()
        val hasPositions = item.charPositions.size >= text.length
        val isDarkText = isLightColor(item.colorArgb.toInt())

        if (!hasSpans && !item.isJustified) {
            val effectiveSize = if (item.smallCaps) item.fontSizePx * 0.88f else item.fontSizePx
            val displayText = applyTextTransform(text, item.textTransform, item.smallCaps)
            val paint = paintFor(
                fontKey, fontFilePath, effectiveSize, item.bold, item.italic,
                item.monospace, item.colorArgb.toInt(), item.underline, item.strikethrough,
                letterSpacingPx = item.letterSpacingPx
            )
            canvas.drawText(displayText, item.x, item.baseline, paint)
            return
        }

        if (!item.isJustified) {
            var runStart = 0
            while (runStart < text.length) {
                val style = resolveStyleAt(item, runStart, isDarkText)
                var runEnd = runStart + Character.charCount(text.codePointAt(runStart))
                while (runEnd < text.length) {
                    val nextStyle = resolveStyleAt(item, runEnd, isDarkText)
                    if (nextStyle != style) break
                    runEnd += Character.charCount(text.codePointAt(runEnd))
                }
                val sizePx = item.fontSizePx * style.fontScale * (if (style.isSup || style.isSub) 0.72f else 1f)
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
                style.backgroundArgb?.let { bg ->
                    val runWidth = if (hasPositions && runEnd < text.length) {
                        (item.charPositions[runEnd] - x).coerceAtLeast(paint.measureText(text, runStart, runEnd))
                    } else {
                        paint.measureText(text, runStart, runEnd)
                    }
                    shapePaint.color = bg.toInt()
                    shapePaint.style = Paint.Style.FILL
                    val top = baseline - sizePx * 0.92f
                    val bottom = baseline + sizePx * 0.24f
                    tempRect.set(x, top, x + runWidth, bottom)
                    canvas.drawRoundRect(tempRect, 4f, 4f, shapePaint)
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
                                val drawH = sizePx * 1.1f
                                val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f } ?: (bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
                                val drawW = drawH * aspect.coerceIn(0.25f, 4f)
                                tempRect.set(cx, baseline - drawH * 0.85f, cx + drawW, baseline + drawH * 0.15f)
                                canvas.drawBitmap(bmp, null, tempRect, null)
                            }
                        } else {
                            canvas.drawText(text, ci, ci + cc, cx, baseline, paint)
                        }
                        ci += cc
                    }
                } else {
                    val transformed = applyTextTransform(runText, style.textTransform, style.smallCaps)
                    canvas.drawText(transformed, x, baseline, paint)
                }
                runStart = runEnd
            }
            return
        }

        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val end = (i + charCount).coerceAtMost(text.length)

            val style = if (hasSpans) resolveStyleAt(item, i, isDarkText)
            else ResolvedCharStyle(item.bold, item.italic, item.monospace, item.underline, item.strikethrough, false, false, item.colorArgb.toInt())

            val sizePx = item.fontSizePx * style.fontScale * (if (style.isSup || style.isSub) 0.72f else 1f)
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
            style.backgroundArgb?.let { bg ->
                val glyphW = paint.measureText(text, i, end)
                shapePaint.color = bg.toInt()
                shapePaint.style = Paint.Style.FILL
                tempRect.set(x, baseline - sizePx * 0.92f, x + glyphW, baseline + sizePx * 0.24f)
                canvas.drawRect(tempRect, shapePaint)
            }
            if (cp == 0xFFFC) {
                val imgSpan = item.spans.firstOrNull { i in it.start until it.end && it.inlineImagePath != null }
                val bmp = imgSpan?.inlineImagePath?.let { images[it] }
                if (bmp != null) {
                    val drawH = sizePx * 1.1f
                    val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f } ?: (bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
                    val drawW = drawH * aspect.coerceIn(0.25f, 4f)
                    tempRect.set(x, baseline - drawH * 0.85f, x + drawW, baseline + drawH * 0.15f)
                    canvas.drawBitmap(bmp, null, tempRect, null)
                }
            } else {
                val glyph = applyTextTransform(text.substring(i, end), style.textTransform, style.smallCaps)
                canvas.drawText(glyph, x, baseline, paint)
            }
            i = end
        }
    }

    private fun applyTextTransform(text: String, transform: String?, smallCaps: Boolean): String = when {
        smallCaps || transform == "uppercase" -> text.uppercase()
        transform == "lowercase" -> text.lowercase()
        transform == "capitalize" -> text.replace(Regex("(?<=^|[\\s\\p{Punct}])[a-z]")) { it.value.uppercase() }
        else -> text
    }

    private fun isLightColor(argb: Int): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (0.299 * r + 0.587 * g + 0.114 * b) > 150
    }
}
