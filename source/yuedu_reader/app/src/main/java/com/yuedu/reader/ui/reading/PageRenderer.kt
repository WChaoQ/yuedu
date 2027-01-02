package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Picture
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.PageKey
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.engine.ReaderPreferences
import com.yuedu.reader.engine.TextSelection
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext

private data class PagerSlot(
    val pageKey: PageKey,
    val pages: List<PageFragmentResult>,
    val isCurrent: Boolean,
    val isPrev: Boolean,
    val isNext: Boolean
)

/**
 * Dedicated UI renderer for immutable [PageFragmentResult] display lists.
 *
 * Key architecture guarantees:
 * - Horizontal paging uses [HorizontalPager] keyed by stable [PageKey] so drag offset stays
 *   inside the layout/draw phase without manual `snapTo(0f)` flicker.
 * - `Picture` page cache is keyed by `(PageKey, themeId, width, height, imgVersion)` — never by
 *   content-length string without chapter index.
 * - Vertical scroll renders ~1-screen-high slices inside [LazyColumn] and reports
 *   `(sliceIndex, offsetPx)` only on scroll stop or throttled at >=250ms.
 * - All colors resolve dynamically via [ReaderPalette]; changing theme clears only the
 *   `Picture` cache without re-paginating or clearing layout caches.
 */
@Composable
fun ReaderPageView(
    session: BookSession,
    palette: ReaderPalette = ReaderPalette.LIGHT,
    controlsVisible: Boolean = false,
    modifier: Modifier = Modifier,
    onSelectionAnchorChanged: (SelectionAnchor?) -> Unit = {},
    onFootnoteTap: (href: String, chapterIndex: Int, label: String) -> Unit = { _, _, _ -> },
    onCenterTap: () -> Unit
) {
    val renderState by session.renderState.collectAsState()
    val prefs by session.preferences.collectAsState()
    val selection by session.selection.collectAsState()
    val density = LocalDensity.current
    val painter = remember { DisplayListPainter() }
    var tableScrollRevision by remember { mutableIntStateOf(0) }
    val bitmapCache = remember(session.bookId) {
        val maxBytes = (24 * 1024 * 1024)
        object : LruCache<String, Bitmap>(maxBytes) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount.coerceAtLeast(1)
        }
    }
    val pictureCache = remember(session.bookId) { LinkedHashMap<String, Picture>(12, 0.75f, true) }
    val latestControlsVisible by rememberUpdatedState(controlsVisible)
    val latestOnCenterTap by rememberUpdatedState(onCenterTap)
    val latestOnFootnoteTap by rememberUpdatedState(onFootnoteTap)
    val latestSelection by rememberUpdatedState(selection)
    val latestAnchorCallback by rememberUpdatedState(onSelectionAnchorChanged)
    val latestPalette by rememberUpdatedState(palette)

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

    // Theme changes only clear recorded Pictures; pagination/layoutRevision stays intact!
    LaunchedEffect(renderState.layoutRevision, prefs.fontKey, palette.id) {
        pictureCache.clear()
    }

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val fullWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val fullHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val isDual = !prefs.isVerticalScroll && maxWidth >= 720.dp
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
            val listState = rememberLazyListState()
            val chunkTopInViewport = remember { mutableStateMapOf<String, Float>() }
            val chunkLeftInViewport = remember { mutableStateMapOf<String, Float>() }

            val pendingCmd = renderState.scrollCommand
            LaunchedEffect(pendingCmd?.seq, renderState.scrollChunks, renderState.layoutRevision) {
                val cmd = pendingCmd ?: return@LaunchedEffect
                val targetIndex = renderState.scrollChunks.indexOfFirst {
                    it.chapterIndex == cmd.chapterIndex && it.sliceIndex == cmd.targetSliceIndex
                }.takeIf { it >= 0 }
                    ?: renderState.scrollChunks.indexOfFirst { it.chapterIndex == cmd.chapterIndex }
                if (targetIndex < 0) return@LaunchedEffect
                val chunk = renderState.scrollChunks[targetIndex]
                if (chunk.fragment.items.isNotEmpty() || cmd.targetCharOffsetCp == 0) {
                    val contentOffsetPx = if (cmd.targetCharOffsetCp > 0) {
                        chunk.fragment.findYForCharOffset(cmd.targetCharOffsetCp)
                    } else 0
                    val chapterGapPx = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) {
                        with(density) { 24.dp.roundToPx() }
                    } else 0
                    listState.scrollToItem(
                        targetIndex,
                        if (cmd.targetCharOffsetCp > 0) contentOffsetPx + chapterGapPx else 0
                    )
                    session.consumeScrollCommand(cmd.seq)
                }
            }

            // Record only (sliceIndex, offsetPx); report to session on scroll stop or throttled >=250ms
            LaunchedEffect(listState, renderState.scrollChunks) {
                if (renderState.scrollChunks.isEmpty()) return@LaunchedEffect
                var lastEmitMs = 0L
                snapshotFlow {
                    Triple(
                        listState.isScrollInProgress,
                        listState.firstVisibleItemIndex,
                        listState.firstVisibleItemScrollOffset
                    )
                }
                    .distinctUntilChanged()
                    .collect { (isScrolling, idx, offsetPx) ->
                        val now = System.currentTimeMillis()
                        if (!isScrolling || (now - lastEmitMs >= 250L)) {
                            val chunk = renderState.scrollChunks.getOrNull(idx) ?: return@collect
                            lastEmitMs = now
                            val chapterGapPx = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) {
                                with(density) { 24.dp.roundToPx() }
                            } else 0
                            session.onVisibleSlice(
                                chunk.chapterIndex,
                                chunk.sliceIndex,
                                (offsetPx - chapterGapPx).coerceAtLeast(0)
                            )
                        }
                    }
            }

            // Recompute selection anchor when selection or slices update
            LaunchedEffect(selection, renderState.scrollChunks, chunkTopInViewport.size) {
                val sel = selection ?: run {
                    latestAnchorCallback(null)
                    return@LaunchedEffect
                }
                val chunk = renderState.scrollChunks.firstOrNull {
                    it.chapterIndex == sel.chapterIndex &&
                        sel.startOffsetCp < it.fragment.endCharOffset &&
                        sel.endOffsetCp >= it.fragment.startCharOffset
                } ?: return@LaunchedEffect
                val geom = computePageSelectionGeometry(chunk.fragment, sel)
                if (geom.rects.isNotEmpty()) {
                    val offsetX = chunkLeftInViewport[chunk.key] ?: ((fullWidthPx - innerContentWidthPx) / 2f)
                    val offsetY = (chunkTopInViewport[chunk.key] ?: 0f) + topMarginPx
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
                    userScrollEnabled = isReaderUserScrollEnabled(
                        hasSelection = selection != null,
                        controlsVisible = controlsVisible
                    ),
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = outerColumnWidthDp.dp)
                        .fillMaxWidth()
                        .padding(horizontal = hMarginDp.dp)
                ) {
                    itemsIndexed(renderState.scrollChunks, key = { _, c -> c.key }) { _, chunk ->
                        val latestChunk by rememberUpdatedState(chunk)
                        val loadedImages = remember(chunk.key) {
                            mutableStateMapOf<String, Bitmap>().also { map ->
                                collectImageRequests(chunk.fragment).forEach { (path, _, _) ->
                                    bitmapCache.get(path)?.let { map[path] = it }
                                }
                            }
                        }
                        val selGeom = remember(chunk.fragment, selection) {
                            computePageSelectionGeometry(chunk.fragment, selection)
                        }
                        LaunchedEffect(chunk.key, renderState.layoutRevision, chunk.fragment.items.size) {
                            collectImageRequests(chunk.fragment).forEach { (path, w, h) ->
                                loadBitmap(path, w, h)?.let { loadedImages[path] = it }
                            }
                        }
                        val hDp = with(density) { chunk.fragment.usedHeightPx.toDp() }.coerceAtLeast(16.dp)
                        val chapterGap = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) 24.dp else 0.dp
                        val handleHitPx = with(density) { 28.dp.toPx() }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer()
                                .padding(top = chapterGap)
                                .height(hDp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInParent()
                                    chunkTopInViewport[chunk.key] = pos.y
                                    chunkLeftInViewport[chunk.key] = (fullWidthPx - coords.size.width) / 2f
                                }
                                .pointerInput(chunk.key, renderState.layoutRevision) {
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { change, dragAmount ->
                                            if (painter.scrollTableAt(latestChunk.fragment, change.position.x, change.position.y, dragAmount)) {
                                                tableScrollRevision++
                                                change.consume()
                                            }
                                        }
                                    )
                                }
                                .pointerInput(chunk.key, renderState.layoutRevision) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            if (latestSelection != null) {
                                                session.clearSelection()
                                            } else {
                                                val link = findLinkAt(latestChunk.fragment, offset.x, offset.y)
                                                if (link != null) session.openLink(link.first, link.second)
                                                else latestOnCenterTap()
                                            }
                                        },
                                        onLongPress = { offset ->
                                            if (!latestControlsVisible) {
                                                session.onLongPress(latestChunk.fragment, offset.x, offset.y)
                                            }
                                        }
                                    )
                                }
                                .pointerInput(chunk.key, selection?.chapterIndex) {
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
                            val observedTableScrollRevision = tableScrollRevision
                            drawIntoCanvas { canvas ->
                                if (observedTableScrollRevision < 0) return@drawIntoCanvas
                                painter.drawSelectionHighlights(
                                    canvas = canvas.nativeCanvas,
                                    rects = selGeom.rects,
                                    palette = latestPalette
                                )
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = latestChunk.fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath,
                                    palette = latestPalette
                                )
                                painter.drawSelectionHandles(
                                    canvas = canvas.nativeCanvas,
                                    startHandle = selGeom.startHandle,
                                    endHandle = selGeom.endHandle,
                                    density = density.density,
                                    palette = latestPalette
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val edgeReservePx = with(density) { 16.dp.toPx() }
            val handleHitPx = with(density) { 30.dp.toPx() }
            val visiblePages = renderState.visiblePages
            val prevPages = renderState.prevPages
            val nextPages = renderState.nextPages
            val latestVisiblePages by rememberUpdatedState(visiblePages)

            // Build pager slots keyed by stable PageKey (chapterIndex, pageIndex, layoutRevision).
            val slots = remember(
                renderState.chapterIndex,
                renderState.currentPage,
                renderState.layoutRevision,
                prevPages,
                visiblePages,
                nextPages
            ) {
                buildList {
                    if (prevPages.isNotEmpty()) {
                        add(
                            PagerSlot(
                                pageKey = PageKey(renderState.prevChapterIndex, renderState.prevPageIndex, renderState.layoutRevision),
                                pages = prevPages,
                                isCurrent = false,
                                isPrev = true,
                                isNext = false
                            )
                        )
                    }
                    add(
                        PagerSlot(
                            pageKey = PageKey(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision),
                            pages = visiblePages,
                            isCurrent = true,
                            isPrev = false,
                            isNext = false
                        )
                    )
                    if (nextPages.isNotEmpty()) {
                        add(
                            PagerSlot(
                                pageKey = PageKey(renderState.nextChapterIndex, renderState.nextPageIndex, renderState.layoutRevision),
                                pages = nextPages,
                                isCurrent = false,
                                isPrev = false,
                                isNext = true
                            )
                        )
                    }
                }
            }
            val currentSlotIdx = slots.indexOfFirst { it.isCurrent }.coerceAtLeast(0)
            val pagerState = rememberPagerState(
                initialPage = currentSlotIdx,
                pageCount = { slots.size.coerceAtLeast(1) }
            )

            // Re-center pager atomically whenever the session updates the active page.
            LaunchedEffect(currentSlotIdx, slots.size, renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision) {
                if (pagerState.currentPage != currentSlotIdx) {
                    pagerState.scrollToPage(currentSlotIdx)
                }
            }

            // Trigger session page turn once pager settles on a neighbor slot.
            // Keyed only on pagerState with rememberUpdatedState(slots) + drop(1) so slot
            // updates never re-emit the previous settledPage and trigger a double page turn.
            val latestSlots by rememberUpdatedState(slots)
            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .drop(1)
                    .collect { settled ->
                        val slot = latestSlots.getOrNull(settled) ?: return@collect
                        when {
                            slot.isPrev -> session.previousPage()
                            slot.isNext -> session.nextPage()
                        }
                    }
            }

            val pageOrigins = remember { mutableStateMapOf<Int, Offset>() }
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
                    latestAnchorCallback(SelectionAnchor(minL, minT, maxR, maxB, fullWidthPx, fullHeightPx))
                } else if (sel.text.isBlank()) {
                    latestAnchorCallback(null)
                }
            }

            // Preload adjacent pages' images into LRU cache.
            LaunchedEffect(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, prevPages.size, nextPages.size) {
                (prevPages + nextPages).forEach { frag ->
                    collectImageRequests(frag).forEach { (path, w, h) ->
                        loadBitmap(path, w, h)
                    }
                }
            }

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

            Box(
                modifier = Modifier
                    .fillMaxSize()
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
                                val tappedFootnote = mapOffsetToPage(offset)?.let { (_, frag, localPos) ->
                                    findFootnoteAt(frag, localPos.x, localPos.y)
                                }
                                if (tappedFootnote != null) {
                                    latestOnFootnoteTap(tappedFootnote.first, tappedFootnote.second, tappedFootnote.third)
                                    return@detectTapGestures
                                }
                                val tappedLink = mapOffsetToPage(offset)?.let { (_, frag, localPos) ->
                                    findLinkAt(frag, localPos.x, localPos.y)
                                }
                                if (tappedLink != null) {
                                    session.openLink(tappedLink.first, tappedLink.second)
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
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    key = { idx ->
                        val slot = slots.getOrNull(idx)
                        if (slot != null) "${slot.pageKey.chapterIndex}-${slot.pageKey.pageIndex}-${slot.pageKey.layoutRevision}"
                        else "empty-$idx"
                    },
                    userScrollEnabled = isReaderUserScrollEnabled(
                        hasSelection = selection != null,
                        controlsVisible = controlsVisible,
                        isDraggingSelectionHandle = isDraggingHandle
                    ),
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { slotIdx ->
                    val slot = slots.getOrNull(slotIdx) ?: return@HorizontalPager
                    PageSpreadRow(
                        pages = slot.pages,
                        pageKey = slot.pageKey,
                        outerColumnWidthDp = outerColumnWidthDp,
                        hMarginDp = hMarginDp,
                        topMarginPx = topMarginPx,
                        prefs = prefs,
                        palette = palette,
                        selection = if (slot.isCurrent) selection else null,
                        painter = painter,
                        pictureCache = pictureCache,
                        bitmapCache = bitmapCache,
                        collectImageRequests = ::collectImageRequests,
                        loadBitmap = ::loadBitmap,
                        onCanvasPositioned = if (slot.isCurrent) {
                            { idx, origin -> pageOrigins[idx] = origin }
                        } else null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun PageSpreadRow(
    pages: List<PageFragmentResult>,
    pageKey: PageKey,
    outerColumnWidthDp: Float,
    hMarginDp: Float,
    topMarginPx: Float,
    prefs: ReaderPreferences,
    palette: ReaderPalette,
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
            val stablePageKey = PageKey(pageKey.chapterIndex, pageKey.pageIndex + idx, pageKey.layoutRevision)
            val cacheKey = "ch${stablePageKey.chapterIndex}-p${stablePageKey.pageIndex}-r${stablePageKey.layoutRevision}-${palette.id}"
            val latestFragment by rememberUpdatedState(fragment)
            val loadedImages = remember(cacheKey) {
                mutableStateMapOf<String, Bitmap>().also { map ->
                    collectImageRequests(fragment).forEach { (path, _, _) ->
                        bitmapCache.get(path)?.let { map[path] = it }
                    }
                }
            }
            val imagesVersion = remember(cacheKey) { mutableIntStateOf(0) }
            val selGeom = remember(fragment, selection) {
                computePageSelectionGeometry(fragment, selection)
            }

            LaunchedEffect(cacheKey) {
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
                    val picKey = "$cacheKey-img${loadedImages.size}-v${imagesVersion.intValue}-${size.width.toInt()}x${size.height.toInt()}"
                    val picture = pictureCache[picKey] ?: run {
                        val p = Picture()
                        val recCanvas = p.beginRecording(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                        painter.drawFragment(
                            canvas = recCanvas,
                            fragment = latestFragment,
                            images = loadedImages,
                            fontKey = prefs.fontKey,
                            fontFilePath = prefs.fontFilePath,
                            palette = palette
                        )
                        p.endRecording()
                        if (pictureCache.size > 16) pictureCache.keys.firstOrNull()?.let(pictureCache::remove)
                        pictureCache[picKey] = p
                        p
                    }
                    drawIntoCanvas { canvas ->
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHighlights(
                                canvas = canvas.nativeCanvas,
                                rects = selGeom.rects,
                                palette = palette
                            )
                        }
                        canvas.nativeCanvas.drawPicture(picture)
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHandles(
                                canvas = canvas.nativeCanvas,
                                startHandle = selGeom.startHandle,
                                endHandle = selGeom.endHandle,
                                density = density.density,
                                palette = palette
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun findLinkAt(
    fragment: PageFragmentResult,
    tapX: Float,
    tapY: Float
): Pair<String, Int>? {
    for (item in fragment.items) {
        if (item !is DrawItem.TextItem || !item.rect.contains(tapX, tapY)) continue
        val text = item.text
        if (text.isEmpty()) continue
        val positions = item.charPositions
        var charIndex = 0
        if (positions.size >= text.length) {
            var best = Float.MAX_VALUE
            for (i in 0 until text.length) {
                val left = positions[i]
                val right = positions.getOrElse(i + 1) { left + item.fontSizePx * 0.5f }
                val distance = when {
                    tapX < left -> left - tapX
                    tapX > right -> tapX - right
                    else -> 0f
                }
                if (distance < best) {
                    best = distance
                    charIndex = i
                }
            }
        }
        val href = item.spans.firstOrNull { charIndex in it.start until it.end }
            ?.href?.takeIf { it.isNotBlank() } ?: continue
        return href to item.chapterIndex
    }
    return null
}

private fun findFootnoteAt(
    fragment: PageFragmentResult,
    tapX: Float,
    tapY: Float
): Triple<String, Int, String>? {
    for (item in fragment.items) {
        if (item !is DrawItem.TextItem || !item.rect.contains(tapX, tapY)) continue
        val spans = item.spans
        if (spans.isEmpty()) continue
        var charIdx = 0
        for (i in item.text.indices) {
            if (i + 1 < item.charPositions.size && tapX >= item.charPositions[i] && tapX < item.charPositions[i + 1]) {
                charIdx = i
                break
            }
            if (i < item.charPositions.size && tapX >= item.charPositions[i]) charIdx = i
        }
        val span = spans.firstOrNull { charIdx in it.start until it.end } ?: continue
        val targetHref = span.href?.takeIf { it.contains('#') }
            ?: span.footnoteId?.let { "#$it" }
            ?: continue
        val label = item.text.substring(
            span.start.coerceIn(0, item.text.length),
            span.end.coerceIn(0, item.text.length)
        ).ifBlank { "脚注" }
        return Triple(targetHref, item.chapterIndex, label)
    }
    return null
}
