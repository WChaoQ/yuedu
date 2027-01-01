package com.yuedu.reader.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import com.yuedu.reader.ui.theme.LocalSharedTransitionScope
import com.yuedu.reader.ui.theme.YueduMotion
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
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
import com.yuedu.reader.data.NavRoute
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
                        val launched = launchTranslation(
                            context = context,
                            quote = quote,
                            toolIndex = vm.uiState.value.translateToolIndex,
                            chooserTitle = translateLabel
                        )
                        if (launched) {
                            vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_requested))
                        } else {
                            vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_unavailable))
                        }
                        vm.dispatch(ReaderAction.ClearSentenceSelection)
                    }
                }
                else -> vm.dispatch(action)
            }
        }
    }
    YueduAppScreen(state, actions, readerSession = vm.readerSession)
}

@OptIn(ExperimentalSharedTransitionApi::class)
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
            state.contentsVisible || state.isOpeningBook ||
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

                val topTabs = setOf(Screen.LIBRARY, Screen.NOTES, Screen.SETTINGS)
                val navBackStack = remember(state.backStack, state.screen, state.selectedBookId) {
                    (state.backStack + state.screen).map { scr ->
                        if (scr == Screen.DETAIL) NavRoute.Detail(state.selectedBookId)
                        else NavRoute.Page(scr)
                    }
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.fillMaxSize()) {
                        SharedTransitionLayout(
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                NavDisplay(
                                    backStack = navBackStack,
                                    onBack = { actions.dispatch(ReaderAction.Back) },
                                    modifier = Modifier.fillMaxSize(),
                                    transitionSpec = {
                                        val from = (initialState.key as? NavRoute)?.screen
                                        val to = (targetState.key as? NavRoute)?.screen
                                        val isTabSwitch = from in topTabs && to in topTabs
                                        val involvesSharedCover = from == Screen.DETAIL || to == Screen.DETAIL
                                        val involvesReading = from == Screen.READING || to == Screen.READING
                                        when {
                                            isTabSwitch -> {
                                                fadeIn(YueduMotion.emphasizedEnter(YueduMotion.CrossfadeMs)) togetherWith
                                                    fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs))
                                            }
                                            involvesSharedCover || involvesReading -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.SharedAxisEnterMs)) { it / 12 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.SharedAxisExitMs)) { -it / 16 })
                                            }
                                            else -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ScreenEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.ScreenEnterMs)) { it / 6 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.ScreenExitMs)) { -it / 12 })
                                            }
                                        }
                                    },
                                    popTransitionSpec = {
                                        val from = (initialState.key as? NavRoute)?.screen
                                        val to = (targetState.key as? NavRoute)?.screen
                                        val involvesSharedCover = from == Screen.DETAIL || to == Screen.DETAIL
                                        val involvesReading = from == Screen.READING || to == Screen.READING
                                        when {
                                            involvesSharedCover || involvesReading -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.SharedAxisEnterMs)) { -it / 12 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.SharedAxisExitMs)) { it / 16 })
                                            }
                                            else -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ScreenEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.ScreenEnterMs)) { -it / 12 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.ScreenExitMs)) { it / 6 })
                                            }
                                        }
                                    },
                                    predictivePopTransitionSpec = { _ ->
                                        val from = (initialState.key as? NavRoute)?.screen
                                        val to = (targetState.key as? NavRoute)?.screen
                                        val involvesSharedCover = from == Screen.DETAIL || to == Screen.DETAIL
                                        val involvesReading = from == Screen.READING || to == Screen.READING
                                        when {
                                            involvesSharedCover || involvesReading -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.SharedAxisEnterMs)) { -it / 12 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.SharedAxisExitMs)) { it / 16 })
                                            }
                                            else -> {
                                                (fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ScreenEnterMs)) +
                                                    slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.ScreenEnterMs)) { -it / 12 }) togetherWith
                                                    (fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)) +
                                                        slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.ScreenExitMs)) { it / 6 })
                                            }
                                        }
                                    },
                                    entryProvider = entryProvider {
                                        entry<NavRoute.Page> { route ->
                                            ReaderDestination(route.screen, state, actions, isPhone, isWide, readerSession, detailBookId = null)
                                        }
                                        entry<NavRoute.Detail> { route ->
                                            ReaderDestination(Screen.DETAIL, state, actions, isPhone, isWide, readerSession, detailBookId = route.bookId)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBottomBar,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = fadeIn(YueduMotion.emphasizedEnter(360)) +
                            slideInVertically(YueduMotion.slideOffsetEnter(360)) { it / 2 },
                        exit = fadeOut(YueduMotion.emphasizedExit(300)) +
                            slideOutVertically(YueduMotion.slideOffsetExit(300)) { it / 2 }
                    ) {
                        YueduBottomNavigationBar(state, actions)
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
    readerSession: BookSession?,
    detailBookId: String? = null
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
            BookDetailScreen(state, actions, showBack = true, isWideCard = false, bookId = detailBookId)
        }

        Screen.READING -> ReaderScreen(state, actions, readerSession, isWide)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun YueduNavigationRail(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationRail(
        modifier = Modifier.width(96.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility),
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


private const val GOOGLE_TRANSLATE_PACKAGE = "com.google.android.apps.translate"

/**
 * Auto-detects an installed translation app supporting ACTION_PROCESS_TEXT,
 * preferring Google Translate when available.
 */
fun findTranslator(context: Context): ComponentName? {
    val intent = Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain")
    val pm = context.packageManager
    return runCatching {
        pm.queryIntentActivities(intent, 0)
            .filter {
                val label = it.loadLabel(pm).toString()
                val pkg = it.activityInfo.packageName
                "translat" in pkg.lowercase() || "翻译" in label || "translat" in label.lowercase()
            }
            .minByOrNull { if (it.activityInfo.packageName == GOOGLE_TRANSLATE_PACKAGE) 0 else 1 }
            ?.let { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
    }.getOrNull()
}

/**
 * Multi-tier translation launcher:
 * - 0 (自动): tries findTranslator() component via PROCESS_TEXT, then ACTION_TRANSLATE, then web Translate.
 * - 1 (Google 翻译): tries Google Translate directly, then auto-detected translator, then web Translate.
 * - 2 (系统翻译 / 共享): tries ACTION_TRANSLATE -> ACTION_PROCESS_TEXT -> ACTION_SEND chooser.
 */
private fun launchTranslation(
    context: Context,
    quote: String,
    toolIndex: Int,
    chooserTitle: String
): Boolean {
    val pm = context.packageManager

    fun tryStart(intent: Intent): Boolean =
        runCatching {
            if (intent.component != null || intent.resolveActivity(pm) != null) {
                context.startActivity(intent)
                true
            } else false
        }.getOrDefault(false)

    fun tryChooser(intent: Intent): Boolean =
        runCatching {
            if (intent.resolveActivity(pm) != null) {
                context.startActivity(Intent.createChooser(intent, chooserTitle))
                true
            } else false
        }.getOrDefault(false)

    if (toolIndex == 1) {
        val gProcess = Intent(Intent.ACTION_PROCESS_TEXT).apply {
            type = "text/plain"
            `package` = GOOGLE_TRANSLATE_PACKAGE
            putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
            putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
        }
        if (tryStart(gProcess)) return true

        val gSend = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            `package` = GOOGLE_TRANSLATE_PACKAGE
            putExtra(Intent.EXTRA_TEXT, quote)
        }
        if (tryStart(gSend)) return true
    }

    if (toolIndex == 0 || toolIndex == 1) {
        findTranslator(context)?.let { comp ->
            val autoIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
                type = "text/plain"
                component = comp
                putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
                putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
            }
            if (tryStart(autoIntent)) return true
        }
    }

    val translateIntent = Intent(Intent.ACTION_TRANSLATE).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, quote)
    }
    if (tryChooser(translateIntent)) return true

    if (toolIndex != 2) {
        val encoded = Uri.encode(quote.take(2000))
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://translate.google.com/?sl=auto&tl=zh-CN&text=$encoded")
        )
        if (tryStart(webIntent)) return true
    }

    val processIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
        putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
    }
    if (tryChooser(processIntent)) return true

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, quote)
    }
    return tryChooser(sendIntent)
}
