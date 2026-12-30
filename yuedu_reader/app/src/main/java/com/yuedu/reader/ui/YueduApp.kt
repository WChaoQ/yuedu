package com.yuedu.reader.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.yuedu.reader.R
import com.yuedu.reader.data.Screen
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.ui.components.OverlayHost
import com.yuedu.reader.ui.screens.BookDetailScreen
import com.yuedu.reader.ui.screens.ContentsScreen
import com.yuedu.reader.ui.screens.FontsScreen
import com.yuedu.reader.ui.screens.LibraryScreen
import com.yuedu.reader.ui.screens.NoteEditScreen
import com.yuedu.reader.ui.screens.NotesScreen
import com.yuedu.reader.ui.screens.ReaderScreen
import com.yuedu.reader.ui.screens.SettingsScreen
import com.yuedu.reader.ui.screens.WebDavFormScreen
import com.yuedu.reader.ui.theme.YueduTheme
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.inv
import com.yuedu.reader.ui.theme.invPri
import com.yuedu.reader.ui.theme.mid
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onInv
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun YueduApp(vm: ReaderViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shareQuoteLabel = stringResource(R.string.share_quote)
    val translateLabel = stringResource(R.string.translate)

    // System SAF file picker — zero broad storage permissions required
    val epubPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            vm.dispatch(ReaderAction.SetImportUris(uris))
        }
    }

    // System SAF font picker for real TTF/OTF imports
    val fontPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.dispatch(ReaderAction.ImportFontFromUri(uri))
        }
    }

    val actions = remember(vm, context, epubPickerLauncher, fontPickerLauncher, shareQuoteLabel, translateLabel) {
        ReaderActions { action ->
            when (action) {
                ReaderAction.RequestImport -> {
                    epubPickerLauncher.launch(arrayOf("application/epub+zip", "application/octet-stream"))
                }
                ReaderAction.RequestImportFont -> {
                    fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream"))
                }
                ReaderAction.ShareSelection -> {
                    val quote = vm.uiState.value.selectedSentence
                    if (!quote.isNullOrBlank()) {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, quote)
                        }
                        val chooser = Intent.createChooser(sendIntent, shareQuoteLabel)
                        runCatching { context.startActivity(chooser) }
                            .onFailure { vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_share_unavailable)) }
                        vm.dispatch(ReaderAction.ClearSentenceSelection)
                    }
                }
                ReaderAction.TranslateSelection -> {
                    val quote = vm.uiState.value.selectedSentence
                    if (!quote.isNullOrBlank()) {
                        if (vm.uiState.value.translateToolIndex <= 0) {
                            vm.dispatch(ReaderAction.SetOverlay(com.yuedu.reader.data.OverlayState.NoTranslateTool))
                        } else {
                            val processIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
                                putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
                            }
                            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, quote)
                            }
                            val launched = runCatching {
                                if (processIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(Intent.createChooser(processIntent, translateLabel))
                                } else {
                                    context.startActivity(Intent.createChooser(fallbackIntent, translateLabel))
                                }
                            }.isSuccess
                            if (launched) {
                                vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_requested))
                            } else {
                                vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_unavailable))
                            }
                            vm.dispatch(ReaderAction.ClearSentenceSelection)
                        }
                    }
                }
                else -> vm.dispatch(action)
            }
        }
    }
    YueduAppScreen(state, actions, readerSession = vm.readerSession)
}

@Composable
fun YueduAppScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    modifier: Modifier = Modifier,
    readerSession: BookSession? = null
) {
    val state = uiState
    YueduTheme(darkModeSetting = state.darkModeIndex) {
        val c = MaterialTheme.colorScheme
        val canPop = state.overlay != null || state.selectedSentence != null ||
            state.controlsVisible || state.backStack.isNotEmpty() || state.screen != Screen.LIBRARY
        BackHandler(enabled = canPop) { actions.dispatch(ReaderAction.Back) }

        BoxWithConstraints(modifier = modifier.fillMaxSize().background(c.bg)) {
            val isPhone = maxWidth < 600.dp
            val isRail = maxWidth >= 600.dp
            val isWide = maxWidth >= 840.dp
            val isTop = state.screen in listOf(Screen.LIBRARY, Screen.NOTES, Screen.SETTINGS)
            val showBottomBar = isPhone && isTop
            val showRail = isRail && state.screen !in listOf(Screen.READING, Screen.NOTE_EDIT)

            Row(Modifier.fillMaxSize()) {
                if (showRail) YueduNavigationRail(state, actions)

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .then(if (state.screen != Screen.READING) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                ) {
                    Column(Modifier.fillMaxSize()) {
                        NavDisplay(
                            backStack = state.backStack + state.screen,
                            onBack = { actions.dispatch(ReaderAction.Back) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            entryProvider = entryProvider {
                                Screen.entries.forEach { destination ->
                                    addEntryProvider(destination) {
                                        ReaderDestination(destination, state, actions, isPhone, isWide, readerSession)
                                    }
                                }
                            }
                        )
                        if (showBottomBar) YueduBottomNavigationBar(state, actions)
                    }

                    OverlayHost(state, actions)

                    val snack = state.snackbar
                    if (snack != null) {
                        val snackText = snack.textRes?.let { stringResource(it, *snack.formatArgs.toTypedArray()) }
                            ?: snack.text.orEmpty()
                        val snackActionLabel = snack.actionLabelRes?.let { stringResource(it) } ?: snack.actionLabel
                        val bottomPad = when {
                            showBottomBar && state.screen == Screen.LIBRARY && state.books.isNotEmpty() -> 152.dp
                            showBottomBar -> 88.dp
                            state.screen == Screen.DETAIL -> 104.dp
                            else -> 32.dp
                        }
                        Snackbar(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp, 0.dp, 16.dp, bottomPad)
                                .fillMaxWidth().widthIn(max = 560.dp),
                            action = snackActionLabel?.let { label ->
                                {
                                    TextButton(onClick = { actions.dispatch(ReaderAction.HandleSnackbarAction) }) {
                                        Text(label, color = c.invPri, fontWeight = FontWeight.Medium)
                                    }
                                }
                            },
                            containerColor = c.inv,
                            contentColor = c.onInv,
                            actionContentColor = c.invPri,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(snackText, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderDestination(
    destination: Screen,
    state: ReaderUiState,
    actions: ReaderActions,
    isPhone: Boolean,
    isWide: Boolean,
    readerSession: BookSession?
) {
    when (destination) {
        Screen.LIBRARY -> if (isWide && state.books.isNotEmpty()) {
            LibraryDetailScaffold(state, actions)
        } else {
            LibraryScreen(state, actions, isPhone, isWide = false, columns = if (isPhone) 3 else 4)
        }

        Screen.DETAIL -> if (isWide) {
            LibraryDetailScaffold(state, actions)
        } else {
            BookDetailScreen(state, actions, showBack = true, isWideCard = false)
        }

        Screen.READING -> ReaderScreen(state, actions, readerSession, isWide)
        Screen.CONTENTS -> ContentsScreen(state, actions)
        Screen.NOTES -> NotesScreen(state, actions, isWide)
        Screen.NOTE_EDIT -> NoteEditScreen(state, actions)
        Screen.SETTINGS -> SettingsScreen(state, actions)
        Screen.SYNC_SETUP, Screen.WEBDAV_FORM -> WebDavFormScreen(state, actions)
        Screen.FONTS -> FontsScreen(state, actions)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun LibraryDetailScaffold(state: ReaderUiState, actions: ReaderActions) {
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())
    ListDetailPaneScaffold(
        directive = directive,
        value = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = PaneAdaptedValue.Expanded,
            tertiary = PaneAdaptedValue.Hidden
        ),
        listPane = { LibraryScreen(state, actions, isPhone = false, isWide = true, columns = 4) },
        detailPane = { BookDetailScreen(state, actions, showBack = false, isWideCard = true) }
    )
}

private data class NavItem(val screen: Screen, val labelRes: Int, val icon: ImageVector)
private val navItems = listOf(
    NavItem(Screen.NOTES, R.string.nav_notes, Icons.AutoMirrored.Filled.Notes),
    NavItem(Screen.LIBRARY, R.string.nav_library, Icons.AutoMirrored.Filled.LibraryBooks),
    NavItem(Screen.SETTINGS, R.string.nav_settings, Icons.Default.Settings)
)

@Composable
private fun YueduBottomNavigationBar(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = c.mid,
        tonalElevation = 0.dp
    ) {
        navItems.forEach { item ->
            val label = stringResource(item.labelRes)
            NavigationBarItem(
                selected = state.isNavigationItemSelected(item.screen),
                onClick = { actions.dispatch(ReaderAction.SelectTab(item.screen)) },
                icon = { Icon(item.icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.onSc,
                    selectedTextColor = c.on,
                    indicatorColor = c.sc,
                    unselectedIconColor = c.variant,
                    unselectedTextColor = c.variant
                )
            )
        }
    }
}

@Composable
private fun YueduNavigationRail(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationRail(
        modifier = Modifier.width(96.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.statusBars),
        containerColor = c.mid,
        header = {
            FloatingActionButton(
                onClick = { actions.dispatch(ReaderAction.RequestImport) },
                shape = RoundedCornerShape(16.dp),
                containerColor = c.sc,
                contentColor = c.onSc,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, stringResource(R.string.import_books))
            }
        }
    ) {
        navItems.forEach { item ->
            val label = stringResource(item.labelRes)
            NavigationRailItem(
                selected = state.isNavigationItemSelected(item.screen),
                onClick = { actions.dispatch(ReaderAction.SelectTab(item.screen)) },
                icon = { Icon(item.icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = c.onSc,
                    selectedTextColor = c.on,
                    indicatorColor = c.sc,
                    unselectedIconColor = c.variant,
                    unselectedTextColor = c.variant
                )
            )
        }
    }
}

private fun ReaderUiState.isNavigationItemSelected(itemScreen: Screen): Boolean =
    screen == itemScreen ||
        (itemScreen == Screen.LIBRARY && screen == Screen.DETAIL) ||
        (itemScreen == Screen.SETTINGS && screen in listOf(Screen.FONTS, Screen.SYNC_SETUP, Screen.WEBDAV_FORM))
