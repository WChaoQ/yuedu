package com.yuedu.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.engine.BookSession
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
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current

    // Compute effective theme index ONCE and pass it to BOTH background and reader engine!
    val dark = uiState.darkModeIndex == 2
    val effectiveThemeIndex = if (dark && uiState.readerThemeIndex == 0) 3 else uiState.readerThemeIndex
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

    Box(modifier.fillMaxSize().background(rt.bg)) {
        CompositionLocalProvider(LocalContentColor provides rt.fg) {
            if (session != null) {
                // Menu floats OVER content — do NOT alter padding when controlsVisible toggles!
                ReaderPageView(
                    session = session,
                    isWide = isWide,
                    modifier = Modifier.fillMaxSize(),
                    onCenterTap = { actions.dispatch(ReaderAction.ToggleReaderControls) }
                )
            } else {
                Text(stringResource(R.string.reader_unavailable), modifier = Modifier.align(Alignment.Center))
            }
        }

        if (!uiState.controlsVisible && session != null) {
            Text(
                text = "${uiState.currentBook?.title.orEmpty()} · ${uiState.currentChapterTitle}",
                fontSize = 12.sp,
                color = rt.fg.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 28.dp, top = 12.dp)
            )
        }

        if (uiState.controlsVisible && uiState.selectedSentence == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.mid)
                    .padding(top = 32.dp, start = 4.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { actions.dispatch(ReaderAction.ExitReading) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
                }
                Column(Modifier.weight(1f)) {
                    Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(uiState.currentChapterTitle, fontSize = 12.sp, color = c.variant)
                }
            }
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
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

        if (uiState.selectedSentence != null && uiState.overlay == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                DropdownMenu(expanded = true, onDismissRequest = { actions.dispatch(ReaderAction.ClearSentenceSelection) }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.copy)) },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        onClick = {
                            uiState.selectedSentence?.let { clipboard.setText(AnnotatedString(it)) }
                            actions.dispatch(ReaderAction.CopySelection)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.nav_notes)) },
                        leadingIcon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.AddSelectionToNotes) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.share)) },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.ShareSelection) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.translate)) },
                        leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.TranslateSelection) }
                    )
                }
            }
        }
    }
}

@Composable
fun ContentsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(12.dp, 8.dp)
        ) {
            itemsIndexed(uiState.tocItems) { idx, item ->
                // Match by real spine chapterIndex (and fragment when present), NOT list index
                val active = item.index == uiState.chapterIndex &&
                    (uiState.currentTocFragment.isBlank() || item.fragment == uiState.currentTocFragment)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (active) c.sc else c.bg)
                        .clickable { actions.dispatch(ReaderAction.SelectTocItem(idx)) }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.title,
                        fontSize = 16.sp,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = if (active) c.onSc else c.on
                    )
                }
            }
        }
    }
}

@Composable
fun NotesScreen(uiState: ReaderUiState, actions: ReaderActions, isWide: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val hasAny = uiState.hasAnyNotes

    Column(modifier.fillMaxSize().background(c.bg)) {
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
                columns = GridCells.Fixed(if (isWide) 2 else 1),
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
                            Row(Modifier.fillMaxWidth()) {
                                Box(Modifier.width(4.dp).height(48.dp).background(c.pri))
                                Spacer(Modifier.width(12.dp))
                                Text(note.quoteText, fontFamily = ReaderFontSerif, fontSize = 17.sp, lineHeight = 28.sp, color = c.on)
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

@Composable
fun NoteEditScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) { Icon(Icons.Default.Close, stringResource(R.string.close), tint = c.on) }
            Text(stringResource(R.string.edit_thought), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
            TextButton(onClick = { actions.dispatch(ReaderAction.SaveEditedNote) }) { Text(stringResource(R.string.save), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.pri) }
        }
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).padding(24.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(uiState.editQuote, { actions.dispatch(ReaderAction.SetEditedQuote(it)) }, label = { Text(stringResource(R.string.original_quote)) }, minLines = 6, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(uiState.editNote, { actions.dispatch(ReaderAction.SetEditedNote(it)) }, label = { Text(stringResource(R.string.thought_optional)) }, minLines = 4, modifier = Modifier.fillMaxWidth())
        }
    }
}
