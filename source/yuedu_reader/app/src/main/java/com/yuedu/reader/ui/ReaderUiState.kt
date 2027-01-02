package com.yuedu.reader.ui

import androidx.compose.runtime.Immutable
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.DownloadTask
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.ImportResultItem
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.ReaderOptions
import com.yuedu.reader.data.ReaderThemeSpec
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.SnackbarMessage
import com.yuedu.reader.data.SwitchSettings
import com.yuedu.reader.data.SyncProvider
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.data.ThoughtNote
import com.yuedu.reader.data.WebDavFormState
import com.yuedu.reader.engine.TocItem

data class TocRow(
    val originalIndex: Int,
    val item: TocItem,
    val hasChildren: Boolean,
    val expanded: Boolean
)

sealed interface LibraryLoadState {
    data object Loading : LibraryLoadState
    data object Ready : LibraryLoadState
    data class Error(val message: String) : LibraryLoadState
}

@Immutable
sealed interface UiContentState<out T> {
    data object Loading : UiContentState<Nothing>
    data object Empty : UiContentState<Nothing>
    data class Error(val message: String) : UiContentState<Nothing>
    data class Content<T>(val value: T) : UiContentState<T>
}

@Immutable
data class ReaderNavigationState(
    val screen: Screen = Screen.LIBRARY,
    val backStack: List<Screen> = emptyList(),
    val fromReadingToSettings: Boolean = false
)

@Immutable
data class LibraryUiState(
    val books: List<Book> = emptyList(),
    val library: UiContentState<List<Book>> = UiContentState.Empty,
    val filter: BookFilter = BookFilter.ALL,
    val searchQuery: String = "",
    val selectedBookId: String = "",
    val downloadTask: DownloadTask? = null,
    val filteredBooks: List<Book> = emptyList(),
    val bookTitles: Map<String, String> = emptyMap(),
    val bookCovers: Map<String, String> = emptyMap()
)

@Immutable
data class NotesUiState(
    val content: UiContentState<List<ThoughtNote>> = UiContentState.Empty,
    val notes: List<ThoughtNote> = emptyList(),
    val noteSearchOpen: Boolean = false,
    val noteQuery: String = "",
    val editingNoteId: String = "",
    val editQuote: String = "",
    val editNote: String = "",
    val filteredNotes: List<ThoughtNote> = emptyList(),
    val hasAnyNotes: Boolean = false
)

@Immutable
data class ReadingUiState(
    val chapterIndex: Int = 0,
    val currentTocFragment: String = "",
    val currentCharOffset: Int = 0,
    val pageIndex: Int = 0,
    val controlsVisible: Boolean = false,
    val contentsVisible: Boolean = false,
    val isNavigatingToToc: Boolean = false,
    val isOpeningBook: Boolean = false,
    val showOpeningIndicator: Boolean = false,
    val openingStageText: String = "",
    val selectedSentence: String? = null,
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = ReaderOptions.FONT_SIZE_DEFAULT_SP,
    val lineHeightRatio: Float = ReaderOptions.LINE_HEIGHT_DEFAULT,
    val isVerticalScroll: Boolean = true,
    val currentChapterTitle: String = "",
    val tocItems: List<TocItem> = emptyList(),
    val tocRows: List<TocRow> = emptyList(),
    val readerThemes: List<ReaderThemeSpec> = ReaderOptions.readerThemes
)

@Immutable
data class SettingsUiState(
    val hasAccount: Boolean = false,
    val provider: SyncProvider = SyncProvider.WEBDAV,
    val syncStatus: SyncStatus = SyncStatus.UNSET,
    val syncAtTextRes: Int = R.string.empty_value,
    val webDavForm: WebDavFormState = WebDavFormState(),
    val switches: SwitchSettings = SwitchSettings(),
    val translateToolIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val importedFontPresent: Boolean = false,
    val importedFonts: List<String> = emptyList(),
    val importedFontFiles: Map<String, String> = emptyMap(),
    val translateTools: List<Int> = ReaderOptions.translateTools,
    val darkModes: List<Int> = ReaderOptions.darkModes
)

@Immutable
data class ReaderUiState(
    val navigation: ReaderNavigationState = ReaderNavigationState(),
    val libraryState: LibraryUiState = LibraryUiState(),
    val notesState: NotesUiState = NotesUiState(),
    val readingState: ReadingUiState = ReadingUiState(),
    val settingsState: SettingsUiState = SettingsUiState(),
    val overlay: OverlayState? = null,
    val snackbar: SnackbarMessage? = null,
    val isReadOnlyMode: Boolean = false,
    val pickedFiles: Set<Int> = emptySet(),
    val importCandidates: List<ImportFileCandidate> = emptyList(),
    val importResults: List<ImportResultItem> = emptyList()
) {
    val screen get() = navigation.screen
    val backStack get() = navigation.backStack
    val fromReadingToSettings get() = navigation.fromReadingToSettings

    val books get() = libraryState.books
    val library get() = libraryState.library
    val filter get() = libraryState.filter
    val searchQuery get() = libraryState.searchQuery
    val selectedBookId get() = libraryState.selectedBookId
    val downloadTask get() = libraryState.downloadTask
    val filteredBooks get() = libraryState.filteredBooks
    val bookTitles get() = libraryState.bookTitles
    val bookCovers get() = libraryState.bookCovers

    val notesContent get() = notesState.content
    val notes get() = notesState.notes
    val noteSearchOpen get() = notesState.noteSearchOpen
    val noteQuery get() = notesState.noteQuery
    val editingNoteId get() = notesState.editingNoteId
    val editQuote get() = notesState.editQuote
    val editNote get() = notesState.editNote
    val filteredNotes get() = notesState.filteredNotes
    val hasAnyNotes get() = notesState.hasAnyNotes

    val chapterIndex get() = readingState.chapterIndex
    val currentTocFragment get() = readingState.currentTocFragment
    val currentCharOffset get() = readingState.currentCharOffset
    val pageIndex get() = readingState.pageIndex
    val controlsVisible get() = readingState.controlsVisible
    val contentsVisible get() = readingState.contentsVisible
    val isNavigatingToToc get() = readingState.isNavigatingToToc
    val isOpeningBook get() = readingState.isOpeningBook
    val showOpeningIndicator get() = readingState.showOpeningIndicator
    val openingStageText get() = readingState.openingStageText
    val selectedSentence get() = readingState.selectedSentence
    val readerThemeIndex get() = readingState.readerThemeIndex
    val fontIndex get() = readingState.fontIndex
    val fontSizeSp get() = readingState.fontSizeSp
    val lineHeightRatio get() = readingState.lineHeightRatio
    val isVerticalScroll get() = readingState.isVerticalScroll
    val currentChapterTitle get() = readingState.currentChapterTitle
    val tocItems get() = readingState.tocItems
    val tocRows get() = readingState.tocRows
    val readerThemes get() = readingState.readerThemes

    val hasAccount get() = settingsState.hasAccount
    val provider get() = settingsState.provider
    val syncStatus get() = settingsState.syncStatus
    val syncAtTextRes get() = settingsState.syncAtTextRes
    val webDavForm get() = settingsState.webDavForm
    val switches get() = settingsState.switches
    val translateToolIndex get() = settingsState.translateToolIndex
    val darkModeIndex get() = settingsState.darkModeIndex
    val importedFontPresent get() = settingsState.importedFontPresent
    val importedFonts get() = settingsState.importedFonts
    val importedFontFiles get() = settingsState.importedFontFiles
    val translateTools get() = settingsState.translateTools
    val darkModes get() = settingsState.darkModes

    val currentBook: Book? get() = books.find { it.id == selectedBookId }
}
