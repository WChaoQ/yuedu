package com.yuedu.reader.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.yuedu.reader.ui.reading.SelectionAnchor
import com.yuedu.reader.ui.theme.YueduMotion
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.UiContentState
import com.yuedu.reader.ui.components.EmptyOrErrorState
import com.yuedu.reader.ui.reading.ReaderPageView
import com.yuedu.reader.ui.theme.ReaderFontSerif
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.mid
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPc
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.pc
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    session: BookSession?,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val clipboard = LocalClipboard.current
    val density = LocalDensity.current
    var selectionAnchor by remember { mutableStateOf<SelectionAnchor?>(null) }
    var lastAnchor by remember { mutableStateOf<SelectionAnchor?>(null) }
    SideEffect { selectionAnchor?.let { lastAnchor = it } }
    var toolbarSize by remember { mutableStateOf(IntSize.Zero) }

    // Intercept back inside ReaderScreen (deeper than NavDisplay) so predictive back
    // from TOC/controls/selection previews the reading screen instead of BookDetailScreen.
    val contentsBackProgress = remember { Animatable(0f) }
    val contentsBackResetScope = rememberCoroutineScope()
    var contentsBackSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    // contentsBackProgress resets inside ContentsScreen's DisposableEffect.onDispose
    // so the exit animation never snaps back to scale 1f before leaving composition.

    PredictiveBackHandler(enabled = uiState.contentsVisible && uiState.overlay == null) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                contentsBackSwipeEdge = backEvent.swipeEdge
                contentsBackProgress.snapTo(backEvent.progress.coerceIn(0f, 1f))
            }
            actions.dispatch(ReaderAction.Back)
        } catch (_: CancellationException) {
            contentsBackProgress.animateTo(0f, YueduMotion.emphasized(180))
        }
    }

    BackHandler(
        enabled = !uiState.contentsVisible && uiState.overlay == null &&
            (uiState.selectedSentence != null || uiState.controlsVisible || uiState.isOpeningBook)
    ) {
        actions.dispatch(ReaderAction.Back)
    }

    // Single authoritative source for effective theme (handles follow-system dark mode too).
    val systemDark = isSystemInDarkTheme()
    val effectiveThemeIndex = ReaderPalette.resolveEffectiveThemeIndex(
        readerThemeIndex = uiState.readerThemeIndex,
        darkModeSetting = uiState.darkModeIndex,
        isSystemDark = systemDark
    )
    val palette = ReaderPalette.forIndex(effectiveThemeIndex)
    val rt = uiState.readerThemes.getOrElse(effectiveThemeIndex) { uiState.readerThemes.first() }

    LaunchedEffect(effectiveThemeIndex) {
        actions.dispatch(ReaderAction.SyncEffectiveTheme(effectiveThemeIndex))
    }

    val view = LocalView.current
    DisposableEffect(view, uiState.switches.keepScreenOn) {
        val prev = view.keepScreenOn
        view.keepScreenOn = uiState.switches.keepScreenOn
        onDispose { view.keepScreenOn = prev }
    }
    val appDark = c.background.luminance() < 0.5f
    val barDark = if (uiState.controlsVisible || uiState.contentsVisible) appDark else palette.isDark
    DisposableEffect(view, barDark, appDark) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = !barDark
        onDispose { controller?.isAppearanceLightStatusBars = !appDark }
    }

    // Keep the status bar visible for camera cutouts; only hide navigation while reading.
    val showNavigationBars = uiState.controlsVisible || uiState.contentsVisible || uiState.isOpeningBook
    LaunchedEffect(view, showNavigationBars, uiState.overlay) {
        val window = view.context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.show(WindowInsetsCompat.Type.statusBars())
        if (showNavigationBars) controller.show(WindowInsetsCompat.Type.navigationBars())
        else controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
    DisposableEffect(view) {
        onDispose {
            val window = view.context.findActivity()?.window ?: return@onDispose
            WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.systemBars())
        }
    }

    Box(modifier.fillMaxSize().background(rt.bg)) {
        CompositionLocalProvider(LocalContentColor provides rt.fg) {
            when {
                uiState.isOpeningBook -> {
                    if (uiState.showOpeningIndicator) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .widthIn(max = 280.dp)
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = c.pri,
                                trackColor = c.sc
                            )
                            Text(
                                text = uiState.openingStageText.ifBlank { stringResource(R.string.reader_opening) },
                                fontSize = 14.sp,
                                color = rt.fg.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                session != null -> {
                    // Menu floats OVER content — do NOT alter padding when controlsVisible toggles!
                    ReaderPageView(
                        session = session,
                        controlsVisible = uiState.controlsVisible,
                        palette = palette,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout)),
                        onSelectionAnchorChanged = { selectionAnchor = it },
                        onFootnoteTap = { href, chIdx, label ->
                            actions.dispatch(ReaderAction.OpenFootnote(href, chIdx, label))
                        },
                        onCenterTap = { actions.dispatch(ReaderAction.ToggleReaderControls) }
                    )
                }
                else -> {
                    Text(stringResource(R.string.reader_unavailable), modifier = Modifier.align(Alignment.Center))
                }
            }
        }

        val showControls = uiState.controlsVisible && !uiState.contentsVisible && uiState.selectedSentence == null && !uiState.isOpeningBook
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ControlEnterMs)) +
                slideInVertically(YueduMotion.slideOffsetEnter(YueduMotion.ControlEnterMs)) { -it },
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ControlExitMs)) +
                slideOutVertically(YueduMotion.slideOffsetExit(YueduMotion.ControlExitMs)) { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.mid)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .padding(top = 8.dp, start = 4.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { actions.dispatch(ReaderAction.ExitReading) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        uiState.currentChapterTitle.ifBlank { uiState.currentBook?.title.orEmpty() },
                        fontSize = 18.sp,
                        color = c.on,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ControlEnterMs)) +
                slideInVertically(YueduMotion.slideOffsetEnter(YueduMotion.ControlEnterMs)) { it },
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ControlExitMs)) +
                slideOutVertically(YueduMotion.slideOffsetExit(YueduMotion.ControlExitMs)) { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(64.dp)
                        .shadow(4.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(c.pc)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { actions.dispatch(ReaderAction.SetOverlay(OverlayState.ReadSettings)) }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Default.TextFields, stringResource(R.string.reader_settings), tint = c.onPc)
                    }
                    IconButton(onClick = { actions.dispatch(ReaderAction.OpenContents) }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, stringResource(R.string.table_of_contents), tint = c.onPc)
                    }
                }
            }
        }

        // Full-screen TOC overlay using MD3 Shared Axis X transition so returning to ReaderScreen
        // follows directional spatial hierarchy while keeping ReaderPageView & caches alive.
        AnimatedVisibility(
            visible = uiState.contentsVisible,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs)) +
                slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.SharedAxisEnterMs)) { fullWidth ->
                    (fullWidth * 0.14f).roundToInt()
                } +
                scaleIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs), initialScale = 0.97f),
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs)) +
                slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.SharedAxisExitMs)) { fullWidth ->
                    val dir = if (contentsBackSwipeEdge == BackEventCompat.EDGE_RIGHT) -1 else 1
                    (fullWidth * 0.22f * dir).roundToInt()
                } +
                scaleOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs), targetScale = 0.95f),
            modifier = Modifier.fillMaxSize()
        ) {
            DisposableEffect(Unit) {
                onDispose {
                    contentsBackResetScope.launch { contentsBackProgress.snapTo(0f) }
                }
            }
            ContentsScreen(
                uiState = uiState,
                actions = actions,
                modifier = Modifier.graphicsLayer {
                    val p = contentsBackProgress.value
                    if (p > 0f) {
                        val s = 1f - 0.08f * p
                        scaleX = s
                        scaleY = s
                        alpha = (1f - 0.35f * p).coerceIn(0f, 1f)
                        val dir = if (contentsBackSwipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                        translationX = dir * size.width * 0.08f * p
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = uiState.selectedSentence != null && selectionAnchor != null && uiState.overlay == null,
            enter = fadeIn(YueduMotion.emphasizedEnter(180)) +
                scaleIn(YueduMotion.emphasizedEnter(180), initialScale = 0.90f),
            exit = fadeOut(YueduMotion.emphasizedExit(130)) +
                scaleOut(YueduMotion.emphasizedExit(130), targetScale = 0.90f)
        ) {
            val anchor = selectionAnchor ?: lastAnchor ?: return@AnimatedVisibility
            val gapPx = with(density) { 12.dp.toPx() }
            val handleClearancePx = with(density) { 26.dp.toPx() }
            val sideMarginPx = with(density) { 16.dp.toPx() }
            val topSafePx = with(density) { 48.dp.toPx() }
            val menuW = toolbarSize.width.toFloat().coerceAtLeast(with(density) { 240.dp.toPx() })
            val menuH = toolbarSize.height.toFloat().coerceAtLeast(with(density) { 56.dp.toPx() })

            val centerX = (anchor.leftPx + anchor.rightPx) / 2f
            val offsetX = (centerX - menuW / 2f)
                .coerceIn(sideMarginPx, (anchor.containerWidthPx - menuW - sideMarginPx).coerceAtLeast(sideMarginPx))

            val aboveY = anchor.topPx - menuH - gapPx
            val belowY = anchor.bottomPx + handleClearancePx
            val offsetY = if (aboveY >= topSafePx) aboveY
                else belowY.coerceAtMost((anchor.containerHeightPx - menuH - sideMarginPx).coerceAtLeast(topSafePx))

            Box(Modifier.fillMaxSize()) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = c.high,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .onSizeChanged { toolbarSize = it }
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SelectionActionChip(
                            icon = Icons.Default.ContentCopy,
                            label = stringResource(R.string.copy),
                            onClick = {
                                uiState.selectedSentence?.let { sentence ->
                                    contentsBackResetScope.launch {
                                        clipboard.setClipEntry(ClipData.newPlainText(null, sentence).toClipEntry())
                                    }
                                }
                                actions.dispatch(ReaderAction.CopySelection)
                            }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.BookmarkAdd,
                            label = stringResource(R.string.nav_notes),
                            onClick = { actions.dispatch(ReaderAction.AddSelectionToNotes) }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.Share,
                            label = stringResource(R.string.share),
                            onClick = { actions.dispatch(ReaderAction.ShareSelection) }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.Translate,
                            label = stringResource(R.string.translate),
                            onClick = { actions.dispatch(ReaderAction.TranslateSelection) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = c.on, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 11.sp, color = c.on, maxLines = 1)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun ContentsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val activeOriginalIdx = uiState.tocItems.indexOfLast { item ->
        item.index < uiState.chapterIndex ||
            (item.index == uiState.chapterIndex && item.charOffset <= uiState.currentCharOffset)
    }.coerceAtLeast(0)
    val rows = uiState.tocRows
    val activeRowIdx = rows.indexOfFirst { it.originalIndex == activeOriginalIdx }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (rows.isNotEmpty() && activeRowIdx in rows.indices) {
            listState.scrollToItem((activeRowIdx - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .background(c.bg)
            // Consume all pointer events on blank areas so taps never turn the page underneath.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .height(64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (uiState.isNavigatingToToc) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = c.pri,
                trackColor = c.sc
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(12.dp, 8.dp)
        ) {
            itemsIndexed(rows, key = { _, r -> r.originalIndex }) { _, row ->
                val active = row.originalIndex == activeOriginalIdx
                val indentDp = (row.item.level.coerceIn(0, 4) * 16).dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (active) c.sc else c.bg)
                        .clickable { actions.dispatch(ReaderAction.SelectTocItem(row.originalIndex)) }
                        .padding(start = 8.dp + indentDp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (row.hasChildren) {
                        IconButton(
                            onClick = { actions.dispatch(ReaderAction.ToggleTocRow(row.originalIndex)) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                if (row.expanded) Icons.Default.ExpandMore else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(if (row.expanded) R.string.toc_collapse else R.string.toc_expand),
                                tint = c.variant
                            )
                        }
                    } else {
                        Spacer(Modifier.width(32.dp))
                    }
                    Text(
                        row.item.title,
                        fontSize = 16.sp,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = if (active) c.onSc else c.on,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val hasAny = uiState.hasAnyNotes

    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        if (uiState.noteSearchOpen) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp).height(56.dp).clip(RoundedCornerShape(28.dp)).background(c.high).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { actions.dispatch(ReaderAction.CloseNoteSearch) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.close_search), tint = c.on) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.noteQuery.isEmpty()) Text(stringResource(R.string.search_notes), color = c.variant, fontSize = 16.sp)
                    BasicTextField(uiState.noteQuery, { actions.dispatch(ReaderAction.SearchNotes(it)) }, singleLine = true, textStyle = TextStyle(color = c.on, fontSize = 16.sp), cursorBrush = SolidColor(c.pri), modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(64.dp).padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.nav_notes), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
            IconButton(onClick = { actions.dispatch(ReaderAction.OpenNoteSearch) }) { Icon(Icons.Default.Search, stringResource(R.string.search_notes), tint = c.on) }
        }
        when (val noteState = uiState.notesContent) {
            UiContentState.Loading -> Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
            is UiContentState.Error -> EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.notes_unavailable), noteState.message, stringResource(R.string.retry), { actions.dispatch(ReaderAction.RetryNotes) })
            UiContentState.Empty -> if (!hasAny) {
                EmptyOrErrorState(Icons.AutoMirrored.Filled.Notes, stringResource(R.string.notes_empty_title), stringResource(R.string.notes_empty_message), stringResource(R.string.go_reading), { actions.dispatch(ReaderAction.SelectTab(Screen.LIBRARY)) })
            } else {
                EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.notes_no_matches), stringResource(R.string.notes_search_hint), stringResource(R.string.clear_search), { actions.dispatch(ReaderAction.SearchNotes("")) })
            }
            is UiContentState.Content -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 360.dp),
                contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(noteState.value, key = { it.id }) { note ->
                    val bookTitle = uiState.bookTitles[note.bookId].orEmpty()
                    Card(
                        onClick = { actions.dispatch(ReaderAction.OpenNoteActions(note.id)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = c.mid),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                Modifier.fillMaxWidth().drawBehind {
                                    drawRect(c.pri, size = Size(4.dp.toPx(), size.height))
                                }
                            ) {
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    note.quoteText,
                                    fontFamily = ReaderFontSerif,
                                    fontSize = 17.sp,
                                    lineHeight = 28.sp,
                                    color = c.on,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (note.noteText.isNotBlank()) { Spacer(Modifier.height(12.dp)); Text(note.noteText, fontSize = 14.sp, lineHeight = 20.sp, color = c.variant) }
                            Spacer(Modifier.height(12.dp))
                            Text("《$bookTitle》 · ${note.time}", fontSize = 12.sp, color = c.variant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) { Icon(Icons.Default.Close, stringResource(R.string.close), tint = c.on) }
            Text(stringResource(R.string.edit_thought), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
            TextButton(onClick = { actions.dispatch(ReaderAction.SaveEditedNote) }) { Text(stringResource(R.string.save), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.pri) }
        }
        Column(modifier = Modifier.weight(1f).fillMaxSize().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).imePadding().padding(24.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(uiState.editQuote, { actions.dispatch(ReaderAction.SetEditedQuote(it)) }, label = { Text(stringResource(R.string.original_quote)) }, minLines = 6, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(uiState.editNote, { actions.dispatch(ReaderAction.SetEditedNote(it)) }, label = { Text(stringResource(R.string.thought_optional)) }, minLines = 4, modifier = Modifier.fillMaxWidth())
        }
    }
}
