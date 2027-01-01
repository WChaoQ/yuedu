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
data class ReaderUiState(
    val screen: Screen = Screen.LIBRARY,
    val backStack: List<Screen> = emptyList(),
    val overlay: OverlayState? = null,
    val snackbar: SnackbarMessage? = null,
    val isReadOnlyMode: Boolean = false,
    val books: List<Book> = emptyList(),
    val library: UiContentState<List<Book>> = UiContentState.Empty,
    val notesContent: UiContentState<List<ThoughtNote>> = UiContentState.Empty,
    val filter: BookFilter = BookFilter.ALL,
    val searchQuery: String = "",
    val selectedBookId: String = "",
    val downloadTask: DownloadTask? = null,
    val notes: List<ThoughtNote> = emptyList(),
    val noteSearchOpen: Boolean = false,
    val noteQuery: String = "",
    val editingNoteId: String = "",
    val editQuote: String = "",
    val editNote: String = "",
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
    val hasAccount: Boolean = false,
    val provider: SyncProvider = SyncProvider.WEBDAV,
    val syncStatus: SyncStatus = SyncStatus.UNSET,
    val syncAtTextRes: Int = R.string.empty_value,
    val fromReadingToSettings: Boolean = false,
    val webDavForm: WebDavFormState = WebDavFormState(),
    val switches: SwitchSettings = SwitchSettings(),
    val translateToolIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val importedFontPresent: Boolean = false,
    val importedFonts: List<String> = emptyList(),
    val importedFontFiles: Map<String, String> = emptyMap(),
    val pickedFiles: Set<Int> = emptySet(),
    val currentChapterTitle: String = "",
    val tocItems: List<TocItem> = emptyList(),
    val tocRows: List<TocRow> = emptyList(),
    val readerThemes: List<ReaderThemeSpec> = ReaderOptions.readerThemes,
    val importCandidates: List<ImportFileCandidate> = emptyList(),
    val importResults: List<ImportResultItem> = emptyList(),
    val translateTools: List<Int> = ReaderOptions.translateTools,
    val darkModes: List<Int> = ReaderOptions.darkModes,
    val filteredBooks: List<Book> = emptyList(),
    val filteredNotes: List<ThoughtNote> = emptyList(),
    val hasAnyNotes: Boolean = false,
    val bookTitles: Map<String, String> = emptyMap(),
    val bookCovers: Map<String, String> = emptyMap()
) {
    val currentBook: Book? get() = books.find { it.id == selectedBookId }
}
