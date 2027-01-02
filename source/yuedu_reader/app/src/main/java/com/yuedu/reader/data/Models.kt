package com.yuedu.reader.data

import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavKey
import java.util.UUID

enum class BookReadingStatus {
    IN_PROGRESS,
    UNREAD,
    READ
}

/**
 * Pure domain model for a book. Contains no UI types (no Compose Color or resource IDs).
 * [id] and [sha256] use the EPUB file's SHA-256 digest when available so identity is
 * stable across devices and re-imports.
 */
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val status: BookReadingStatus,
    val progressPct: Int,
    val sizeText: String,
    val description: String,
    val isDownloaded: Boolean = true,
    val sha256: String = id,
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val progressUpdatedAt: Long = 0L
)

/**
 * Pure domain model for a highlight/thought note.
 * Uses UUID [id] to prevent collisions across devices or after deleting recent notes.
 */
data class ThoughtNote(
    val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val time: String,
    val quoteText: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val baseContentHash: String? = null,
    val startLocator: com.yuedu.reader.engine.Locator? = null,
    val endLocator: com.yuedu.reader.engine.Locator? = null
) {
    /** Stable SHA-256 content hash used for 3-way merge conflict detection. */
    fun contentHash(): String {
        val raw = "$quoteText\u0000$noteText"
        val md = java.security.MessageDigest.getInstance("SHA-256")
        return md.digest(raw.toByteArray(Charsets.UTF_8)).take(8).joinToString("") { "%02x".format(it) }
    }
}

enum class Screen : NavKey {
    LIBRARY, DETAIL, READING, NOTES, NOTE_EDIT, SETTINGS, SYNC_SETUP, WEBDAV_FORM, FONTS
}

/**
 * Parameterized navigation routes so exiting Detail retains its own bookId
 * instead of reading a mutated global selectedBookId.
 */
sealed interface NavRoute : NavKey {
    val screen: Screen

    data class Page(override val screen: Screen) : NavRoute
    data class Detail(val bookId: String) : NavRoute {
        override val screen: Screen get() = Screen.DETAIL
    }
}

enum class SyncStatus {
    OK, SYNCING, OFFLINE, AUTH_EXPIRED, VERSION_OLD, UNSET
}

enum class SyncProvider {
    WEBDAV
}

data class ReaderThemeSpec(val labelRes: Int, val bg: Color, val fg: Color)
data class ImportFileCandidate(val name: String, val size: String)
data class ImportResultItem(val name: String, val reason: String, val isSuccess: Boolean, val isError: Boolean)

sealed interface OverlayState {
    data object ReadSettings : OverlayState
    data class ThoughtInput(val quote: String, val draft: String) : OverlayState
    data object DiscardThoughtConfirm : OverlayState
    data object DiscardEditConfirm : OverlayState
    data class NoteActions(val noteId: String) : OverlayState
    data object DeleteBookConfirm : OverlayState
    data object LogoutConfirm : OverlayState
    data object FilePicker : OverlayState
    data object Importing : OverlayState
    data object ImportResult : OverlayState
    data class Footnote(val title: String, val content: String) : OverlayState
    data class RemoteProgressConfirm(
        val bookId: String,
        val bookTitle: String,
        val localProgressPct: Int,
        val remoteProgressPct: Int
    ) : OverlayState
    data class RadioPicker(
        val key: String,
        val titleRes: Int,
        val options: List<Int>,
        val selectedIndex: Int
    ) : OverlayState
}

data class SnackbarMessage(
    val text: String? = null,
    val textRes: Int? = null,
    val formatArgs: List<Any> = emptyList(),
    val actionLabel: String? = null,
    val actionLabelRes: Int? = null,
    val actionKey: String? = null
)

data class WebDavFormState(
    val url: String = "",
    val user: String = "",
    val password: String = "",
    val errorRes: Int? = null,
    val busy: Boolean = false
)

data class SwitchSettings(
    val autoSync: Boolean = true,
    val autoDownload: Boolean = false,
    val wifiOnly: Boolean = true,
    val longPressSelect: Boolean = true,
    val volumeKeyPage: Boolean = false,
    val keepScreenOn: Boolean = true,
    val useDynamicColor: Boolean = false
)

data class DownloadTask(val bookId: String, val progressPct: Int)
