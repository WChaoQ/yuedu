package com.yuedu.reader.ui
import kotlin.math.roundToInt

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Observer
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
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
import com.yuedu.reader.engine.BookMetadata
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
import com.yuedu.reader.engine.TypefaceFactory
import com.yuedu.reader.engine.WebDavConfig
import com.yuedu.reader.engine.WebDavSyncEngine
import com.yuedu.reader.engine.WebDavSyncResult
import com.yuedu.reader.work.BookDownloadWorker
import com.yuedu.reader.work.ReaderWork
import com.yuedu.reader.work.SyncStateMapper
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
private fun WorkManager.observeUniqueWork(name: String): Flow<List<WorkInfo>?> = callbackFlow<List<WorkInfo>?> {
    val liveData = getWorkInfosForUniqueWorkLiveData(name)
    val observer = Observer<List<WorkInfo>?> { trySend(it) }
    liveData.observeForever(observer)
    awaitClose { liveData.removeObserver(observer) }
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun WorkManager.observeWorkByTag(tag: String): Flow<List<WorkInfo>?> = callbackFlow<List<WorkInfo>?> {
    val liveData = getWorkInfosByTagLiveData(tag)
    val observer = Observer<List<WorkInfo>?> { trySend(it) }
    liveData.observeForever(observer)
    awaitClose { liveData.removeObserver(observer) }
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun WorkManager.observeWork(id: UUID): Flow<WorkInfo?> = callbackFlow<WorkInfo?> {
    val liveData = getWorkInfoByIdLiveData(id)
    val observer = Observer<WorkInfo?> { trySend(it) }
    liveData.observeForever(observer)
    awaitClose { liveData.removeObserver(observer) }
}

private val persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

class ReaderViewModel private constructor(
    application: Application,
    private val repository: ReaderRepository = ReaderRepository(application),
    private val webDavEngine: WebDavSyncEngine = WebDavSyncEngine(),
    private val importService: ImportService = RealImportService(application),
    private val realReaderEngine: RealReaderEngine = RealReaderEngine(),
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    constructor(application: Application, savedStateHandle: SavedStateHandle) : this(
        application = application,
        repository = ReaderRepository(application),
        webDavEngine = WebDavSyncEngine(),
        importService = RealImportService(application),
        realReaderEngine = RealReaderEngine(),
        savedStateHandle = savedStateHandle
    )

    private var screen = savedStateHandle.get<String>(KEY_SCREEN)
        ?.let { runCatching { Screen.valueOf(it) }.getOrNull() }
        ?: Screen.LIBRARY
    private val backStack = mutableListOf<Screen>()
    private var overlay: OverlayState? = null
    private var snackbar: SnackbarMessage? = null
    private var isReadOnlyMode = false

    private val books = mutableListOf<Book>()
    private val bookFiles = mutableMapOf<String, String>()
    private val bookCovers = mutableMapOf<String, String>()
    private val collapsedTocRows = mutableSetOf<Int>()
    private val bookHashes = mutableMapOf<String, String>()
    private val bookLocators = mutableMapOf<String, Locator>()
    private val bookUpdatedAt = mutableMapOf<String, Long>()
    private val bookProgressUpdatedAt = mutableMapOf<String, Long>()
    private val deletedNoteIds = mutableSetOf<String>()
    private val deletedBookHashes = mutableMapOf<String, Long>()
    private val uploadedBookHashes = mutableSetOf<String>()
    private val deletedRemoteBookHashes = mutableSetOf<String>()
    private val pendingRemoteProgress = mutableMapOf<String, SyncBookItem>()

    private var libLoadState: LibraryLoadState = LibraryLoadState.Loading
    private var filter = BookFilter.ALL
    private var searchQuery = ""
    private var selectedBookId = savedStateHandle.get<String>(KEY_SELECTED_BOOK_ID).orEmpty()
    private var downloadTask: DownloadTask? = null
    private var downloadWorkName: String? = null
    private var downloadWorkId: UUID? = null
    private var downloadMonitorJob: Job? = null
    private var lastObservedBackgroundSyncId: UUID? = null

    private val notes = mutableListOf<ThoughtNote>()
    private var noteSearchOpen = false
    private var noteQuery = ""
    private var editingNoteId = ""
    private var editQuote = ""
    private var editNote = ""
    private var deletedNoteCache: ThoughtNote? = null

    private var chapterIndex = 0
    private var currentTocFragment = ""
    private var currentCharOffset = 0
    private var pageIndex = savedStateHandle[KEY_PAGE_INDEX] ?: 0
    private var controlsVisible = false
    private var contentsVisible = false
    private var isNavigatingToToc = false
    private var tocNavigationJob: Job? = null
    private var lastIsWide = false
    private var isOpeningBook = false
    private var showOpeningIndicator = false
    private var openingStageText = ""
    private var openBookJob: Job? = null
    private var openIndicatorJob: Job? = null
    private var selectedSentence: String? = null
    private var readerThemeIndex = 0
    private var effectiveThemeIndex = 0
    private var fontIndex = 0
    private var fontSizeSp = ReaderOptions.FONT_SIZE_DEFAULT_SP
    private var lineHeightRatio = ReaderOptions.LINE_HEIGHT_DEFAULT
    private var isVerticalScroll = true
    private var isDualPage = false

    private var hasAccount = false
    private var stateLoaded = false
    private var resumeReadingAfterRestore = false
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

    private var persistJob: Job? = null
    private var autoSyncJob: Job? = null
    private var syncJob: Job? = null
    private var pendingSyncAgain = false
    private var syncRetryCount = 0
    private val currentBook: Book? get() = books.find { it.id == selectedBookId }
    internal var readerSession: BookSession? = null
        private set
    private var sessionPositionJob: Job? = null
    private var sessionSelectionJob: Job? = null

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        TypefaceFactory.registerBuiltInFont(
            getApplication(),
            ReaderPreferences.FONT_SOURCE_HAN_SERIF,
            R.font.source_han_serif_cn_regular
        )
        publishUiState()
        viewModelScope.launch {
            val (loadResult, savedPassword) = withContext(Dispatchers.IO) {
                val res = repository.loadState()
                val pw = if (res is StoreLoadResult.Success && res.state.hasAccount) {
                    repository.loadWebDavPassword()
                } else ""
                res to pw
            }
            applyRestoredState(loadResult, savedPassword)
            publishUiState()
            if (resumeReadingAfterRestore) {
                resumeReadingAfterRestore = false
                startReading()
            }
            observeBackgroundSync()
            restoreActiveDownload()
            if (hasAccount && switches.autoSync && !isReadOnlyMode) {
                scheduleAutoSync()
            }
        }
    }

    private fun applyRestoredState(loadResult: StoreLoadResult, savedPassword: String) {
        when (loadResult) {
            StoreLoadResult.NoFile -> {
                isReadOnlyMode = false
                libLoadState = LibraryLoadState.Ready
            }
            is StoreLoadResult.Corrupt -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Error(loadResult.reason)
                showSnackRes(R.string.snackbar_state_corrupted)
            }
            is StoreLoadResult.VersionTooNew -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Ready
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
                    val hash = rec.sha256.ifBlank { hydratedBook.id }
                    val coverFile = coverFileFor(hash)
                    if (coverFile.exists()) {
                        bookCovers[hydratedBook.id] = coverFile.absolutePath
                    }
                    if (rec.sha256.isNotBlank()) bookHashes[hydratedBook.id] = rec.sha256
                    else bookHashes[hydratedBook.id] = hydratedBook.id
                    rec.locator?.let { bookLocators[hydratedBook.id] = it }
                    bookUpdatedAt[hydratedBook.id] = rec.updatedAt
                    bookProgressUpdatedAt[hydratedBook.id] = rec.progressUpdatedAt
                }
                notes.addAll(persisted.notes)
                deletedNoteIds.addAll(persisted.deletedNoteIds)
                deletedBookHashes.putAll(persisted.deletedBookHashes)
                uploadedBookHashes.addAll(persisted.uploadedBookHashes)
                deletedRemoteBookHashes.addAll(persisted.deletedRemoteBookHashes)
                persisted.fonts.forEach { font ->
                    if (File(font.filePath).exists()) {
                        importedFonts += font.name
                        importedFontFiles[font.name] = font.filePath
                    }
                }
                readerThemeIndex = persisted.readerThemeIndex
                effectiveThemeIndex = persisted.readerThemeIndex
                fontIndex = persisted.fontIndex.coerceIn(0, importedFonts.size + 1)
                fontSizeSp = persisted.fontSizeSp.coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP)
                lineHeightRatio = persisted.lineHeightRatio.coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX)
                isVerticalScroll = persisted.isVerticalScroll
                translateToolIndex = persisted.translateToolIndex
                darkModeIndex = persisted.darkModeIndex
                switches = persisted.switches
                hasAccount = persisted.hasAccount
                webDavEtag = persisted.webDavEtag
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
                isReadOnlyMode = false
                libLoadState = LibraryLoadState.Ready
                if (loadResult.recoveredFromBackup) {
                    showSnackRes(R.string.snackbar_recovered_from_backup)
                }
            }
        }
        val restoredBookId = savedStateHandle.get<String>(KEY_SELECTED_BOOK_ID)
        selectedBookId = books.firstOrNull { it.id == restoredBookId }?.id ?: books.firstOrNull()?.id.orEmpty()
        if (savedStateHandle.get<String>(KEY_LOCATOR_BOOK_ID) == selectedBookId) {
            Locator.deserialize(savedStateHandle.get(KEY_READING_LOCATOR))
                ?.let { bookLocators[selectedBookId] = it }
        }
        resumeReadingAfterRestore = savedStateHandle.get<String>(KEY_SCREEN) == Screen.READING.name &&
            selectedBookId.isNotBlank() && !bookFiles[selectedBookId].isNullOrBlank()
        if (resumeReadingAfterRestore) {
            screen = Screen.LIBRARY
            backStack.clear()
        }
        stateLoaded = true
    }


    private fun coverFileFor(hash: String): File {
        val dir = File(getApplication<Application>().filesDir, "covers").apply { mkdirs() }
        return File(dir, "$hash.img")
    }

    private fun saveCoverIfPresent(bookId: String, hash: String, meta: BookMetadata) {
        val bytes = meta.coverBytes ?: return
        runCatching {
            val f = coverFileFor(hash)
            f.writeBytes(bytes)
            bookCovers[bookId] = f.absolutePath
        }
    }

    private fun deleteCoverIfPresent(bookId: String, hash: String) {
        bookCovers.remove(bookId)?.let { path -> runCatching { File(path).delete() } }
        if (hash.isNotBlank()) runCatching { coverFileFor(hash).delete() }
    }

    private fun ensureCover(bookId: String) {
        if (bookCovers.containsKey(bookId)) return
        val filePath = bookFiles[bookId] ?: return
        val hash = bookHashes[bookId].orEmpty().ifBlank { bookId }
        val existing = coverFileFor(hash)
        if (existing.exists()) {
            bookCovers[bookId] = existing.absolutePath
            publishUiState()
            return
        }
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                val file = File(filePath)
                if (!file.exists()) return@withContext null
                val parsed = EpubPackageParser.parseMetadataOnly(file)
                val bytes = (parsed as? EpubPackageParser.ParseResult.Success)?.book?.metadata?.coverBytes
                    ?: return@withContext null
                runCatching {
                    val f = coverFileFor(hash)
                    f.writeBytes(bytes)
                    f.absolutePath
                }.getOrNull()
            }
            if (saved != null) {
                bookCovers[bookId] = saved
                publishUiState()
            }
        }
    }

    private fun expandActiveTocAncestors() {
        val toc = readerSession?.tocState?.value ?: readerSession?.toc.orEmpty()
        if (toc.isEmpty()) return
        val activeIdx = toc.indexOfLast { item ->
            item.index < chapterIndex ||
                (item.index == chapterIndex && item.charOffset <= currentCharOffset)
        }.coerceAtLeast(0)
        var targetLevel = toc[activeIdx].level
        for (i in activeIdx - 1 downTo 0) {
            if (toc[i].level < targetLevel) {
                collapsedTocRows.remove(i)
                targetLevel = toc[i].level
                if (targetLevel == 0) break
            }
        }
    }

    private fun schedulePersist() {
        if (!stateLoaded || repository.isWriteBlocked) return
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(400)
            val snapshot = buildPersistedSnapshot()
            val seq = repository.nextWriteSeq()
            withContext(Dispatchers.IO) {
                repository.saveState(snapshot, seq)
            }
        }
    }

    private fun scheduleAutoSync(delayMs: Long = AUTO_SYNC_THROTTLE_MS) {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        if (autoSyncJob?.isActive == true) return // Throttle: keep existing scheduled sync instead of resetting
        autoSyncJob = viewModelScope.launch {
            delay(delayMs)
            autoSyncJob = null
            if (canRunNetworkTransfer()) {
                syncNow()
            }
        }
    }

    private fun scheduleSyncRetryBackoff() {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        val exp = syncRetryCount.coerceAtMost(4)
        val backoffMs = (30_000L shl exp).coerceAtMost(300_000L)
        syncRetryCount++
        scheduleAutoSync(backoffMs)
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
    private fun buildPersistedSnapshot(): PersistedAppState {
        val persistedBooks = books.map { book ->
            val progTs = bookProgressUpdatedAt[book.id] ?: book.progressUpdatedAt
            PersistedBookRecord(
                book = book.copy(progressUpdatedAt = progTs),
                filePath = bookFiles[book.id],
                sha256 = bookHashes[book.id].orEmpty().ifBlank { book.sha256 },
                locator = bookLocators[book.id],
                addedAt = book.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[book.id] ?: book.updatedAt),
                updatedAt = bookUpdatedAt[book.id] ?: book.updatedAt,
                progressUpdatedAt = progTs
            )
        }
        val persistedFonts = importedFonts.mapNotNull { name ->
            val path = importedFontFiles[name] ?: return@mapNotNull null
            PersistedFontRecord(name, path)
        }
        return PersistedAppState(
            books = persistedBooks,
            notes = notes.toList(),
            deletedNoteIds = deletedNoteIds.toSet(),
            deletedBookHashes = deletedBookHashes.toMap(),
            uploadedBookHashes = uploadedBookHashes.toSet(),
            deletedRemoteBookHashes = deletedRemoteBookHashes.toSet(),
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
    }

    fun persistNow() {
        if (!stateLoaded || repository.isWriteBlocked) return
        val snapshot = buildPersistedSnapshot()
        val seq = repository.nextWriteSeq()
        persistenceScope.launch {
            repository.saveState(snapshot, seq)
        }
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
            ReaderAction.DismissSnackbar -> {
                snackbar = null
                publishUiState()
            }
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
            ReaderAction.OpenContents -> { expandActiveTocAncestors(); controlsVisible = false; contentsVisible = true }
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
            is ReaderAction.ToggleTocRow -> {
                if (action.index in collapsedTocRows) collapsedTocRows.remove(action.index)
                else collapsedTocRows.add(action.index)
            }
            is ReaderAction.SelectTocItem -> {
                val session = readerSession
                val tocList = session?.tocState?.value ?: session?.toc.orEmpty()
                val item = tocList.getOrNull(action.index)
                controlsVisible = false
                if (item != null && session != null) {
                    tocNavigationJob?.cancel()
                    isNavigatingToToc = true
                    tocNavigationJob = viewModelScope.launch {
                        val navResult = session.goToTocItemSuspending(item)
                        isNavigatingToToc = false
                        when (navResult) {
                            is com.yuedu.reader.engine.NavResult.Arrived -> {
                                contentsVisible = false
                            }
                            is com.yuedu.reader.engine.NavResult.Failed -> {
                                contentsVisible = false
                                showSnack(navResult.reason)
                            }
                        }
                        publishUiState()
                    }
                } else {
                    isNavigatingToToc = false
                    contentsVisible = false
                }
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
                fontSizeSp = action.size.coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetLineHeight -> {
                lineHeightRatio = action.ratio.coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX)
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
                uploadedBookHashes.clear()
                deletedRemoteBookHashes.clear()
                ReaderWork.cancelBackgroundSync(getApplication())
                ReaderWork.cancelDownloads(getApplication())
                downloadMonitorJob?.cancel()
                downloadMonitorJob = null
                downloadWorkName = null
                downloadWorkId = null
                downloadTask = null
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
            is ReaderAction.OpenFootnote -> openFootnote(action.href, action.chapterIndex, action.label)
            is ReaderAction.ConfirmRemoteProgressJump -> confirmRemoteProgressJump(action.bookId)
            is ReaderAction.DismissRemoteProgressJump -> dismissRemoteProgressJump(action.bookId)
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
        if (!stateLoaded || repository.isWriteBlocked) return
        val shouldSync = hasAccount && switches.autoSync && !isReadOnlyMode
        if (shouldSync) {
            autoSyncJob?.cancel()
            syncJob?.cancel()
            syncJob = null
            pendingSyncAgain = false
        }
        val snapshot = buildPersistedSnapshot()
        val seq = repository.nextWriteSeq()
        persistenceScope.launch {
            if (repository.saveState(snapshot, seq) && shouldSync && snapshot.hasAccount && snapshot.switches.autoSync) {
                ReaderWork.enqueueBackgroundSync(getApplication(), snapshot.switches.wifiOnly)
            }
        }
    }

    private fun observeBackgroundSync() {
        viewModelScope.launch {
            WorkManager.getInstance(getApplication())
                .observeUniqueWork(ReaderWork.BACKGROUND_SYNC)
                .filterNotNull()
                .collect { infos ->
                    val completed = infos.lastOrNull { it.state == WorkInfo.State.SUCCEEDED } ?: return@collect
                    if (completed.id == lastObservedBackgroundSyncId) return@collect
                    lastObservedBackgroundSyncId = completed.id
                    val loaded = withContext(Dispatchers.IO) { repository.loadState() }
                    if (loaded !is StoreLoadResult.Success || !hasAccount) return@collect
                    val synced = loaded.state
                    applyMergedSnapshot(SyncStateMapper.snapshot(synced))
                    webDavEtag = synced.webDavEtag
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = R.string.just_now
                    uploadedBookHashes.clear()
                    uploadedBookHashes.addAll(synced.uploadedBookHashes)
                    deletedRemoteBookHashes.clear()
                    deletedRemoteBookHashes.addAll(synced.deletedRemoteBookHashes)
                    synced.books.forEach { record ->
                        val file = record.filePath?.takeIf { File(it).isFile } ?: return@forEach
                        val hash = record.sha256.ifBlank { record.book.sha256 }
                        val localBook = books.firstOrNull {
                            (bookHashes[it.id] ?: it.sha256) == hash || it.id == record.book.id
                        } ?: return@forEach
                        bookFiles[localBook.id] = file
                        if (!localBook.isDownloaded) {
                            val index = books.indexOf(localBook)
                            books[index] = localBook.copy(isDownloaded = true)
                        }
                    }
                    publishUiState()
                }
        }
    }

    private fun restoreActiveDownload() {
        viewModelScope.launch {
            val active = WorkManager.getInstance(getApplication())
                .observeWorkByTag(ReaderWork.DOWNLOAD_TAG)
                .filterNotNull()
                .first()
                .firstOrNull { !it.state.isFinished } ?: return@launch
            val bookId = active.tags.firstNotNullOfOrNull { tag ->
                tag.takeIf { it.startsWith(ReaderWork.DOWNLOAD_BOOK_TAG) }
                    ?.removePrefix(ReaderWork.DOWNLOAD_BOOK_TAG)
            } ?: return@launch
            val sha = active.tags.firstNotNullOfOrNull { tag ->
                tag.takeIf { it.startsWith(ReaderWork.DOWNLOAD_SHA_TAG) }
                    ?.removePrefix(ReaderWork.DOWNLOAD_SHA_TAG)
            } ?: return@launch
            if (books.none { it.id == bookId }) return@launch
            downloadWorkName = "yuedu-download-$sha"
            downloadTask = DownloadTask(
                bookId,
                active.progress.getInt(BookDownloadWorker.PROGRESS, 0)
            )
            observeDownloadWork(active.id, bookId)
            publishUiState()
        }
    }

    private fun cancelOpeningBook() {
        openIndicatorJob?.cancel()
        openIndicatorJob = null
        openBookJob?.cancel()
        openBookJob = null
        isOpeningBook = false
        showOpeningIndicator = false
        openingStageText = ""
    }

    private fun startReading() {
        if (isOpeningBook || openBookJob?.isActive == true) return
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
        controlsVisible = false
        contentsVisible = false
        isOpeningBook = true
        showOpeningIndicator = false
        openingStageText = getApplication<Application>().getString(R.string.reader_opening)
        push(Screen.READING)
        publishUiState()

        openIndicatorJob?.cancel()
        openIndicatorJob = viewModelScope.launch {
            delay(200)
            if (isOpeningBook) {
                showOpeningIndicator = true
                publishUiState()
            }
        }

        openBookJob = viewModelScope.launch {
            val sha = bookHashes[targetBookId] ?: targetBookId
            val result = realReaderEngine.open(
                bookFile = File(filePath),
                canonicalBookId = sha,
                onStage = { stage ->
                    if (isOpeningBook) {
                        openingStageText = stage
                        publishUiState()
                    }
                }
            )
            openIndicatorJob?.cancel()
            openIndicatorJob = null
            if (!isOpeningBook) {
                // User backed out while opening — discard session cleanly
                if (result is OpenResult.Success) result.session.close()
                return@launch
            }
            isOpeningBook = false
            showOpeningIndicator = false
            openingStageText = ""
            when (result) {
                is OpenResult.Success -> {
                    attachSessionAndOpen(targetBookId, result.session, pushReading = false)
                    publishUiState()
                }
                is OpenResult.DrmProtected -> {
                    if (screen == Screen.READING && backStack.isNotEmpty()) {
                        screen = backStack.removeAt(backStack.lastIndex)
                    }
                    showSnackRes(R.string.import_drm_reason)
                    publishUiState()
                }
                is OpenResult.Corrupt -> {
                    if (screen == Screen.READING && backStack.isNotEmpty()) {
                        screen = backStack.removeAt(backStack.lastIndex)
                    }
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

    private fun attachSessionAndOpen(bookId: String, session: BookSession, pushReading: Boolean = true) {
        collapsedTocRows.clear()
        readerSession = session
        session.apply(readerPreferences())
        // Restore locator with userInitiated = false so opening never overwrites newer remote progress!
        bookLocators[bookId]?.let { savedLocator ->
            runCatching { session.goTo(savedLocator, userInitiated = false) }
        }
        sessionPositionJob = viewModelScope.launch {
            session.position.collect { position ->
                val chapterChanged = chapterIndex != position.chapterIndex
                chapterIndex = position.chapterIndex
                currentTocFragment = position.locator.fragment
                currentCharOffset = position.locator.charOffset
                pageIndex = position.currentPage
                savedStateHandle[KEY_SELECTED_BOOK_ID] = bookId
                savedStateHandle[KEY_PAGE_INDEX] = pageIndex
                savedStateHandle[KEY_LOCATOR_BOOK_ID] = bookId
                savedStateHandle[KEY_READING_LOCATOR] = position.locator.serialize()
                if (position.isUserNavigation) {
                    bookLocators[bookId] = position.locator
                    val now = System.currentTimeMillis()
                    bookUpdatedAt[bookId] = now
                    bookProgressUpdatedAt[bookId] = now
                    val pct = (position.progress * 100f).roundToInt().coerceIn(0, 100)
                    val idx = books.indexOfFirst { it.id == bookId }
                    if (idx >= 0) {
                        val existing = books[idx]
                        val newStatus = when {
                            pct >= 99 -> BookReadingStatus.READ
                            pct > 0 -> BookReadingStatus.IN_PROGRESS
                            else -> existing.status
                        }
                        if (existing.progressPct != pct || existing.status != newStatus) {
                            books[idx] = existing.copy(
                                progressPct = pct,
                                status = newStatus,
                                updatedAt = now,
                                progressUpdatedAt = now
                            )
                        } else {
                            books[idx] = existing.copy(progressUpdatedAt = now)
                        }
                    }
                    schedulePersist()
                    scheduleAutoSync()
                }
                // Only rebuild full ReaderUiState when chapter changes or TOC/controls are visible;
                // high-frequency vertical scroll offsets are read directly from session.position.
                if (chapterChanged || contentsVisible || controlsVisible) {
                    publishUiState()
                }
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
        contentsVisible = false
        if (pushReading) push(Screen.READING)
    }

    private fun clearSelection() {
        selectedSentence = null
        readerSession?.clearSelection()
    }

    private fun resolveFontChoice(): Pair<String, String?> = when (fontIndex) {
        1 -> ReaderPreferences.FONT_SOURCE_HAN_SERIF to null
        in 2..Int.MAX_VALUE -> {
            val fontName = importedFonts.getOrNull(fontIndex - 2)
            val filePath = fontName?.let { importedFontFiles[it] }
            if (fontName != null && !filePath.isNullOrBlank() && File(filePath).exists()) {
                filePath to filePath
            } else {
                ReaderPreferences.FONT_SYSTEM to null
            }
        }
        else -> ReaderPreferences.FONT_SYSTEM to null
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
        val toc = readerSession?.tocState?.value ?: readerSession?.toc.orEmpty()
        val tocRows = mutableListOf<TocRow>()
        var skipBelowLevel = -1
        toc.forEachIndexed { i, item ->
            if (skipBelowLevel >= 0) {
                if (item.level > skipBelowLevel) return@forEachIndexed
                skipBelowLevel = -1
            }
            val hasChildren = i + 1 < toc.size && toc[i + 1].level > item.level
            val expanded = i !in collapsedTocRows
            tocRows += TocRow(i, item, hasChildren, expanded)
            if (!expanded) skipBelowLevel = item.level
        }
        return ReaderUiState(
            navigation = ReaderNavigationState(
                screen = screen,
                backStack = backStack.toList(),
                fromReadingToSettings = fromReadingToSettings
            ),
            libraryState = LibraryUiState(
                books = books.toList(),
                library = libraryState,
                filter = filter,
                searchQuery = searchQuery,
                selectedBookId = selectedBookId,
                downloadTask = downloadTask,
                filteredBooks = filteredBooks,
                bookTitles = books.associate { it.id to it.title },
                bookCovers = bookCovers.toMap()
            ),
            notesState = NotesUiState(
                content = notesState,
                notes = notes.toList(),
                noteSearchOpen = noteSearchOpen,
                noteQuery = noteQuery,
                editingNoteId = editingNoteId,
                editQuote = editQuote,
                editNote = editNote,
                filteredNotes = filteredNotes,
                hasAnyNotes = notes.any { it.bookId in validBookIds }
            ),
            readingState = ReadingUiState(
                chapterIndex = chapterIndex,
                currentTocFragment = currentTocFragment,
                currentCharOffset = currentCharOffset,
                pageIndex = pageIndex,
                controlsVisible = controlsVisible,
                contentsVisible = contentsVisible,
                isNavigatingToToc = isNavigatingToToc,
                isOpeningBook = isOpeningBook,
                showOpeningIndicator = showOpeningIndicator,
                openingStageText = openingStageText,
                selectedSentence = selectedSentence,
                readerThemeIndex = readerThemeIndex,
                fontIndex = fontIndex,
                fontSizeSp = fontSizeSp,
                lineHeightRatio = lineHeightRatio,
                isVerticalScroll = isVerticalScroll,
                currentChapterTitle = currentPosition?.chapterTitle.orEmpty(),
                tocItems = toc,
                tocRows = tocRows,
                readerThemes = ReaderOptions.readerThemes
            ),
            settingsState = SettingsUiState(
                hasAccount = hasAccount,
                provider = SyncProvider.WEBDAV,
                syncStatus = syncStatus,
                syncAtTextRes = syncAtTextRes,
                webDavForm = webDavForm,
                switches = switches,
                translateToolIndex = translateToolIndex,
                darkModeIndex = darkModeIndex,
                importedFontPresent = importedFonts.isNotEmpty(),
                importedFonts = importedFonts.toList(),
                importedFontFiles = importedFontFiles.toMap(),
                translateTools = ReaderOptions.translateTools,
                darkModes = ReaderOptions.darkModes
            ),
            overlay = overlay,
            snackbar = snackbar,
            isReadOnlyMode = isReadOnlyMode,
            pickedFiles = pickedFiles.toSet(),
            importCandidates = importCandidates,
            importResults = importResults
        )
    }

    private fun publishUiState() {
        _uiState.value = createUiState()
        if (stateLoaded) {
            savedStateHandle[KEY_SCREEN] = screen.name
            savedStateHandle[KEY_SELECTED_BOOK_ID] = selectedBookId
            savedStateHandle[KEY_PAGE_INDEX] = pageIndex
            savedStateHandle[KEY_LOCATOR_BOOK_ID] = selectedBookId
            val locator = readerSession
                ?.takeIf { it.bookId == selectedBookId }
                ?.position?.value?.locator
                ?: bookLocators[selectedBookId]
            savedStateHandle[KEY_READING_LOCATOR] = locator?.serialize()
        }
    }

    private fun setBookFilter(value: BookFilter, isWide: Boolean) {
        lastIsWide = isWide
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
            SwitchSettingKey.DYNAMIC_COLOR -> switches.copy(useDynamicColor = enabled)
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
        snackbar = message
        publishUiState()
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
        cancelOpeningBook(); clearSelection(); controlsVisible = false; contentsVisible = false; snackbar = null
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
        if (screen == Screen.READING && isOpeningBook) {
            cancelOpeningBook()
            if (backStack.isNotEmpty()) screen = backStack.removeAt(backStack.lastIndex)
            return
        }
        if (screen == Screen.READING && contentsVisible && !forceNavigation) { contentsVisible = false; return }
        if (screen == Screen.READING && controlsVisible && !forceNavigation) { controlsVisible = false; return }
        if (backStack.isNotEmpty()) {
            screen = backStack.removeAt(backStack.lastIndex)
            controlsVisible = false
            contentsVisible = false
            fromReadingToSettings = false
            snackbar = null
        } else if (screen != Screen.LIBRARY) {
            selectTab(Screen.LIBRARY)
        }
    }

    fun openBook(book: Book, isWide: Boolean) {
        lastIsWide = isWide
        selectedBookId = book.id
        ensureCover(book.id)
        if (!isWide) push(Screen.DETAIL)
    }

    fun startDownload(bookId: String) {
        val book = books.find { it.id == bookId } ?: return
        if (!hasAccount) { showSnackRes(R.string.snackbar_enable_sync_first); return }
        if (!repository.isNetworkAvailable()) { showSnackRes(R.string.snackbar_download_no_network); return }
        if (switches.wifiOnly && !repository.isWifiConnected()) { showSnackRes(R.string.snackbar_wifi_required); return }
        if (downloadTask != null) return
        val sha = bookHashes[bookId].orEmpty().ifBlank { book.sha256 }
        val (uniqueName, request) = try {
            ReaderWork.enqueueDownload(
                context = getApplication(),
                bookId = bookId,
                sha256 = sha,
                wifiOnly = switches.wifiOnly
            )
        } catch (error: Exception) {
            showSnackRes(R.string.snackbar_download_failed, listOf(error.message.orEmpty()))
            publishUiState()
            return
        }
        downloadWorkName = uniqueName
        downloadTask = DownloadTask(bookId, 0)
        publishUiState()

        downloadMonitorJob?.cancel()
        downloadMonitorJob = viewModelScope.launch {
            val workManager = WorkManager.getInstance(getApplication())
            val infos = workManager.observeUniqueWork(uniqueName)
                .filterNotNull()
                .first { workInfos -> workInfos.any { it.id == request.id || !it.state.isFinished } }
            val info = infos.firstOrNull { !it.state.isFinished }
                ?: infos.firstOrNull { it.id == request.id }
                ?: return@launch
            observeDownloadWork(info.id, bookId)
        }
    }

    private fun observeDownloadWork(id: UUID, bookId: String) {
        if (downloadWorkId == id && downloadMonitorJob?.isActive == true) return
        downloadWorkId = id
        downloadMonitorJob = viewModelScope.launch {
            WorkManager.getInstance(getApplication()).observeWork(id)
                .takeWhile { info ->
                    if (info == null) return@takeWhile true
                    if (!info.state.isFinished) {
                        downloadTask = DownloadTask(
                            bookId,
                            info.progress.getInt(BookDownloadWorker.PROGRESS, 0)
                        )
                        publishUiState()
                        true
                    } else {
                        downloadTask = null
                        downloadWorkName = null
                        downloadWorkId = null
                        when (info.state) {
                            WorkInfo.State.SUCCEEDED -> {
                                val path = info.outputData.getString(BookDownloadWorker.FILE_PATH)
                                if (!path.isNullOrBlank() && File(path).isFile) {
                                    bookFiles[bookId] = path
                                    val index = books.indexOfFirst { it.id == bookId }
                                    if (index >= 0) books[index] = books[index].copy(isDownloaded = true)
                                    ensureCover(bookId)
                                    schedulePersist()
                                    showSnackRes(
                                        R.string.snackbar_book_downloaded,
                                        listOf(books.getOrNull(index)?.title.orEmpty())
                                    )
                                }
                            }
                            WorkInfo.State.FAILED -> showSnackRes(
                                R.string.snackbar_download_failed,
                                listOf(info.outputData.getString(BookDownloadWorker.ERROR).orEmpty())
                            )
                            WorkInfo.State.CANCELLED -> Unit
                            else -> Unit
                        }
                        publishUiState()
                        false
                    }
                }
                .collect { }
        }
    }

    fun cancelDownload(showMessage: Boolean = true) {
        val uniqueName = downloadWorkName
        downloadWorkName = null
        downloadMonitorJob?.cancel()
        downloadMonitorJob = null
        downloadWorkId = null
        if (uniqueName != null) ReaderWork.cancelDownload(getApplication(), uniqueName)
        downloadTask = null
        if (showMessage) showSnackRes(R.string.snackbar_download_cancelled)
        publishUiState()
    }

    fun deleteCurrentBook() {
        val b = currentBook ?: return
        overlay = null
        if (downloadTask?.bookId == b.id) cancelDownload(showMessage = false)
        if (readerSession?.bookId == b.id) closeCurrentSession()
        bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
        val hash = bookHashes.remove(b.id) ?: b.sha256
        deleteCoverIfPresent(b.id, hash)
        if (hash.isNotBlank()) {
            deletedBookHashes[hash] = System.currentTimeMillis()
            uploadedBookHashes.remove(hash)
            deletedRemoteBookHashes.remove(hash)
        }
        bookLocators.remove(b.id)
        bookUpdatedAt.remove(b.id)
        bookProgressUpdatedAt.remove(b.id)
        pendingRemoteProgress.remove(b.id)
        books.removeAll { it.id == b.id }
        notes.filter { it.bookId == b.id }.forEach { deletedNoteIds += it.id }
        notes.removeAll { it.bookId == b.id }
        selectedBookId = if (lastIsWide) books.firstOrNull()?.id.orEmpty() else ""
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
        if (syncJob?.isActive == true) {
            pendingSyncAgain = true
            return
        }
        ReaderWork.cancelBackgroundSync(getApplication())
        syncStatus = SyncStatus.SYNCING
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val conflictTag = getApplication<Application>().getString(R.string.sync_conflict_note_tag)

        syncJob = viewModelScope.launch {
            val sentNoteHashes = notes.associate { it.id to it.contentHash() }
            val snapshot = SyncSnapshot(
                books = books.map { b ->
                    val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                    val progTs = bookProgressUpdatedAt[b.id] ?: b.progressUpdatedAt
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
                        updatedAt = bookUpdatedAt[b.id] ?: b.updatedAt,
                        addedAt = b.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[b.id] ?: b.updatedAt),
                        progressUpdatedAt = progTs
                    )
                },
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toMap()
            )
            when (val result = webDavEngine.syncSnapshot(config, snapshot, webDavEtag, conflictTag)) {
                is WebDavSyncResult.Success -> {
                    syncRetryCount = 0
                    webDavEtag = result.etag
                    applyMergedSnapshot(result.merged, sentNoteHashes)
                    var failedBookOps = 0
                    // Upload only alive local books that have not already been uploaded
                    books.forEach { b ->
                        val localPath = bookFiles[b.id]
                        val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                        val delAt = deletedBookHashes[hash]
                        val alive = delAt == null || (b.addedAt.takeIf { it > 0L } ?: b.updatedAt) >= delAt
                        if (!localPath.isNullOrBlank() && File(localPath).exists() && alive && hash !in uploadedBookHashes) {
                            val uploadRes = webDavEngine.uploadBook(config, File(localPath), hash)
                            if (uploadRes.isSuccess) {
                                uploadedBookHashes.add(hash)
                                deletedRemoteBookHashes.remove(hash)
                            } else {
                                failedBookOps++
                            }
                        }
                    }
                    // Clean up remote files only for tombstones not yet deleted remotely
                    val aliveHashes = books.map { bookHashes[it.id].orEmpty().ifBlank { it.sha256 } }.toSet()
                    deletedBookHashes.forEach { (hash, _) ->
                        if (hash !in aliveHashes && hash !in deletedRemoteBookHashes) {
                            val delRes = webDavEngine.deleteRemoteBook(config, hash)
                            if (delRes.isSuccess) {
                                deletedRemoteBookHashes.add(hash)
                                uploadedBookHashes.remove(hash)
                            } else {
                                failedBookOps++
                            }
                        }
                    }
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = result.syncedAtRes
                    if (failedBookOps > 0) {
                        showSnackRes(R.string.snackbar_sync_partial_failure, listOf(failedBookOps))
                    }
                    schedulePersist()
                }
                WebDavSyncResult.AuthExpired -> syncStatus = SyncStatus.AUTH_EXPIRED
                WebDavSyncResult.Offline -> {
                    syncStatus = SyncStatus.OFFLINE
                    scheduleSyncRetryBackoff()
                }
                WebDavSyncResult.VersionTooOld -> {
                    syncStatus = SyncStatus.VERSION_OLD
                    isReadOnlyMode = true
                }
                is WebDavSyncResult.Failure -> {
                    syncStatus = SyncStatus.OFFLINE
                    showSnack(result.message)
                    scheduleSyncRetryBackoff()
                }
            }
            publishUiState()
            if (pendingSyncAgain) {
                pendingSyncAgain = false
                if (hasAccount && canRunNetworkTransfer()) {
                    syncJob = null
                    syncNow()
                }
            }
        }
    }

    private fun applyMergedSnapshot(
        merged: SyncSnapshot,
        sentNoteHashes: Map<String, String> = emptyMap()
    ) {
        deletedNoteIds.addAll(merged.deletedNoteIds)
        merged.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }

        // Remove local books & files only when deletion tombstone is strictly newer than addedAt
        val toRemove = books.filter { b ->
            val hash = bookHashes[b.id] ?: b.sha256
            val delAt = deletedBookHashes[hash]
            val addedAt = b.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[b.id] ?: b.updatedAt)
            delAt != null && delAt > addedAt
        }
        toRemove.forEach { b ->
            if (readerSession?.bookId == b.id) closeCurrentSession()
            bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
            val removedHash = bookHashes.remove(b.id) ?: b.sha256
            deleteCoverIfPresent(b.id, removedHash)
            bookLocators.remove(b.id)
            bookUpdatedAt.remove(b.id)
            bookProgressUpdatedAt.remove(b.id)
            pendingRemoteProgress.remove(b.id)
            books.remove(b)
        }

        // Merge remote book metadata & reading progress independently using progressUpdatedAt
        merged.books.forEach { remoteBook ->
            val keyHash = remoteBook.sha256.ifBlank { remoteBook.id }
            val delAt = deletedBookHashes[keyHash]
            val remoteAddedAt = remoteBook.addedAt.takeIf { it > 0L } ?: remoteBook.updatedAt
            if (delAt != null && delAt > remoteAddedAt) return@forEach
            val existingIdx = books.indexOfFirst {
                (bookHashes[it.id] == keyHash) || it.id == remoteBook.id
            }
            if (existingIdx >= 0) {
                val existing = books[existingIdx]
                val localId = existing.id
                val localMetaTime = bookUpdatedAt[localId] ?: existing.updatedAt
                val localProgTime = bookProgressUpdatedAt[localId] ?: existing.progressUpdatedAt
                val isActivelyReadingThisBook = screen == Screen.READING && selectedBookId == localId
                val progDiff = kotlin.math.abs(remoteBook.progressPct - existing.progressPct)

                if (remoteBook.progressUpdatedAt > localProgTime) {
                    if (isActivelyReadingThisBook && progDiff >= REMOTE_PROGRESS_PROMPT_THRESHOLD_PCT && remoteBook.locator != null) {
                        pendingRemoteProgress[localId] = remoteBook
                        if (overlay == null) {
                            overlay = OverlayState.RemoteProgressConfirm(
                                bookId = localId,
                                bookTitle = existing.title,
                                localProgressPct = existing.progressPct,
                                remoteProgressPct = remoteBook.progressPct
                            )
                        }
                    } else {
                        books[existingIdx] = books[existingIdx].copy(
                            progressPct = remoteBook.progressPct,
                            status = remoteBook.status,
                            progressUpdatedAt = remoteBook.progressUpdatedAt
                        )
                        remoteBook.locator?.let { bookLocators[localId] = it }
                        bookProgressUpdatedAt[localId] = remoteBook.progressUpdatedAt
                    }
                }
                if (remoteBook.updatedAt > localMetaTime) {
                    books[existingIdx] = books[existingIdx].copy(updatedAt = remoteBook.updatedAt)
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
                    addedAt = remoteAddedAt,
                    updatedAt = remoteBook.updatedAt,
                    progressUpdatedAt = remoteBook.progressUpdatedAt
                )
                bookHashes[keyHash] = keyHash
                remoteBook.locator?.let { bookLocators[keyHash] = it }
                bookUpdatedAt[keyHash] = remoteBook.updatedAt
                bookProgressUpdatedAt[keyHash] = remoteBook.progressUpdatedAt
            }
        }

        // P0 fix: re-merge against CURRENT live local notes so edits/additions made while
        // the network sync was in flight are never wiped.
        val liveLocalSnapshot = com.yuedu.reader.engine.SyncSnapshot(
            notes = notes.toList(),
            deletedNoteIds = deletedNoteIds.toSet()
        )
        val finalNotesMerged = com.yuedu.reader.engine.SyncMergeEngine.mergeSnapshots(
            local = liveLocalSnapshot,
            remote = merged
        )
        val uploadedIds = merged.notes.map { it.id }.toSet()
        notes.clear()
        notes.addAll(
            finalNotesMerged.notes
                .filter { it.id !in deletedNoteIds }
                .map { note ->
                    val currentHash = note.contentHash()
                    val sentHash = sentNoteHashes[note.id]
                    val editedWhileInFlight = sentHash != null && sentHash != currentHash
                    if (!editedWhileInFlight && note.id in uploadedIds) {
                        note.copy(baseContentHash = currentHash)
                    } else {
                        note
                    }
                }
        )
    }

    private fun openFootnote(href: String, chapterIdx: Int, label: String) {
        val session = readerSession ?: return
        viewModelScope.launch {
            val blocks = session.resolveFootnote(href, chapterIdx)
            if (readerSession !== session) return@launch
            val content = blocks
                ?.joinToString("\n\n") { it.plainText.trim() }
                ?.takeIf(String::isNotBlank)
                ?: return@launch
            overlay = OverlayState.Footnote(title = label, content = content)
            publishUiState()
        }
    }

    private fun confirmRemoteProgressJump(bookId: String) {
        overlay = null
        val remoteBook = pendingRemoteProgress.remove(bookId) ?: return
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(
                progressPct = remoteBook.progressPct,
                status = remoteBook.status,
                progressUpdatedAt = remoteBook.progressUpdatedAt
            )
            bookProgressUpdatedAt[bookId] = remoteBook.progressUpdatedAt
        }
        remoteBook.locator?.let { loc ->
            bookLocators[bookId] = loc
            if (selectedBookId == bookId) {
                readerSession?.goTo(loc, userInitiated = false)
            }
        }
        schedulePersist()
    }

    private fun dismissRemoteProgressJump(bookId: String) {
        overlay = null
        pendingRemoteProgress.remove(bookId)
        val now = System.currentTimeMillis()
        bookProgressUpdatedAt[bookId] = now
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(progressUpdatedAt = now)
        }
        schedulePersist()
    }

    fun saveWebDav() {
        val f = webDavForm
        webDavForm = f.copy(busy = true, errorRes = null)
        viewModelScope.launch {
            webDavEngine.testWebDav(f.url, f.user, f.password).onSuccess {
                val passwordSaved = withContext(Dispatchers.IO) {
                    repository.saveWebDavPassword(f.password)
                }
                if (!passwordSaved) {
                    webDavForm = f.copy(busy = false, errorRes = R.string.sync_credential_save_failed)
                    publishUiState()
                    return@launch
                }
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
        // Only register currently downloaded books as existing so cloud-only or re-imported books succeed
        val downloadedHashes = books.filter { it.isDownloaded }
            .map { bookHashes[it.id].orEmpty().ifBlank { it.sha256 } }
            .toSet()
        importService.registerExistingHashes(downloadedHashes)
        val app = getApplication<Application>()
        viewModelScope.launch {
            val outcome = importService.importFiles(pickedFiles)
            val results = mutableListOf<ImportResultItem>()
            var importedAny = false
            outcome.importedIndices.forEach { index ->
                val file = outcome.importedFiles[index] ?: return@forEach
                val hash = outcome.importedHashes[index] ?: return@forEach
                val parsedPair = withContext(Dispatchers.IO) {
                    val res = EpubPackageParser.parseMetadataOnly(file)
                    if (res is EpubPackageParser.ParseResult.Success) {
                        val coverPath = res.book.metadata.coverBytes?.let { bytes ->
                            runCatching {
                                val f = coverFileFor(hash)
                                f.writeBytes(bytes)
                                f.absolutePath
                            }.getOrNull()
                        }
                        res to coverPath
                    } else {
                        runCatching { file.delete() }
                        res to null
                    }
                }
                val openResult = parsedPair.first
                val savedCoverPath = parsedPair.second
                if (openResult is EpubPackageParser.ParseResult.Success) {
                    val meta = openResult.book.metadata
                    val title = meta.title.takeIf(String::isNotBlank)
                        ?: file.nameWithoutExtension.ifBlank { app.getString(R.string.import_untitled) }
                    val author = meta.author.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_unknown_author)
                    val description = meta.description.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_local_desc)
                    val now = System.currentTimeMillis()
                    val existingIdx = books.indexOfFirst {
                        it.id == hash || bookHashes[it.id] == hash
                    }
                    val targetBookId: String
                    if (existingIdx >= 0) {
                        val existing = books[existingIdx]
                        targetBookId = existing.id
                        books[existingIdx] = existing.copy(
                            title = title,
                            author = author,
                            description = description,
                            sizeText = formatImportedSize(file.length()),
                            isDownloaded = true,
                            addedAt = now,
                            updatedAt = now
                        )
                    } else {
                        targetBookId = hash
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
                                addedAt = now,
                                updatedAt = now
                            )
                        )
                    }
                    bookUpdatedAt[targetBookId] = now
                    if (savedCoverPath != null) bookCovers[targetBookId] = savedCoverPath
                    bookFiles[targetBookId] = file.absolutePath
                    bookHashes[targetBookId] = hash
                    selectedBookId = targetBookId
                    importedAny = true
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    results += ImportResultItem(name, app.getString(R.string.import_success_reason), isSuccess = true, isError = false)
                } else {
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
            if (importedAny) {
                // Reset filter & search so newly imported books are always visible immediately
                filter = BookFilter.ALL
                searchQuery = ""
            }
            importResults = results
            schedulePersist()
            if (pickedFiles.size > 1 || outcome.failures.isNotEmpty()) {
                overlay = OverlayState.ImportResult
            } else {
                overlay = null
                showSnackRes(if (importedAny) R.string.snackbar_book_imported else R.string.snackbar_import_failed)
            }
            publishUiState()
        }
    }

    fun setImportUris(uris: List<Uri>) {
        viewModelScope.launch {
            importCandidates = importService.candidatesFromUris(uris)
            importResults = emptyList()
            if (importCandidates.isEmpty()) {
                pickedFiles = emptySet()
                overlay = null
                showSnackRes(R.string.snackbar_no_epub_selected)
            } else {
                pickedFiles = importCandidates.indices.toSet()
                performImport()
            }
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
        cancelOpeningBook()
        tocNavigationJob?.cancel()
        persistJob?.cancel()
        autoSyncJob?.cancel()
        syncJob?.cancel()
        persistNow()
        closeCurrentSession()
        super.onCleared()
    }

    companion object {
        private const val AUTO_SYNC_THROTTLE_MS = 180_000L
        private const val REMOTE_PROGRESS_PROMPT_THRESHOLD_PCT = 5
        private const val KEY_SCREEN = "reader.screen"
        private const val KEY_SELECTED_BOOK_ID = "reader.selected_book"
        private const val KEY_PAGE_INDEX = "reader.page_index"
        private const val KEY_LOCATOR_BOOK_ID = "reader.locator_book"
        private const val KEY_READING_LOCATOR = "reader.locator"
    }
}
