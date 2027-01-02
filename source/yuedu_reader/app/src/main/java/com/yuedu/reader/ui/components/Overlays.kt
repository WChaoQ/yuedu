package com.yuedu.reader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.ReaderOptions
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.err
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.low
import com.yuedu.reader.ui.theme.ok
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant
import com.yuedu.reader.ui.theme.ReaderFontSerif

/**
 * Material 3 Expressive connected button group (Compose Material 3 1.5.0).
 * Uses [ToggleButton] with [ButtonGroupDefaults] connected shapes and spacing.
 */
@Composable
private fun ConnectedChoiceButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimumItemWidth: Dp? = null,
    equalWidthItems: Boolean = false
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, label ->
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            val itemModifier = when {
                minimumItemWidth != null -> Modifier.widthIn(min = minimumItemWidth)
                equalWidthItems -> Modifier.weight(1f)
                else -> Modifier
            }.semantics { role = Role.RadioButton }

            ToggleButton(
                checked = selectedIndex == index,
                onCheckedChange = { checked -> if (checked) onSelected(index) },
                shapes = shapes,
                modifier = itemModifier
            ) {
                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverlayHost(uiState: ReaderUiState, actions: ReaderActions) {
    val ov = uiState.overlay ?: return
    val c = MaterialTheme.colorScheme

    when (ov) {
        is OverlayState.ReadSettings -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.reader_settings), fontSize = 22.sp, color = c.on, modifier = Modifier.padding(bottom = 16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        uiState.readerThemes.forEachIndexed { idx, theme ->
                            val on = uiState.readerThemeIndex == idx
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.width(72.dp).clickable { actions.dispatch(ReaderAction.SetReaderTheme(idx)) }) {
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(theme.bg)
                                        .border(if (on) 3.dp else 1.dp, if (on) c.pri else c.out, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (idx == 0) {
                                        Row(Modifier.fillMaxSize()) {
                                            Box(Modifier.weight(1f).fillMaxSize().background(Color(com.yuedu.reader.engine.ReaderPalette.LIGHT.background)))
                                            Box(Modifier.weight(1f).fillMaxSize().background(Color(com.yuedu.reader.engine.ReaderPalette.DARK.background)))
                                        }
                                        Text(
                                            stringResource(R.string.reader_theme_sample),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.pri
                                        )
                                    } else {
                                        Text(stringResource(R.string.reader_theme_sample), fontSize = 18.sp, color = theme.fg)
                                    }
                                }
                                Text(stringResource(theme.labelRes), fontSize = 12.sp, color = c.on)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val fontOptions = listOf(
                        stringResource(R.string.font_system),
                        stringResource(R.string.font_source_han_serif)
                    ) + uiState.importedFonts
                    val fitWidth = fontOptions.size <= 3
                    ConnectedChoiceButtonGroup(
                        options = fontOptions,
                        selectedIndex = uiState.fontIndex,
                        onSelected = { actions.dispatch(ReaderAction.SetFont(it)) },
                        modifier = if (fitWidth) Modifier.fillMaxWidth() else Modifier.horizontalScroll(rememberScrollState()),
                        minimumItemWidth = if (fitWidth) null else 112.dp,
                        equalWidthItems = fitWidth
                    )
                    Spacer(Modifier.height(16.dp))
                    var draftFontSize by remember(uiState.fontSizeSp) { mutableIntStateOf(uiState.fontSizeSp) }
                    var draftLineHeight by remember(uiState.lineHeightRatio) { mutableFloatStateOf(uiState.lineHeightRatio) }
                    val fontSizeSlider = rememberSliderState(
                        value = draftFontSize.toFloat(),
                        trackRange = ReaderOptions.FONT_SIZE_MIN_SP.toFloat()..ReaderOptions.FONT_SIZE_MAX_SP.toFloat()
                    )
                    Text(stringResource(R.string.reader_font_size, fontSizeSlider.value.toInt()), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(
                        state = fontSizeSlider,
                        onValueChange = { fontSizeSlider.value = it },
                        onValueChangeFinished = {
                            draftFontSize = fontSizeSlider.value.toInt()
                            actions.dispatch(ReaderAction.SetFontSize(draftFontSize))
                        },
                        colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri)
                    )
                    val lineHeightSlider = rememberSliderState(
                        value = draftLineHeight,
                        trackRange = ReaderOptions.LINE_HEIGHT_MIN..ReaderOptions.LINE_HEIGHT_MAX
                    )
                    Text(stringResource(R.string.reader_line_height, Math.round(lineHeightSlider.value * 10f) / 10f), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(
                        state = lineHeightSlider,
                        onValueChange = { lineHeightSlider.value = it },
                        onValueChangeFinished = {
                            draftLineHeight = Math.round(lineHeightSlider.value * 10f) / 10f
                            actions.dispatch(ReaderAction.SetLineHeight(draftLineHeight))
                        },
                        colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri)
                    )
                    Spacer(Modifier.height(8.dp))
                    val pageModes = listOf(
                        R.string.reader_horizontal_pages to false,
                        R.string.reader_vertical_scroll to true
                    )
                    ConnectedChoiceButtonGroup(
                        options = pageModes.map { (labelRes, _) -> stringResource(labelRes) },
                        selectedIndex = pageModes.indexOfFirst { it.second == uiState.isVerticalScroll },
                        modifier = Modifier.fillMaxWidth(),
                        equalWidthItems = true,
                        onSelected = { index ->
                            pageModes.getOrNull(index)?.let { (_, isVerticalScroll) ->
                                actions.dispatch(ReaderAction.SetVerticalScroll(isVerticalScroll))
                            }
                        }
                    )
                }
            }
        }
        is OverlayState.ThoughtInput -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.Back) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Box(Modifier.width(4.dp).height(48.dp).background(c.pri))
                        Spacer(Modifier.width(12.dp))
                        Text(ov.quote, fontFamily = ReaderFontSerif, fontSize = 17.sp, lineHeight = 28.sp, color = c.on)
                    }
                    OutlinedTextField(ov.draft, { actions.dispatch(ReaderAction.SetThoughtDraft(it)) }, label = { Text(stringResource(R.string.thought_optional)) }, placeholder = { Text(stringResource(R.string.write_thought)) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { actions.dispatch(ReaderAction.Back) }) { Text(stringResource(R.string.cancel), color = c.pri) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { actions.dispatch(ReaderAction.SaveThought(ov.quote, ov.draft)) }, shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri)) { Text(stringResource(R.string.save)) }
                    }
                }
            }
        }
        is OverlayState.NoteActions -> {
            val target = uiState.notes.find { it.id == ov.noteId } ?: return
            BottomSheetWrap(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                SheetActionRow(Icons.Default.Edit, stringResource(R.string.edit_again), c.on) { actions.dispatch(ReaderAction.EditNote(target)) }
                SheetActionRow(Icons.Default.Delete, stringResource(R.string.delete), c.err) { actions.dispatch(ReaderAction.DeleteNote(target.id)) }
            }
        }
        is OverlayState.FilePicker -> Column(Modifier.fillMaxSize().background(c.bg)) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Icon(Icons.Default.Close, stringResource(R.string.cancel), tint = c.on) }
                Text(stringResource(R.string.import_books), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
                TextButton(onClick = { actions.dispatch(ReaderAction.ImportSelectedFiles) }) {
                    Text(if (uiState.pickedFiles.isNotEmpty()) stringResource(R.string.import_count, uiState.pickedFiles.size) else stringResource(R.string.import_action), color = c.pri)
                }
            }
            Text(stringResource(R.string.system_file_picker_multi), fontSize = 12.sp, color = c.variant, modifier = Modifier.padding(24.dp, 4.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                uiState.importCandidates.forEachIndexed { idx, file ->
                    val on = idx in uiState.pickedFiles
                    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).background(if (on) c.sc else c.bg).clickable {
                        actions.dispatch(ReaderAction.ToggleImportFile(idx))
                    }.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Icon(if (on) Icons.Default.Check else Icons.Default.Description, null, tint = c.on)
                        Column(Modifier.weight(1f)) { Text(file.name, fontSize = 16.sp, lineHeight = 22.sp, color = c.on); Text(file.size, fontSize = 12.sp, lineHeight = 18.sp, color = c.variant) }
                    }
                }
            }
        }
        is OverlayState.Importing -> CenteredDialog(stringResource(R.string.importing)) { LinearProgressIndicator(Modifier.fillMaxWidth(), color = c.pri, trackColor = c.sc) }
        is OverlayState.ImportResult -> CenteredDialog(stringResource(R.string.import_complete), okLabel = stringResource(R.string.got_it), onOk = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
            uiState.importResults.forEach { res ->
                val tint = when { res.isSuccess -> c.ok; res.isError -> c.err; else -> c.variant }
                val ic = when { res.isSuccess -> Icons.Default.Check; res.isError -> Icons.Default.Warning; else -> Icons.Default.Description }
                Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(ic, null, tint = tint); Column(Modifier.weight(1f)) { Text(res.name, fontSize = 14.sp, lineHeight = 20.sp, color = c.on); Text(res.reason, fontSize = 12.sp, lineHeight = 18.sp, color = tint) }
                }
            }
        }
        is OverlayState.DeleteBookConfirm -> CenteredDialog(stringResource(R.string.delete_book_title), stringResource(R.string.delete), stringResource(R.string.cancel), { actions.dispatch(ReaderAction.DeleteCurrentBook) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.delete_book_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.DiscardThoughtConfirm -> CenteredDialog(stringResource(R.string.discard_thought_title), stringResource(R.string.discard), stringResource(R.string.continue_editing), { actions.dispatch(ReaderAction.DiscardThought) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.discard_thought_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.DiscardEditConfirm -> CenteredDialog(stringResource(R.string.discard_edit_title), stringResource(R.string.discard), stringResource(R.string.continue_editing), { actions.dispatch(ReaderAction.DiscardEdit) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.discard_edit_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.LogoutConfirm -> CenteredDialog(stringResource(R.string.logout_sync_title), stringResource(R.string.exit), stringResource(R.string.cancel), { actions.dispatch(ReaderAction.ConfirmLogout) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.logout_sync_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.Footnote -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).verticalScroll(rememberScrollState())) {
                    Text(ov.title.ifBlank { stringResource(R.string.footnote_title) }, fontSize = (uiState.fontSizeSp * 0.98f).coerceIn(12f, 32f).sp, fontWeight = FontWeight.Medium, color = c.on, modifier = Modifier.padding(bottom = 12.dp))
                    val noteSize = (uiState.fontSizeSp * 0.82f).coerceIn(10f, 30f)
                    Text(
                        ov.content,
                        fontFamily = ReaderFontSerif,
                        fontSize = noteSize.sp,
                        lineHeight = (uiState.fontSizeSp * 1.28f).coerceIn(16f, 48f).sp,
                        color = c.on
                    )
                }
            }
        }
        is OverlayState.RemoteProgressConfirm -> CenteredDialog(
            title = stringResource(R.string.remote_progress_title),
            okLabel = stringResource(R.string.jump_to_remote),
            cancelLabel = stringResource(R.string.keep_local),
            onOk = { actions.dispatch(ReaderAction.ConfirmRemoteProgressJump(ov.bookId)) },
            onCancel = { actions.dispatch(ReaderAction.DismissRemoteProgressJump(ov.bookId)) }
        ) {
            Text(
                stringResource(R.string.remote_progress_message, ov.bookTitle, ov.remoteProgressPct, ov.localProgressPct),
                fontSize = 14.sp,
                color = c.variant
            )
        }
        is OverlayState.RadioPicker -> CenteredDialog(stringResource(ov.titleRes), cancelLabel = stringResource(R.string.cancel), onCancel = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
            ov.options.forEachIndexed { idx, labelRes ->
                val on = idx == ov.selectedIndex
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                        selected = on,
                        role = Role.RadioButton,
                        onClick = { actions.dispatch(ReaderAction.ApplyRadioChoice(ov.key, idx)) }
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RadioButton(selected = on, onClick = null)
                    Text(stringResource(labelRes), modifier = Modifier.weight(1f), fontSize = 16.sp, lineHeight = 22.sp, color = c.on)
                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AppModalBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        sheetMaxWidth = 640.dp,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        content = content
    )
}

@Composable private fun BottomSheetWrap(onDismiss: () -> Unit, title: String? = null, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    AppModalBottomSheet(onDismiss = onDismiss) {
        Column(Modifier.padding(bottom = 32.dp)) {
            if (title != null) Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = c.on, modifier = Modifier.padding(24.dp, 8.dp))
            content()
        }
    }
}
@Composable private fun SheetActionRow(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(icon, null, tint = color); Text(label, fontSize = 16.sp, color = color)
    }
}
@Composable private fun CenteredDialog(title: String, okLabel: String? = null, cancelLabel: String? = null, onOk: (() -> Unit)? = null, onCancel: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = { onCancel?.invoke() },
        title = { Text(title) },
        text = { Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) { content() } },
        confirmButton = {
            if (okLabel != null && onOk != null) {
                TextButton(onClick = onOk) { Text(okLabel, color = c.pri) }
            }
        },
        dismissButton = {
            if (cancelLabel != null && onCancel != null) {
                TextButton(onClick = onCancel) { Text(cancelLabel, color = c.pri) }
            }
        },
        containerColor = c.high
    )
}
