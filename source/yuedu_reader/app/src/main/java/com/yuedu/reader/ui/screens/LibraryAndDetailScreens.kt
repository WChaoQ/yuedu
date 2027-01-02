package com.yuedu.reader.ui.screens

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.yuedu.reader.ui.theme.LocalSharedTransitionScope
import com.yuedu.reader.ui.theme.YueduMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.BookFilter
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.UiContentState
import com.yuedu.reader.ui.components.BookCoverArtwork
import com.yuedu.reader.ui.components.BookCoverBox
import com.yuedu.reader.ui.components.EmptyOrErrorState
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.err
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.line
import com.yuedu.reader.ui.theme.low
import com.yuedu.reader.ui.theme.ok
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun syncIndicatorVisual(status: SyncStatus): Triple<ImageVector, Color, Int> {
    val c = MaterialTheme.colorScheme
    return when (status) {
        SyncStatus.OK -> Triple(Icons.Default.CloudDone, c.ok, R.string.sync_status_synced)
        SyncStatus.SYNCING -> Triple(Icons.Default.Sync, c.pri, R.string.sync_status_syncing)
        SyncStatus.OFFLINE -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_failed)
        SyncStatus.AUTH_EXPIRED -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_login_expired)
        SyncStatus.VERSION_OLD -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_version_old)
        SyncStatus.UNSET -> Triple(Icons.Default.CloudOff, c.variant, R.string.sync_status_not_synced)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    isPhone: Boolean,
    isWide: Boolean,
    columns: Int,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val windowSize = LocalWindowInfo.current.containerSize
    val isLargeScreen = with(LocalDensity.current) {
        windowSize.width.toDp() >= 600.dp && windowSize.height.toDp() >= 480.dp
    }
    val (syncIcon, syncColor, syncLabelRes) = syncIndicatorVisual(uiState.syncStatus)
    val shown = uiState.filteredBooks
    val chips = listOf(
        BookFilter.ALL to R.string.filter_all,
        BookFilter.IN_PROGRESS to R.string.filter_in_progress,
        BookFilter.UNREAD to R.string.filter_unread,
        BookFilter.READ to R.string.filter_read,
        BookFilter.NOT_DOWNLOADED to R.string.filter_not_downloaded
    )
    BoxWithConstraints(modifier = modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        val bookGridCells = when {
            isLargeScreen -> GridCells.Adaptive(minSize = 104.dp)
            maxWidth >= 480.dp -> GridCells.Adaptive(minSize = 148.dp)
            else -> GridCells.Fixed(columns)
        }
        val coverModifier = if (isLargeScreen) {
            Modifier.fillMaxWidth().aspectRatio(0.7f)
        } else {
            Modifier.fillMaxWidth().height(160.dp)
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(c.high)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = c.on)
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.searchQuery.isEmpty()) Text(stringResource(R.string.search_books), color = c.variant, fontSize = 16.sp)
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = { actions.dispatch(ReaderAction.SearchBooks(it)) },
                        singleLine = true,
                        textStyle = TextStyle(color = c.on, fontSize = 16.sp),
                        cursorBrush = SolidColor(c.pri),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { actions.dispatch(ReaderAction.SearchBooks("")) }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear), tint = c.on)
                    }
                }
                IconButton(onClick = { actions.dispatch(ReaderAction.SelectTab(com.yuedu.reader.data.Screen.SETTINGS)) }) {
                    Icon(syncIcon, contentDescription = stringResource(syncLabelRes), tint = syncColor)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEach { (filter, labelRes) ->
                    val label = stringResource(labelRes)
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { actions.dispatch(ReaderAction.SetBookFilter(filter, isWide)) },
                        label = { Text(label) },
                        leadingIcon = if (uiState.filter == filter) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.sc,
                            selectedLabelColor = c.onSc,
                            selectedLeadingIconColor = c.onSc,
                            labelColor = c.variant,
                            iconColor = c.variant
                        )
                    )
                }
            }

            when (val library = uiState.library) {
                UiContentState.Loading -> LazyVerticalGrid(
                    columns = bookGridCells,
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(6) {
                        Column(Modifier.padding(4.dp)) {
                            Box(coverModifier.clip(RoundedCornerShape(8.dp)).background(c.high))
                        }
                    }
                }
                is UiContentState.Error -> EmptyOrErrorState(Icons.Default.Warning, stringResource(R.string.library_error_title), library.message, stringResource(R.string.retry), { actions.dispatch(ReaderAction.RetryLibrary) })
                UiContentState.Empty -> EmptyOrErrorState(Icons.AutoMirrored.Filled.LibraryBooks, stringResource(R.string.library_empty_title), stringResource(R.string.library_empty_message), stringResource(R.string.import_books), {
                    actions.dispatch(ReaderAction.RequestImport)
                })
                is UiContentState.Content -> when {
                    shown.isEmpty() && uiState.filter == BookFilter.NOT_DOWNLOADED && uiState.searchQuery.isEmpty() ->
                    EmptyOrErrorState(Icons.Default.Check, stringResource(R.string.library_no_cloud_books), stringResource(R.string.library_all_books_downloaded), stringResource(R.string.view_all), { actions.dispatch(ReaderAction.SetBookFilter(BookFilter.ALL)) })
                    shown.isEmpty() ->
                    EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.library_no_results), stringResource(R.string.library_search_hint), stringResource(R.string.clear_filters), { actions.dispatch(ReaderAction.ClearBookSearch) })
                    else -> LazyVerticalGrid(
                        columns = bookGridCells,
                        contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(shown, key = { it.id }) { book ->
                            val isBusy = uiState.downloadTask?.bookId == book.id
                            BookGridCard(book, uiState.bookCovers[book.id], isWide && uiState.selectedBookId == book.id, if (isBusy) uiState.downloadTask?.progressPct else null, coverModifier) {
                                actions.dispatch(ReaderAction.OpenBook(book, isWide))
                            }
                        }
                    }
                }
            }
        }

        if (isPhone && uiState.books.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = { actions.dispatch(ReaderAction.RequestImport) },
                shape = RoundedCornerShape(16.dp),
                containerColor = c.sc,
                contentColor = c.onSc,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text(stringResource(R.string.import_books), fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 96.dp)
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BookGridCard(
    book: Book,
    coverPath: String?,
    isSelected: Boolean,
    busyPct: Int?,
    coverModifier: Modifier,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val sharedScope = LocalSharedTransitionScope.current
    val navScope = LocalNavAnimatedContentScope.current
    val coverTransitionMod = if (sharedScope != null && navScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "book-cover-${book.id}"),
                animatedVisibilityScope = navScope,
                boundsTransform = { _, _ -> YueduMotion.emphasized(YueduMotion.ContainerTransformMs) },
                enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ContainerTransformMs)),
                exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)),
                resizeMode = androidx.compose.animation.SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else Modifier
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = book.title },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) c.sc else c.bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = coverModifier.then(coverTransitionMod)) {
                // Library always displays self-drawn SVG cover
                BookCoverBox(
                    bookId = book.id,
                    title = book.title,
                    coverPath = null,
                    useRealCover = false,
                    fontSize = 16.sp,
                    contentPadding = 14.dp,
                    cornerRadius = 16.dp,
                    alpha = if (book.isDownloaded) 1f else 0.55f,
                    modifier = Modifier.fillMaxSize()
                )
                if (!book.isDownloaded && busyPct == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.bg.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CloudOff,
                            contentDescription = stringResource(R.string.filter_not_downloaded),
                            tint = c.variant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            if (busyPct != null) {
                LinearProgressIndicator(
                    progress = { busyPct / 100f },
                    color = c.pri,
                    trackColor = c.sc,
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalLayoutApi::class)
@Composable
fun BookDetailScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    showBack: Boolean,
    isWideCard: Boolean,
    modifier: Modifier = Modifier,
    bookId: String? = null
) {
    val c = MaterialTheme.colorScheme
    val resolvedBook = if (bookId != null) uiState.books.find { it.id == bookId } else uiState.currentBook
    var lastBook by remember { mutableStateOf<Book?>(null) }
    SideEffect { resolvedBook?.let { lastBook = it } }
    val book = resolvedBook ?: lastBook ?: return
    val sharedScope = LocalSharedTransitionScope.current
    val navScope = LocalNavAnimatedContentScope.current
    val coverTransitionMod = if (!isWideCard && sharedScope != null && navScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "book-cover-${book.id}"),
                animatedVisibilityScope = navScope,
                boundsTransform = { _, _ -> YueduMotion.emphasized(YueduMotion.ContainerTransformMs) },
                enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ContainerTransformMs)),
                exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)),
                resizeMode = androidx.compose.animation.SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else Modifier
    val (syncIcon, syncColor, syncShort) = syncIndicatorVisual(uiState.syncStatus)
    val isDownloading = uiState.downloadTask?.bookId == book.id
    val pct = uiState.downloadTask?.progressPct ?: 0
    val containerModifier = if (isWideCard) {
        modifier.fillMaxHeight().fillMaxWidth().widthIn(min = 280.dp, max = 480.dp).padding(top = 16.dp, end = 16.dp, bottom = 16.dp).clip(RoundedCornerShape(28.dp)).background(c.low)
    } else {
        modifier.fillMaxSize().background(c.bg)
    }

    BoxWithConstraints(modifier = containerModifier) {
        val compactHeight = maxHeight < 480.dp
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.weight(1f).then(
                    if (compactHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                ) {
            // Top background ALWAYS uses enlarged self-drawn SVG cover artwork
            BookCoverArtwork(
                bookId = book.id,
                modifier = Modifier.matchParentSize(),
                enlarged = true,
                alpha = 1f
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                c.bg.copy(alpha = 0.25f),
                                c.bg.copy(alpha = 0.12f),
                                c.bg.copy(alpha = 0.45f)
                            )
                        )
                    )
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (showBack) {
                        IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = c.on)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).clickable { actions.dispatch(ReaderAction.SelectTab(com.yuedu.reader.data.Screen.SETTINGS)) }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(syncIcon, null, tint = syncColor, modifier = Modifier.size(20.dp))
                        Text(if (uiState.syncStatus == SyncStatus.OK) stringResource(uiState.syncAtTextRes) else stringResource(syncShort), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.variant)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Foreground cover uses REAL EPUB cover (falls back to self-drawn SVG if none)
                    BookCoverBox(
                        bookId = book.id,
                        title = book.title,
                        coverPath = uiState.bookCovers[book.id],
                        useRealCover = true,
                        fontSize = 24.sp,
                        contentPadding = 20.dp,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .size(160.dp, 240.dp)
                            .then(coverTransitionMod)
                            .shadow(8.dp, RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(book.title, fontSize = 28.sp, lineHeight = 36.sp, color = c.on)
                    Text(book.author, fontSize = 14.sp, color = c.variant)
                    Text(stringResource(R.string.book_progress_meta, book.sizeText, book.progressPct), fontSize = 12.sp, color = c.variant)
                    if (isDownloading) {
                        Text(
                            if (pct < 0) stringResource(R.string.downloading_indeterminate)
                            else stringResource(R.string.downloading_progress, pct),
                            fontSize = 12.sp,
                            color = c.variant
                        )
                    }
                }
            }
                }

                Column(
                    modifier = if (compactHeight) {
                        Modifier.fillMaxWidth().padding(24.dp, 20.dp)
                    } else {
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp, 20.dp)
                    }
                ) {
                    if (book.description.isNotBlank()) {
                        Text(stringResource(R.string.book_description), fontSize = 16.sp, fontWeight = FontWeight.Medium, color = c.on)
                        Spacer(Modifier.height(8.dp))
                        Text(book.description, fontSize = 14.sp, lineHeight = 22.sp, color = c.variant)
                    }
                }
            }

            if (isDownloading) {
                LinearProgressIndicator(progress = { pct / 100f }, color = c.pri, trackColor = c.sc, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(4.dp).clip(RoundedCornerShape(2.dp)))
                Spacer(Modifier.height(8.dp))
            }

            Row(modifier = Modifier.fillMaxWidth().padding(24.dp, 8.dp, 24.dp, 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                onClick = { actions.dispatch(ReaderAction.SetOverlay(OverlayState.DeleteBookConfirm)) },
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, c.out),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.err),
                modifier = Modifier.height(56.dp)
            ) { Text(stringResource(R.string.delete), fontSize = 16.sp, fontWeight = FontWeight.Medium) }

                when {
                book.isDownloaded -> Button(
                    onClick = { actions.dispatch(ReaderAction.StartReading) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text(stringResource(if (book.progressPct > 0) R.string.continue_reading else R.string.start_reading), fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                isDownloading -> FilledTonalButton(
                    onClick = { actions.dispatch(ReaderAction.CancelDownload) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = c.sc, contentColor = c.onSc),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text(stringResource(R.string.cancel_download), fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                else -> Button(
                    onClick = { actions.dispatch(ReaderAction.StartDownload(book.id)) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Icon(Icons.Default.Download, null); Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.download), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
