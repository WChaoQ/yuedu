package com.yuedu.reader.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.DownloadTask
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.ImportResultItem
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.PersistedAppState
import com.yuedu.reader.data.PersistedBookRecord
import com.yuedu.reader.data.PersistedFontRecord
import com.yuedu.reader.data.ReaderOptions
import com.yuedu.reader.data.ReaderRepository
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.SnackbarMessage
import com.yuedu.reader.data.StoreLoadResult
import com.yuedu.reader.data.SwitchSettings
import com.yuedu.reader.data.SyncProvider
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.data.ThoughtNote
import com.yuedu.reader.data.WebDavFormState
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.EpubPackageParser
import com.yuedu.reader.engine.ImportService
import com.yuedu.reader.engine.LocalizedEngineException
import com.yuedu.reader.engine.Locator
import com.yuedu.reader.engine.OpenResult
import com.yuedu.reader.engine.ReaderPreferences
import com.yuedu.reader.engine.RealImportService
import com.yuedu.reader.engine.RealReaderEngine
import com.yuedu.reader.engine.SyncBookItem
import com.yuedu.reader.engine.SyncSnapshot
import com.yuedu.reader.engine.WebDavConfig
import com.yuedu.reader.engine.WebDavSyncEngine
import com.yuedu.reader.engine.WebDavSyncResult
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReaderViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ReaderRepository = ReaderRepository(application),
    private val webDavEngine: WebDavSyncEngine = WebDavSyncEngine(),
    private val importService: ImportService = RealImportService(application),
    private val realReaderEngine: RealReaderEngine = RealReaderEngine()
) : AndroidViewModel(application) {

    private var screen = Screen.LIBRARY
    private val backStack = mutableListOf<Screen>()
    private var overlay: OverlayState? = null
    private var snackbar: SnackbarMessage? = null
    private var isReadOnlyMode = false

    private val books = mutableListOf<Book>()
    private val bookFiles = mutableMapOf<String, String>()
    private val bookHashes = mutableMapOf<String, String>()
    private val bookLocators = mutableMapOf<String, Locator>()
    private val bookUpdatedAt = mutableMapOf<String, Long>()
    private val deletedNoteIds = mutableSetOf<String>()
    private val deletedBookHashes = mutableSetOf<String>()

    private var libLoadState: LibraryLoadState = LibraryLoadState.Ready
    private var filter = BookFilter.ALL
    private var searchQuery = ""
    private var selectedBookId = ""
    private var downloadTask: DownloadTask? = null
    private var dlJob: Job? = null

    private val notes = mutableListOf<ThoughtNote>()
    private var noteSearchOpen = false
    private var noteQuery = ""
    private var editingNoteId = ""
    private var editQuote = ""
    private var editNote = ""
    private var deletedNoteCache: ThoughtNote? = null

    private var chapterIndex = 0
    private var currentTocFragment = ""
    private var pageIndex = 0
    private var controlsVisible = false
    private var selectedSentence: String? = null
    private var readerThemeIndex = 0
    private var effectiveThemeIndex = 0
    private var fontIndex = 0
    private var fontSizeSp = 18
    private var lineHeightRatio = 1.9f
    private var isVerticalScroll = false
    private var isDualPage = false

    private var hasAccount = false
    private var syncStatus = SyncStatus.UNSET
    private var syncAtTextRes = R.string.empty_value
    private var webDavEtag: String? = null
    private var fromReadingToSettings = false
    private var webDavForm = WebDavFormState()
    private var switches = SwitchSettings()
    private var translateToolIndex = 0
    private var darkModeIndex = 0
    private val importedFonts = mutableListOf<String>()
    private val importedFontFiles = mutableMapOf<String, String>()
    private var pickedFiles = emptySet<Int>()
    private var importCandidates = emptyList<ImportFileCandidate>()
    private var importResults = emptyList<ImportResultItem>()

    private var snackJob: Job? = null
    private var persistJob: Job? = null
    private var autoSyncJob: Job? = null
    private val currentBook: Book? get() = books.find { it.id == selectedBookId } ?: books.firstOrNull()
    internal var readerSession: BookSession? = null
        private set
    private var sessionPositionJob: Job? = null
    private var sessionSelectionJob: Job? = null

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        restorePersistedState()
        publishUiState()
        if (hasAccount && switches.autoSync && !isReadOnlyMode) {
            scheduleAutoSync()
        }
    }

    private fun restorePersistedState() {
        when (val loadResult = repository.loadState()) {
            StoreLoadResult.NoFile -> {
                isReadOnlyMode = false
            }
            is StoreLoadResult.Corrupt -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Error(loadResult.reason)
                showSnackRes(R.string.snackbar_state_corrupted)
            }
            is StoreLoadResult.VersionTooNew -> {
                isReadOnlyMode = true
                showSnackRes(R.string.snackbar_state_version_newer)
            }
            is StoreLoadResult.Success -> {
                val persisted = loadResult.state
                persisted.books.forEach { rec ->
                    val hasLocalFile = !rec.filePath.isNullOrBlank() && File(rec.filePath).exists()
                    val hydratedBook = if (!hasLocalFile && rec.book.isDownloaded) {
                        rec.book.copy(isDownloaded = false)
                    } else rec.book
                    books += hydratedBook
                    if (!rec.filePath.isNullOrBlank() && hasLocalFile) {
                        bookFiles[hydratedBook.id] = rec.filePath
                    }
                    if (rec.sha256.isNotBlank()) bookHashes[hydratedBook.id] = rec.sha256
                    else bookHashes[hydratedBook.id] = hydratedBook.id
                    rec.locator?.let { bookLocators[hydratedBook.id] = it }
                    bookUpdatedAt[hydratedBook.id] = rec.updatedAt
                }
                notes.addAll(persisted.notes)
                deletedNoteIds.addAll(persisted.deletedNoteIds)
                deletedBookHashes.addAll(persisted.deletedBookHashes)
                persisted.fonts.forEach { font ->
                    if (File(font.filePath).exists()) {
                        importedFonts += font.name
                        importedFontFiles[font.name] = font.filePath
                    }
                }
                readerThemeIndex = persisted.readerThemeIndex
                effectiveThemeIndex = persisted.readerThemeIndex
                fontIndex = persisted.fontIndex.coerceIn(0, importedFonts.size + 1)
                fontSizeSp = persisted.fontSizeSp.coerceIn(14, 26)
                lineHeightRatio = persisted.lineHeightRatio.coerceIn(1.4f, 2.4f)
                isVerticalScroll = persisted.isVerticalScroll
                translateToolIndex = persisted.translateToolIndex
                darkModeIndex = persisted.darkModeIndex
                switches = persisted.switches
                hasAccount = persisted.hasAccount
                webDavEtag = persisted.webDavEtag
                val savedPassword = repository.loadWebDavPassword()
                if (persisted.webDavUrl.isNotBlank() || persisted.webDavUser.isNotBlank()) {
                    webDavForm = webDavForm.copy(
                        url = persisted.webDavUrl,
                        user = persisted.webDavUser,
                        password = savedPassword
                    )
                }
                if (hasAccount) {
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = R.string.just_now
                }
            }
        }
        selectedBookId = books.firstOrNull()?.id.orEmpty()
    }

    private fun schedulePersist() {
        if (repository.isWriteBlocked) return
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(400)
            persistNow()
        }
    }

    private fun scheduleAutoSync() {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            delay(5000)
            if (canRunNetworkTransfer()) {
                syncNow()
            }
        }
    }

    private fun canRunNetworkTransfer(): Boolean {
        if (!repository.isNetworkAvailable()) return false
        if (switches.wifiOnly && !repository.isWifiConnected()) return false
        return true
    }

    /**
     * Persists ALL books (including cloud-only undownloaded books with nullable filePath),
     * deletion tombstones, note & book timestamps, and WebDAV ETag.
     */
    fun persistNow() {
        if (repository.isWriteBlocked) return
        val persistedBooks = books.map { book ->
            PersistedBookRecord(
                book = book,
                filePath = bookFiles[book.id],
                sha256 = bookHashes[book.id].orEmpty().ifBlank { book.sha256 },
                locator = bookLocators[book.id],
                updatedAt = bookUpdatedAt[book.id] ?: book.updatedAt
            )
        }
        val persistedFonts = importedFonts.mapNotNull { name ->
            val path = importedFontFiles[name] ?: return@mapNotNull null
            PersistedFontRecord(name, path)
        }
        repository.saveState(
            PersistedAppState(
                books = persistedBooks,
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toSet(),
                fonts = persistedFonts,
                readerThemeIndex = readerThemeIndex,
                fontIndex = fontIndex,
                fontSizeSp = fontSizeSp,
                lineHeightRatio = lineHeightRatio,
                isVerticalScroll = isVerticalScroll,
                translateToolIndex = translateToolIndex,
                darkModeIndex = darkModeIndex,
                switches = switches,
                hasAccount = hasAccount,
                provider = SyncProvider.WEBDAV,
                webDavUrl = webDavForm.url,
                webDavUser = webDavForm.user,
                webDavEtag = webDavEtag
            )
        )
    }

    fun dispatch(action: ReaderAction) {
        when (action) {
            ReaderAction.Back -> navigateBack()
            ReaderAction.ExitReading -> navigateBack(forceNavigation = true)
            is ReaderAction.PushScreen -> push(action.screen)
            is ReaderAction.SelectTab -> selectTab(action.screen)
            is ReaderAction.OpenBook -> openBook(action.book, action.isWide)
            is ReaderAction.SetOverlay -> overlay = action.overlay
            is ReaderAction.ShowSnackbar -> {
                if (action.textRes != null) {
                    showSnackRes(action.textRes, actionLabel = action.actionLabel, actionKey = action.actionKey)
                } else {
                    action.text?.let { showSnack(it, action.actionLabel, action.actionKey) }
                }
            }
            ReaderAction.HandleSnackbarAction -> handleSnackAction()
            is ReaderAction.SearchBooks -> searchQuery = action.query
            is ReaderAction.SetBookFilter -> setBookFilter(action.filter, action.isWide)
            is ReaderAction.SelectBook -> books.firstOrNull { it.id == action.bookId }?.let { selectedBookId = it.id }
            ReaderAction.ClearBookSearch -> { searchQuery = ""; filter = BookFilter.ALL }
            ReaderAction.RetryLibrary -> libLoadState = LibraryLoadState.Ready
            ReaderAction.RequestImport -> overlay = null
            is ReaderAction.SetImportUris -> setImportUris(action.uris)
            is ReaderAction.ToggleImportFile -> {
                pickedFiles = if (action.index in pickedFiles) pickedFiles - action.index else pickedFiles + action.index
            }
            ReaderAction.ImportSelectedFiles -> performImport()
            is ReaderAction.StartDownload -> startDownload(action.bookId)
            ReaderAction.CancelDownload -> cancelDownload()
            ReaderAction.DeleteCurrentBook -> deleteCurrentBook()
            ReaderAction.StartReading -> startReading()
            ReaderAction.ToggleReaderControls -> {
                if (selectedSentence != null) clearSelection() else controlsVisible = !controlsVisible
            }
            ReaderAction.OpenContents -> { controlsVisible = false; push(Screen.CONTENTS) }
            ReaderAction.ClearSentenceSelection -> clearSelection()
            is ReaderAction.SetDualPage -> applyReaderPreferences(isDualPage = action.enabled)
            is ReaderAction.SyncEffectiveTheme -> {
                if (effectiveThemeIndex != action.effectiveThemeIndex) {
                    effectiveThemeIndex = action.effectiveThemeIndex
                    applyReaderPreferences()
                }
            }
            ReaderAction.CopySelection -> {
                clearSelection()
                showSnackRes(R.string.snackbar_copied)
            }
            ReaderAction.AddSelectionToNotes -> selectedSentence?.let { saveThought(it, "") }
            ReaderAction.TranslateSelection -> Unit // Handled by YueduApp launcher
            ReaderAction.ShareSelection -> Unit // Handled by YueduApp system share Intent
            is ReaderAction.SelectTocItem -> {
                readerSession?.toc?.getOrNull(action.index)?.let { item ->
                    readerSession?.goToTocItem(item)
                }
                controlsVisible = false
                if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex)
                screen = Screen.READING
            }
            is ReaderAction.SetReaderTheme -> {
                readerThemeIndex = action.index
                effectiveThemeIndex = action.index
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetFont -> {
                fontIndex = action.index.coerceIn(0, importedFonts.size + 1)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetFontSize -> {
                fontSizeSp = action.size.coerceIn(14, 26)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetLineHeight -> {
                lineHeightRatio = action.ratio.coerceIn(1.4f, 2.4f)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetVerticalScroll -> {
                isVerticalScroll = action.enabled
                applyReaderPreferences()
                schedulePersist()
            }
            ReaderAction.OpenNoteSearch -> noteSearchOpen = true
            ReaderAction.CloseNoteSearch -> { noteSearchOpen = false; noteQuery = "" }
            ReaderAction.RetryNotes -> Unit
            is ReaderAction.SearchNotes -> noteQuery = action.query
            is ReaderAction.OpenNoteActions -> overlay = OverlayState.NoteActions(action.noteId)
            is ReaderAction.EditNote -> startEditNote(action.note)
            is ReaderAction.SaveThought -> saveThought(action.quote, action.note)
            is ReaderAction.SetThoughtDraft -> {
                val thought = overlay as? OverlayState.ThoughtInput
                if (thought != null) overlay = thought.copy(draft = action.draft)
            }
            is ReaderAction.SetEditedQuote -> editQuote = action.quote
            is ReaderAction.SetEditedNote -> editNote = action.note
            ReaderAction.SaveEditedNote -> saveEditedNote()
            is ReaderAction.DeleteNote -> deleteNote(action.noteId)
            ReaderAction.DiscardThought -> { overlay = null; clearSelection() }
            ReaderAction.DiscardEdit -> {
                overlay = null
                screen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Screen.NOTES
            }
            ReaderAction.SyncNow -> syncNow()
            ReaderAction.ConfirmLogout -> {
                overlay = null
                hasAccount = false
                webDavEtag = null
                syncStatus = SyncStatus.UNSET
                repository.clearWebDavPassword()
                webDavForm = webDavForm.copy(password = "")
                schedulePersist()
            }
            ReaderAction.OpenTranslateSettings -> {
                fromReadingToSettings = true
                push(Screen.SETTINGS)
                openRadioPicker("tr")
            }
            ReaderAction.SaveWebDav -> saveWebDav()
            is ReaderAction.SetWebDavUrl -> webDavForm = webDavForm.copy(url = action.value, errorRes = null)
            is ReaderAction.SetWebDavUser -> webDavForm = webDavForm.copy(user = action.value, errorRes = null)
            is ReaderAction.SetWebDavPassword -> webDavForm = webDavForm.copy(password = action.value, errorRes = null)
            is ReaderAction.SetSwitch -> updateSwitch(action.key, action.enabled)
            is ReaderAction.OpenRadioPicker -> openRadioPicker(action.key)
            is ReaderAction.ApplyRadioChoice -> applyRadioChoice(action.key, action.index)
            is ReaderAction.RemoveImportedFont -> removeImportedFont(action.fontName)
            ReaderAction.RequestImportFont -> Unit // Handled by YueduApp SAF font picker
            is ReaderAction.ImportFontFromUri -> importFontFromUri(action.uri)
        }
        publishUiState()
    }

    fun handleVolumeKeyPage(isNext: Boolean): Boolean {
        if (screen != Screen.READING || !switches.volumeKeyPage) return false
        val session = readerSession ?: return false
        if (isNext) session.nextPage() else session.previousPage()
        return true
    }

    fun onAppBackgrounded() {
        persistJob?.cancel()
        persistNow()
        if (hasAccount && switches.autoSync && !isReadOnlyMode && canRunNetworkTransfer()) {
            syncNow()
        }
    }

    private fun startReading() {
        val targetBookId = selectedBookId
        if (targetBookId.isBlank()) {
            showSnackRes(R.string.snackbar_please_import_epub)
            return
        }
        val filePath = bookFiles[targetBookId]
        if (filePath.isNullOrBlank() || !File(filePath).exists()) {
            showSnackRes(R.string.not_downloaded_cloud)
            return
        }
        closeCurrentSession()
        viewModelScope.launch {
            val sha = bookHashes[targetBookId] ?: targetBookId
            when (val result = realReaderEngine.open(File(filePath), canonicalBookId = sha)) {
                is OpenResult.Success -> {
                    attachSessionAndOpen(targetBookId, result.session)
                    publishUiState()
                }
                is OpenResult.DrmProtected -> {
                    showSnackRes(R.string.import_drm_reason)
                    publishUiState()
                }
                is OpenResult.Corrupt -> {
                    showSnack(result.reason)
                    publishUiState()
                }
            }
        }
    }

    private fun closeCurrentSession() {
        sessionPositionJob?.cancel()
        sessionSelectionJob?.cancel()
        readerSession?.close()
        readerSession = null
    }

    private fun attachSessionAndOpen(bookId: String, session: BookSession) {
        readerSession = session
        session.apply(readerPreferences())
        // Restore locator with userInitiated = false so opening never overwrites newer remote progress!
        bookLocators[bookId]?.let { savedLocator ->
            runCatching { session.goTo(savedLocator, userInitiated = false) }
        }
        sessionPositionJob = viewModelScope.launch {
            session.position.collect { position ->
                chapterIndex = position.chapterIndex
                currentTocFragment = position.locator.fragment
                pageIndex = position.currentPage
                if (position.isUserNavigation) {
                    bookLocators[bookId] = position.locator
                    val now = System.currentTimeMillis()
                    bookUpdatedAt[bookId] = now
                    val pct = (position.progress * 100f).toInt().coerceIn(0, 100)
                    val idx = books.indexOfFirst { it.id == bookId }
                    if (idx >= 0) {
                        val existing = books[idx]
                        val newStatus = when {
                            pct >= 99 -> BookReadingStatus.READ
                            pct > 0 -> BookReadingStatus.IN_PROGRESS
                            else -> existing.status
                        }
                        books[idx] = existing.copy(progressPct = pct, status = newStatus, updatedAt = now)
                    }
                    schedulePersist()
                    scheduleAutoSync()
                }
                publishUiState()
            }
        }
        sessionSelectionJob = viewModelScope.launch {
            session.selection.collect { selection ->
                selectedSentence = selection?.text
                if (selection != null) controlsVisible = false
                publishUiState()
            }
        }
        controlsVisible = false
        push(Screen.READING)
    }

    private fun clearSelection() {
        selectedSentence = null
        readerSession?.clearSelection()
    }

    private fun resolveFontChoice(): Pair<String, String?> = when (fontIndex) {
        1 -> ReaderPreferences.FONT_SANS to null
        in 2..Int.MAX_VALUE -> {
            val fontName = importedFonts.getOrNull(fontIndex - 2)
            val filePath = fontName?.let { importedFontFiles[it] }
            if (fontName != null && !filePath.isNullOrBlank() && File(filePath).exists()) {
                filePath to filePath
            } else {
                ReaderPreferences.FONT_SERIF to null
            }
        }
        else -> ReaderPreferences.FONT_SERIF to null
    }

    private fun readerPreferences(isDualPage: Boolean? = null): ReaderPreferences {
        val (fontKey, fontPath) = resolveFontChoice()
        return ReaderPreferences(
            fontSizeSp = fontSizeSp.toFloat(),
            lineHeightMultiplier = lineHeightRatio,
            isVerticalScroll = isVerticalScroll,
            isDualPage = isDualPage ?: this.isDualPage,
            longPressSelect = switches.longPressSelect,
            fontKey = fontKey,
            fontFilePath = fontPath,
            themeIndex = effectiveThemeIndex
        )
    }

    private fun applyReaderPreferences(isDualPage: Boolean? = null) {
        if (isDualPage != null) this.isDualPage = isDualPage
        readerSession?.apply(readerPreferences(isDualPage))
    }

    private fun createUiState(): ReaderUiState {
        val validBookIds = books.map { it.id }.toSet()
        val filteredBooks = books.filter { book ->
            val matchesSearch = searchQuery.isBlank() || book.title.contains(searchQuery, true) ||
                book.author.contains(searchQuery, true)
            matchesBookFilter(book, filter) && matchesSearch
        }
        val filteredNotes = notes.filter { note ->
            if (note.bookId !in validBookIds) return@filter false
            val title = books.find { it.id == note.bookId }?.title.orEmpty()
            noteQuery.isBlank() || note.quoteText.contains(noteQuery, true) ||
                note.noteText.contains(noteQuery, true) || title.contains(noteQuery, true)
        }
        val libraryState = when (val loadState = libLoadState) {
            LibraryLoadState.Loading -> UiContentState.Loading
            LibraryLoadState.Ready -> if (books.isEmpty()) UiContentState.Empty else UiContentState.Content(books.toList())
            is LibraryLoadState.Error -> UiContentState.Error(loadState.message)
        }
        val notesState = if (filteredNotes.isEmpty()) UiContentState.Empty else UiContentState.Content(filteredNotes)
        val currentPosition = readerSession?.position?.value
        return ReaderUiState(
            screen = screen,
            backStack = backStack.toList(),
            overlay = overlay,
            snackbar = snackbar,
            isReadOnlyMode = isReadOnlyMode,
            books = books.toList(),
            library = libraryState,
            notesContent = notesState,
            filter = filter,
            searchQuery = searchQuery,
            selectedBookId = selectedBookId,
            downloadTask = downloadTask,
            notes = notes.toList(),
            noteSearchOpen = noteSearchOpen,
            noteQuery = noteQuery,
            editingNoteId = editingNoteId,
            editQuote = editQuote,
            editNote = editNote,
            chapterIndex = chapterIndex,
            currentTocFragment = currentTocFragment,
            pageIndex = pageIndex,
            controlsVisible = controlsVisible,
            selectedSentence = selectedSentence,
            readerThemeIndex = readerThemeIndex,
            fontIndex = fontIndex,
            fontSizeSp = fontSizeSp,
            lineHeightRatio = lineHeightRatio,
            isVerticalScroll = isVerticalScroll,
            hasAccount = hasAccount,
            provider = SyncProvider.WEBDAV,
            syncStatus = syncStatus,
            syncAtTextRes = syncAtTextRes,
            fromReadingToSettings = fromReadingToSettings,
            webDavForm = webDavForm,
            switches = switches,
            translateToolIndex = translateToolIndex,
            darkModeIndex = darkModeIndex,
            importedFontPresent = importedFonts.isNotEmpty(),
            importedFonts = importedFonts.toList(),
            importedFontFiles = importedFontFiles.toMap(),
            pickedFiles = pickedFiles.toSet(),
            currentChapterTitle = currentPosition?.chapterTitle.orEmpty(),
            tocItems = readerSession?.toc.orEmpty(),
            readerThemes = ReaderOptions.readerThemes,
            importCandidates = importCandidates,
            importResults = importResults,
            translateTools = ReaderOptions.translateTools,
            darkModes = ReaderOptions.darkModes,
            filteredBooks = filteredBooks,
            filteredNotes = filteredNotes,
            hasAnyNotes = notes.any { it.bookId in validBookIds },
            bookTitles = books.associate { it.id to it.title }
        )
    }

    private fun publishUiState() {
        _uiState.value = createUiState()
    }

    private fun setBookFilter(value: BookFilter, isWide: Boolean) {
        filter = value
        if (isWide) {
            books.firstOrNull { matchesBookFilter(it, value) }?.let { selectedBookId = it.id }
        }
    }

    private fun matchesBookFilter(book: Book, filter: BookFilter): Boolean =
        when (filter) {
            BookFilter.ALL -> book.isDownloaded
            BookFilter.IN_PROGRESS -> book.isDownloaded && book.status == BookReadingStatus.IN_PROGRESS
            BookFilter.UNREAD -> book.isDownloaded && book.status == BookReadingStatus.UNREAD
            BookFilter.READ -> book.isDownloaded && book.status == BookReadingStatus.READ
            BookFilter.NOT_DOWNLOADED -> !book.isDownloaded
        }

    private fun updateSwitch(key: SwitchSettingKey, enabled: Boolean) {
        switches = when (key) {
            SwitchSettingKey.AUTO_SYNC -> switches.copy(autoSync = enabled)
            SwitchSettingKey.AUTO_DOWNLOAD -> switches.copy(autoDownload = enabled)
            SwitchSettingKey.WIFI_ONLY -> switches.copy(wifiOnly = enabled)
            SwitchSettingKey.LONG_PRESS_SELECT -> switches.copy(longPressSelect = enabled)
            SwitchSettingKey.VOLUME_KEY_PAGE -> switches.copy(volumeKeyPage = enabled)
            SwitchSettingKey.KEEP_SCREEN_ON -> switches.copy(keepScreenOn = enabled)
        }
        if (key == SwitchSettingKey.AUTO_DOWNLOAD && enabled && canRunNetworkTransfer()) {
            books.firstOrNull { !it.isDownloaded }?.let { startDownload(it.id) }
        }
        if (key == SwitchSettingKey.LONG_PRESS_SELECT) applyReaderPreferences()
        schedulePersist()
    }

    private fun removeImportedFont(fontName: String) {
        val removedIdx = importedFonts.indexOf(fontName)
        if (removedIdx < 0) return
        importedFonts.removeAt(removedIdx)
        importedFontFiles.remove(fontName)?.let { runCatching { File(it).delete() } }
        val removedFontOptionIdx = removedIdx + 2
        fontIndex = when {
            fontIndex == removedFontOptionIdx -> 0
            fontIndex > removedFontOptionIdx -> fontIndex - 1
            else -> fontIndex
        }
        applyReaderPreferences()
        schedulePersist()
        showSnackRes(R.string.snackbar_font_deleted)
    }

    private fun importFontFromUri(uri: Uri) {
        viewModelScope.launch {
            importService.importFontFromUri(uri)
                .onSuccess { record ->
                    if (importedFonts.any { it.equals(record.name, ignoreCase = true) }) {
                        runCatching { File(record.filePath).delete() }
                        showSnackRes(R.string.snackbar_font_already_imported)
                    } else {
                        importedFonts += record.name
                        importedFontFiles[record.name] = record.filePath
                        schedulePersist()
                        showSnackRes(R.string.snackbar_font_imported, args = listOf(record.name))
                    }
                }
                .onFailure {
                    showSnackRes(R.string.snackbar_font_import_failed)
                }
            publishUiState()
        }
    }

    fun showSnack(text: String, actionLabel: String? = null, actionKey: String? = null) {
        showSnackbarMessage(SnackbarMessage(text = text, actionLabel = actionLabel, actionKey = actionKey))
    }

    private fun showSnackRes(
        textRes: Int,
        args: List<Any> = emptyList(),
        actionLabel: String? = null,
        actionLabelRes: Int? = null,
        actionKey: String? = null
    ) {
        showSnackbarMessage(
            SnackbarMessage(
                textRes = textRes,
                formatArgs = args,
                actionLabel = actionLabel,
                actionLabelRes = actionLabelRes,
                actionKey = actionKey
            )
        )
    }

    private fun showSnackbarMessage(message: SnackbarMessage) {
        snackJob?.cancel()
        snackbar = message
        snackJob = viewModelScope.launch {
            delay(4000)
            snackbar = null
            publishUiState()
        }
    }

    fun handleSnackAction() {
        val action = snackbar?.actionKey ?: return
        snackbar = null
        when (action) {
            "notes" -> selectTab(Screen.NOTES)
            "restore_note" -> deletedNoteCache?.let { n ->
                deletedNoteIds.remove(n.id)
                notes.add(0, n)
                deletedNoteCache = null
                schedulePersist()
            }
            "retry_sync" -> syncNow()
        }
    }

    fun push(target: Screen) {
        backStack.add(screen); screen = target; overlay = null; clearSelection(); snackbar = null
    }

    fun selectTab(target: Screen) {
        fromReadingToSettings = false; backStack.clear(); screen = target; overlay = null
        clearSelection(); controlsVisible = false; snackbar = null
    }

    fun navigateBack(forceNavigation: Boolean = false) {
        when (val ov = overlay) {
            is OverlayState.ThoughtInput -> {
                if (ov.draft.isNotBlank()) overlay = OverlayState.DiscardThoughtConfirm
                else { overlay = null; clearSelection() }
                return
            }
            is OverlayState.DiscardThoughtConfirm, is OverlayState.DiscardEditConfirm -> { overlay = null; return }
            null -> Unit
            else -> { overlay = null; clearSelection(); return }
        }
        if (selectedSentence != null) { clearSelection(); return }
        if (screen == Screen.NOTE_EDIT) {
            val orig = notes.find { it.id == editingNoteId }
            if (orig != null && (editQuote != orig.quoteText || editNote != orig.noteText)) {
                overlay = OverlayState.DiscardEditConfirm; return
            }
        }
        if (screen == Screen.READING && controlsVisible && !forceNavigation) { controlsVisible = false; return }
        if (backStack.isNotEmpty()) {
            screen = backStack.removeAt(backStack.lastIndex)
            controlsVisible = false
            fromReadingToSettings = false
            snackbar = null
        } else if (screen != Screen.LIBRARY) {
            selectTab(Screen.LIBRARY)
        }
    }

    fun openBook(book: Book, isWide: Boolean) {
        selectedBookId = book.id
        if (!isWide) push(Screen.DETAIL)
    }

    fun startDownload(bookId: String) {
        val book = books.find { it.id == bookId } ?: return
        if (!hasAccount) { showSnackRes(R.string.snackbar_enable_sync_first); return }
        if (!repository.isNetworkAvailable()) { showSnackRes(R.string.snackbar_download_no_network); return }
        if (switches.wifiOnly && !repository.isWifiConnected()) { showSnackRes(R.string.snackbar_wifi_required); return }
        if (downloadTask != null) return
        val sha = bookHashes[bookId].orEmpty().ifBlank { book.sha256 }
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val targetFile = File(repository.booksDir, "$sha.epub")

        dlJob = viewModelScope.launch {
            try {
                webDavEngine.downloadBook(config, sha, targetFile).collect { pct ->
                    if (pct < 100) {
                        downloadTask = DownloadTask(bookId, pct)
                    } else {
                        downloadTask = null
                        bookFiles[bookId] = targetFile.absolutePath
                        val idx = books.indexOfFirst { it.id == bookId }
                        if (idx >= 0) books[idx] = books[idx].copy(isDownloaded = true)
                        schedulePersist()
                        showSnackRes(R.string.snackbar_book_downloaded, listOf(book.title))
                    }
                    publishUiState()
                }
            } catch (e: Exception) {
                downloadTask = null
                showSnackRes(R.string.snackbar_download_failed, listOf(e.message ?: ""))
                publishUiState()
            }
        }
    }

    fun cancelDownload() { dlJob?.cancel(); downloadTask = null; showSnackRes(R.string.snackbar_download_cancelled) }

    fun deleteCurrentBook() {
        val b = currentBook ?: return
        overlay = null
        if (readerSession?.bookId == b.id) closeCurrentSession()
        bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
        val hash = bookHashes.remove(b.id) ?: b.sha256
        if (hash.isNotBlank()) deletedBookHashes += hash
        bookLocators.remove(b.id)
        bookUpdatedAt.remove(b.id)
        books.removeAll { it.id == b.id }
        notes.filter { it.bookId == b.id }.forEach { deletedNoteIds += it.id }
        notes.removeAll { it.bookId == b.id }
        selectedBookId = books.firstOrNull()?.id.orEmpty()
        backStack.clear()
        screen = Screen.LIBRARY
        schedulePersist()
        showSnackRes(R.string.snackbar_book_deleted, listOf(b.title))
        if (hasAccount && switches.autoSync && canRunNetworkTransfer()) scheduleAutoSync()
    }

    fun saveThought(quote: String, draft: String) {
        val createdAt = LocalDateTime.now()
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(Locale.getDefault()))
        val newNote = ThoughtNote(
            id = UUID.randomUUID().toString(),
            bookId = selectedBookId,
            time = createdAt,
            quoteText = quote.take(5000),
            noteText = draft.trim(),
            updatedAt = System.currentTimeMillis()
        )
        notes.add(0, newNote)
        overlay = null; clearSelection()
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_thought_saved, actionLabelRes = R.string.view, actionKey = "notes")
    }

    fun startEditNote(note: ThoughtNote) {
        editingNoteId = note.id; editQuote = note.quoteText; editNote = note.noteText; push(Screen.NOTE_EDIT)
    }

    fun saveEditedNote() {
        if (editQuote.isBlank()) { showSnackRes(R.string.snackbar_quote_required); return }
        val idx = notes.indexOfFirst { it.id == editingNoteId }
        if (idx >= 0) {
            notes[idx] = notes[idx].copy(
                quoteText = editQuote,
                noteText = editNote,
                updatedAt = System.currentTimeMillis()
            )
        }
        screen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Screen.NOTES
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_saved)
    }

    fun deleteNote(noteId: String) {
        val target = notes.find { it.id == noteId } ?: return
        deletedNoteCache = target
        deletedNoteIds += noteId
        notes.removeAll { it.id == noteId }
        overlay = null
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_thought_deleted, actionLabelRes = R.string.undo, actionKey = "restore_note")
    }

    fun syncNow() {
        if (!hasAccount) { push(Screen.WEBDAV_FORM); return }
        if (!repository.isNetworkAvailable()) {
            syncStatus = SyncStatus.OFFLINE
            showSnackRes(R.string.snackbar_no_network)
            return
        }
        if (switches.wifiOnly && !repository.isWifiConnected()) {
            showSnackRes(R.string.snackbar_wifi_required)
            return
        }
        syncStatus = SyncStatus.SYNCING
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val conflictTag = getApplication<Application>().getString(R.string.sync_conflict_note_tag)

        viewModelScope.launch {
            val snapshot = SyncSnapshot(
                books = books.map { b ->
                    val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                    SyncBookItem(
                        id = b.id,
                        sha256 = hash,
                        title = b.title,
                        author = b.author,
                        description = b.description,
                        sizeText = b.sizeText,
                        remoteFileName = "$hash.epub",
                        progressPct = b.progressPct,
                        status = b.status,
                        locator = bookLocators[b.id],
                        updatedAt = bookUpdatedAt[b.id] ?: b.updatedAt
                    )
                },
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toSet()
            )
            when (val result = webDavEngine.syncSnapshot(config, snapshot, webDavEtag, conflictTag)) {
                is WebDavSyncResult.Success -> {
                    webDavEtag = result.etag
                    applyMergedSnapshot(result.merged)
                    // Upload any local books that don't yet exist on WebDAV
                    books.forEach { b ->
                        val localPath = bookFiles[b.id]
                        val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                        if (!localPath.isNullOrBlank() && File(localPath).exists() && hash !in deletedBookHashes) {
                            webDavEngine.uploadBook(config, File(localPath), hash)
                        }
                    }
                    // Clean up remote files for deleted books
                    deletedBookHashes.forEach { hash ->
                        webDavEngine.deleteRemoteBook(config, hash)
                    }
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = result.syncedAtRes
                    schedulePersist()
                }
                WebDavSyncResult.AuthExpired -> syncStatus = SyncStatus.AUTH_EXPIRED
                WebDavSyncResult.Offline -> syncStatus = SyncStatus.OFFLINE
                WebDavSyncResult.VersionTooOld -> {
                    syncStatus = SyncStatus.VERSION_OLD
                    isReadOnlyMode = true
                }
                is WebDavSyncResult.Failure -> {
                    syncStatus = SyncStatus.OFFLINE
                    showSnack(result.message)
                }
            }
            publishUiState()
        }
    }

    private fun applyMergedSnapshot(merged: SyncSnapshot) {
        deletedNoteIds.addAll(merged.deletedNoteIds)
        deletedBookHashes.addAll(merged.deletedBookHashes)

        // Remove local books & files that were deleted remotely
        val toRemove = books.filter { (bookHashes[it.id] ?: it.sha256) in deletedBookHashes }
        toRemove.forEach { b ->
            if (readerSession?.bookId == b.id) closeCurrentSession()
            bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
            bookHashes.remove(b.id)
            bookLocators.remove(b.id)
            bookUpdatedAt.remove(b.id)
            books.remove(b)
        }

        // Merge remote book progress and cloud-only entries
        merged.books.forEach { remoteBook ->
            val keyHash = remoteBook.sha256.ifBlank { remoteBook.id }
            if (keyHash in deletedBookHashes) return@forEach
            val existingIdx = books.indexOfFirst {
                (bookHashes[it.id] == keyHash) || it.id == remoteBook.id
            }
            if (existingIdx >= 0) {
                val localId = books[existingIdx].id
                val localTime = bookUpdatedAt[localId] ?: books[existingIdx].updatedAt
                if (remoteBook.updatedAt > localTime) {
                    books[existingIdx] = books[existingIdx].copy(
                        progressPct = remoteBook.progressPct,
                        status = remoteBook.status,
                        updatedAt = remoteBook.updatedAt
                    )
                    remoteBook.locator?.let { bookLocators[localId] = it }
                    bookUpdatedAt[localId] = remoteBook.updatedAt
                }
            } else {
                books += Book(
                    id = keyHash,
                    title = remoteBook.title,
                    author = remoteBook.author,
                    status = remoteBook.status,
                    progressPct = remoteBook.progressPct,
                    sizeText = remoteBook.sizeText,
                    description = remoteBook.description,
                    isDownloaded = false,
                    sha256 = keyHash,
                    updatedAt = remoteBook.updatedAt
                )
                bookHashes[keyHash] = keyHash
                remoteBook.locator?.let { bookLocators[keyHash] = it }
                bookUpdatedAt[keyHash] = remoteBook.updatedAt
            }
        }

        // Replace notes with merged set (already includes conflict copies & excludes tombstones)
        notes.clear()
        notes.addAll(merged.notes.filter { it.id !in deletedNoteIds })
    }

    fun saveWebDav() {
        val f = webDavForm
        webDavForm = f.copy(busy = true, errorRes = null)
        viewModelScope.launch {
            webDavEngine.testWebDav(f.url, f.user, f.password).onSuccess {
                repository.saveWebDavPassword(f.password)
                webDavForm = f.copy(busy = false, errorRes = null)
                hasAccount = true
                syncStatus = SyncStatus.OK
                syncAtTextRes = R.string.just_now
                backStack.clear()
                screen = Screen.SETTINGS
                schedulePersist()
                showSnackRes(R.string.snackbar_sync_enabled)
                if (switches.autoSync && canRunNetworkTransfer()) syncNow()
            }.onFailure {
                val messageRes = (it as? LocalizedEngineException)?.messageRes ?: R.string.sync_connection_failed
                webDavForm = f.copy(busy = false, errorRes = messageRes)
            }
            publishUiState()
        }
    }

    /** Batch import reads metadata only (never allocates heavy BookSession instances). */
    fun performImport() {
        if (pickedFiles.isEmpty()) return
        overlay = OverlayState.Importing
        importService.registerExistingHashes(bookHashes.values.toSet())
        val app = getApplication<Application>()
        viewModelScope.launch {
            val outcome = importService.importFiles(pickedFiles)
            val results = mutableListOf<ImportResultItem>()
            outcome.importedIndices.forEach { index ->
                val file = outcome.importedFiles[index] ?: return@forEach
                val hash = outcome.importedHashes[index] ?: return@forEach
                val openResult = EpubPackageParser.parseMetadataOnly(file)
                if (openResult is EpubPackageParser.ParseResult.Success) {
                    val meta = openResult.book.metadata
                    val title = meta.title.takeIf(String::isNotBlank)
                        ?: file.nameWithoutExtension.ifBlank { app.getString(R.string.import_untitled) }
                    val author = meta.author.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_unknown_author)
                    val description = meta.description.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_local_desc)
                    if (books.none { it.id == hash }) {
                        val now = System.currentTimeMillis()
                        books.add(
                            0,
                            Book(
                                id = hash,
                                title = title,
                                author = author,
                                status = BookReadingStatus.UNREAD,
                                progressPct = 0,
                                sizeText = formatImportedSize(file.length()),
                                description = description,
                                isDownloaded = true,
                                sha256 = hash,
                                updatedAt = now
                            )
                        )
                        bookUpdatedAt[hash] = now
                    }
                    bookFiles[hash] = file.absolutePath
                    bookHashes[hash] = hash
                    selectedBookId = hash
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    results += ImportResultItem(name, app.getString(R.string.import_success_reason), isSuccess = true, isError = false)
                } else {
                    runCatching { file.delete() }
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    val reason = when (openResult) {
                        is EpubPackageParser.ParseResult.DrmProtected -> app.getString(R.string.import_drm_reason)
                        is EpubPackageParser.ParseResult.Corrupt -> openResult.reason
                        is EpubPackageParser.ParseResult.Success -> app.getString(R.string.snackbar_import_failed)
                    }
                    results += ImportResultItem(name, reason, isSuccess = false, isError = true)
                }
            }
            outcome.failures.forEach { (index, reason) ->
                val name = importCandidates.getOrNull(index)?.name ?: "EPUB"
                results += ImportResultItem(name, reason, isSuccess = false, isError = true)
            }
            importResults = results
            schedulePersist()
            if (pickedFiles.size > 1 || outcome.failures.isNotEmpty()) {
                overlay = OverlayState.ImportResult
            } else {
                overlay = null
                showSnackRes(if (outcome.importedIndices.isNotEmpty()) R.string.snackbar_book_imported else R.string.snackbar_import_failed)
            }
            publishUiState()
        }
    }

    fun setImportUris(uris: List<Uri>) {
        viewModelScope.launch {
            importCandidates = importService.candidatesFromUris(uris)
            pickedFiles = emptySet()
            importResults = emptyList()
            overlay = if (importCandidates.isEmpty()) null else OverlayState.FilePicker
            if (importCandidates.isEmpty()) showSnackRes(R.string.snackbar_no_epub_selected)
            publishUiState()
        }
    }

    private fun formatImportedSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) "%.1f MB".format(mb) else "${bytes / 1024L} KB"
    }

    fun openRadioPicker(key: String) {
        val (title, opts, cur) = when (key) {
            "tr" -> Triple(R.string.setting_translate_tool, ReaderOptions.translateTools, translateToolIndex)
            "dark" -> Triple(R.string.setting_dark_mode, ReaderOptions.darkModes, darkModeIndex)
            else -> return
        }
        overlay = OverlayState.RadioPicker(key, title, opts, cur)
    }

    fun applyRadioChoice(key: String, index: Int) {
        when (key) {
            "tr" -> {
                translateToolIndex = index
                schedulePersist()
                if (fromReadingToSettings && backStack.isNotEmpty()) {
                    overlay = null; fromReadingToSettings = false
                    screen = backStack.removeAt(backStack.lastIndex)
                    if (index > 0) showSnackRes(R.string.snackbar_translate_tool_updated)
                    return
                }
            }
            "dark" -> {
                darkModeIndex = index
                schedulePersist()
            }
        }
        overlay = null
    }

    override fun onCleared() {
        persistJob?.cancel()
        autoSyncJob?.cancel()
        persistNow()
        closeCurrentSession()
        super.onCleared()
    }
}
