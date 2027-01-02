package com.yuedu.reader.ui

import android.net.Uri
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.ThoughtNote

fun interface ReaderActions {
    fun dispatch(action: ReaderAction)
}

enum class BookFilter {
    ALL,
    IN_PROGRESS,
    UNREAD,
    READ,
    NOT_DOWNLOADED
}

sealed interface ReaderAction {
    data object Back : ReaderAction
    data object ExitReading : ReaderAction
    data class PushScreen(val screen: Screen) : ReaderAction
    data class SelectTab(val screen: Screen) : ReaderAction
    data class OpenBook(val book: Book, val isWide: Boolean) : ReaderAction
    data class SetOverlay(val overlay: OverlayState?) : ReaderAction
    data class ShowSnackbar(
        val text: String? = null,
        val textRes: Int? = null,
        val actionLabel: String? = null,
        val actionKey: String? = null
    ) : ReaderAction
    data object HandleSnackbarAction : ReaderAction
    data object DismissSnackbar : ReaderAction

    data class SearchBooks(val query: String) : ReaderAction
    data class SetBookFilter(val filter: BookFilter, val isWide: Boolean = false) : ReaderAction
    data class SelectBook(val bookId: String) : ReaderAction
    data object ClearBookSearch : ReaderAction
    data object RetryLibrary : ReaderAction
    data object RequestImport : ReaderAction
    data class SetImportUris(val uris: List<Uri>) : ReaderAction
    data class ToggleImportFile(val index: Int) : ReaderAction
    data object ImportSelectedFiles : ReaderAction
    data class StartDownload(val bookId: String) : ReaderAction
    data object CancelDownload : ReaderAction
    data object DeleteCurrentBook : ReaderAction
    data object StartReading : ReaderAction

    data object ToggleReaderControls : ReaderAction
    data object OpenContents : ReaderAction
    data object ClearSentenceSelection : ReaderAction
    data class SetDualPage(val enabled: Boolean) : ReaderAction
    data class SyncEffectiveTheme(val effectiveThemeIndex: Int) : ReaderAction
    data object CopySelection : ReaderAction
    data object AddSelectionToNotes : ReaderAction
    data object TranslateSelection : ReaderAction
    data object ShareSelection : ReaderAction
    data class SelectTocItem(val index: Int) : ReaderAction
    data class ToggleTocRow(val index: Int) : ReaderAction
    data class SetReaderTheme(val index: Int) : ReaderAction
    data class SetFont(val index: Int) : ReaderAction
    data class SetFontSize(val size: Int) : ReaderAction
    data class SetLineHeight(val ratio: Float) : ReaderAction
    data class SetVerticalScroll(val enabled: Boolean) : ReaderAction

    data object OpenNoteSearch : ReaderAction
    data object CloseNoteSearch : ReaderAction
    data object RetryNotes : ReaderAction
    data class SearchNotes(val query: String) : ReaderAction
    data class OpenNoteActions(val noteId: String) : ReaderAction
    data class EditNote(val note: ThoughtNote) : ReaderAction
    data class SaveThought(val quote: String, val note: String) : ReaderAction
    data class SetThoughtDraft(val draft: String) : ReaderAction
    data class SetEditedQuote(val quote: String) : ReaderAction
    data class SetEditedNote(val note: String) : ReaderAction
    data object SaveEditedNote : ReaderAction
    data class DeleteNote(val noteId: String) : ReaderAction
    data object DiscardThought : ReaderAction
    data object DiscardEdit : ReaderAction

    data object SyncNow : ReaderAction
    data object SaveWebDav : ReaderAction
    data object ConfirmLogout : ReaderAction
    data object OpenTranslateSettings : ReaderAction
    data class SetWebDavUrl(val value: String) : ReaderAction
    data class SetWebDavUser(val value: String) : ReaderAction
    data class SetWebDavPassword(val value: String) : ReaderAction
    data class SetSwitch(val key: SwitchSettingKey, val enabled: Boolean) : ReaderAction
    data class OpenRadioPicker(val key: String) : ReaderAction
    data class ApplyRadioChoice(val key: String, val index: Int) : ReaderAction
    data class RemoveImportedFont(val fontName: String) : ReaderAction
    data object RequestImportFont : ReaderAction
    data class ImportFontFromUri(val uri: Uri) : ReaderAction
    data class OpenFootnote(val href: String, val chapterIndex: Int, val label: String) : ReaderAction
    data class ConfirmRemoteProgressJump(val bookId: String) : ReaderAction
    data class DismissRemoteProgressJump(val bookId: String) : ReaderAction
}

enum class SwitchSettingKey {
    AUTO_SYNC,
    AUTO_DOWNLOAD,
    WIFI_ONLY,
    LONG_PRESS_SELECT,
    VOLUME_KEY_PAGE,
    KEEP_SCREEN_ON,
    DYNAMIC_COLOR
}
