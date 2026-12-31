package com.yuedu.reader.data

import android.content.Context
import android.util.AtomicFile
import com.yuedu.reader.engine.Locator
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

data class PersistedBookRecord(
    val book: Book,
    val filePath: String? = null,
    val sha256: String = "",
    val locator: Locator? = null,
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class PersistedFontRecord(
    val name: String,
    val filePath: String
)

data class PersistedAppState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val books: List<PersistedBookRecord> = emptyList(),
    val notes: List<ThoughtNote> = emptyList(),
    val deletedNoteIds: Set<String> = emptySet(),
    val deletedBookHashes: Map<String, Long> = emptyMap(),
    val fonts: List<PersistedFontRecord> = emptyList(),
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = 18,
    val lineHeightRatio: Float = 1.9f,
    val isVerticalScroll: Boolean = false,
    val useBookStyles: Boolean = true,
    val translateToolIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val switches: SwitchSettings = SwitchSettings(),
    val hasAccount: Boolean = false,
    val provider: SyncProvider = SyncProvider.WEBDAV,
    val webDavUrl: String = "",
    val webDavUser: String = "",
    val webDavEtag: String? = null
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 3
    }
}

sealed interface StoreLoadResult {
    data object NoFile : StoreLoadResult
    data class Success(val state: PersistedAppState, val migratedFromVersion: Int? = null) : StoreLoadResult
    data class Corrupt(val reason: String, val backupPath: String?) : StoreLoadResult
    data class VersionTooNew(val foundVersion: Int, val supportedVersion: Int) : StoreLoadResult
}

/**
 * Crash-safe local persistence using [AtomicFile] with backup & read-only protection.
 *
 * Guarantees:
 * - Distinguishes "no file" (first launch) from "corrupt file" (read failure).
 * - On corrupt or newer-schema files, blocks writes so existing user data is never overwritten.
 * - Persists cloud-only books (nullable [PersistedBookRecord.filePath]), tombstones
 *   ([PersistedAppState.deletedNoteIds], [PersistedAppState.deletedBookHashes]), and timestamps.
 * - Migrates legacy v1 state files (integer note IDs -> UUID, path-hash book IDs -> SHA-256)
 *   while preserving a backup of the original file.
 */
class LocalStore(private val context: Context) {
    private val storeFile: File
        get() = File(context.filesDir, "yuedu_state.json")

    private val backupFile: File
        get() = File(context.filesDir, "yuedu_state.json.bak")

    private val atomicFile: AtomicFile
        get() = AtomicFile(storeFile)

    @Volatile
    var writeBlocked: Boolean = false
        private set

    fun load(): StoreLoadResult {
        val file = storeFile
        if (!file.exists()) {
            writeBlocked = false
            return StoreLoadResult.NoFile
        }
        val raw = runCatching {
            String(atomicFile.readFully(), Charsets.UTF_8)
        }.getOrElse { err ->
            val backupPath = backupCorruptFile(file)
            writeBlocked = true
            return StoreLoadResult.Corrupt(err.message ?: "无法读取状态文件", backupPath)
        }
        val parsed = parseStateJson(raw)
        if (parsed is StoreLoadResult.Corrupt) {
            val backupPath = backupCorruptFile(file)
            writeBlocked = true
            return parsed.copy(backupPath = backupPath)
        }
        if (parsed is StoreLoadResult.VersionTooNew) {
            writeBlocked = true
            return parsed
        }
        if (parsed is StoreLoadResult.Success && parsed.migratedFromVersion != null) {
            runCatching {
                val legacyBackup = File(context.filesDir, "yuedu_state.json.v${parsed.migratedFromVersion}.bak")
                if (!legacyBackup.exists()) {
                    file.copyTo(legacyBackup, overwrite = false)
                }
            }
        }
        writeBlocked = false
        return parsed
    }

    /**
     * Attempts to save [state] atomically. Returns `false` if writes are blocked due to
     * a prior corrupt or newer-schema load failure.
     */
    fun save(state: PersistedAppState): Boolean {
        if (writeBlocked) return false
        val json = serializeStateJson(state.copy(schemaVersion = PersistedAppState.CURRENT_SCHEMA_VERSION))
        val target = atomicFile
        var stream: FileOutputStream? = null
        return try {
            if (storeFile.exists() && storeFile.length() > 0L) {
                runCatching { storeFile.copyTo(backupFile, overwrite = true) }
            }
            stream = target.startWrite()
            stream.write(json.toByteArray(Charsets.UTF_8))
            target.finishWrite(stream)
            true
        } catch (_: Exception) {
            if (stream != null) target.failWrite(stream)
            false
        }
    }

    private fun backupCorruptFile(file: File): String? = runCatching {
        val corruptCopy = File(context.filesDir, "yuedu_state.json.corrupt.${System.currentTimeMillis()}")
        file.copyTo(corruptCopy, overwrite = true)
        corruptCopy.absolutePath
    }.getOrNull()

    companion object {
        fun parseStateJson(raw: String): StoreLoadResult {
            return try {
                val root = JSONObject(raw)
                val schemaVersion = root.optInt("schemaVersion", 1)
                if (schemaVersion > PersistedAppState.CURRENT_SCHEMA_VERSION) {
                    return StoreLoadResult.VersionTooNew(
                        foundVersion = schemaVersion,
                        supportedVersion = PersistedAppState.CURRENT_SCHEMA_VERSION
                    )
                }
                val isLegacyV1 = schemaVersion < 2
                val migratedBookIds = mutableMapOf<String, String>()

                val books = mutableListOf<PersistedBookRecord>()
                root.optJSONArray("books")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val oldId = obj.optString("id")
                        if (oldId.isBlank()) continue
                        val sha256 = obj.optString("sha256")
                        val canonicalId = if (isLegacyV1 && sha256.isNotBlank()) sha256 else oldId
                        migratedBookIds[oldId] = canonicalId

                        val rawPath = obj.optString("filePath")
                        val nullablePath = rawPath.takeIf { it.isNotBlank() }
                        val status = runCatching { BookReadingStatus.valueOf(obj.optString("status")) }
                            .getOrDefault(BookReadingStatus.UNREAD)
                        val updatedAt = obj.optLong("updatedAt", 0L)
                        val addedAt = if (obj.has("addedAt")) obj.optLong("addedAt", updatedAt) else updatedAt
                        val book = Book(
                            id = canonicalId,
                            title = obj.optString("title"),
                            author = obj.optString("author"),
                            status = status,
                            progressPct = obj.optInt("progressPct", 0),
                            sizeText = obj.optString("sizeText"),
                            description = obj.optString("description"),
                            isDownloaded = obj.optBoolean("isDownloaded", nullablePath != null),
                            sha256 = sha256.ifBlank { canonicalId },
                            addedAt = addedAt,
                            updatedAt = updatedAt
                        )
                        val locator = Locator.deserialize(obj.optString("locator").takeIf(String::isNotBlank))
                        books += PersistedBookRecord(
                            book = book,
                            filePath = nullablePath,
                            sha256 = sha256,
                            locator = locator,
                            addedAt = addedAt,
                            updatedAt = updatedAt
                        )
                    }
                }

                val notes = mutableListOf<ThoughtNote>()
                root.optJSONArray("notes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val rawNoteId = obj.optString("id")
                        val noteId = if (rawNoteId.isBlank() || rawNoteId.all { it.isDigit() }) {
                            // Deterministic UUID upgrade for legacy integer IDs so migration is idempotent
                            val seed = "yuedu-legacy-note-$rawNoteId".toByteArray(Charsets.UTF_8)
                            UUID.nameUUIDFromBytes(seed).toString()
                        } else rawNoteId
                        val rawBookId = obj.optString("bookId")
                        val mappedBookId = migratedBookIds[rawBookId] ?: rawBookId
                        notes += ThoughtNote(
                            id = noteId,
                            bookId = mappedBookId,
                            time = obj.optString("time"),
                            quoteText = obj.optString("quoteText"),
                            noteText = obj.optString("noteText"),
                            updatedAt = obj.optLong("updatedAt", 0L)
                        )
                    }
                }

                val deletedNoteIds = mutableSetOf<String>()
                root.optJSONArray("deletedNoteIds")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val value = arr.optString(i)
                        if (value.isNotBlank()) {
                            deletedNoteIds += if (value.all { it.isDigit() }) {
                                UUID.nameUUIDFromBytes("yuedu-legacy-note-$value".toByteArray(Charsets.UTF_8)).toString()
                            } else value
                        }
                    }
                }

                val deletedBookHashes = mutableMapOf<String, Long>()
                val delBooksObj = root.optJSONObject("deletedBookHashes")
                if (delBooksObj != null) {
                    val keys = delBooksObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key.isNotBlank()) {
                            deletedBookHashes[key] = delBooksObj.optLong(key, 0L)
                        }
                    }
                } else {
                    // Backward compatibility with legacy v1/v2 string array tombstones
                    root.optJSONArray("deletedBookHashes")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            arr.optString(i).takeIf(String::isNotBlank)?.let { hash ->
                                deletedBookHashes[hash] = 0L
                            }
                        }
                    }
                }

                val fonts = mutableListOf<PersistedFontRecord>()
                root.optJSONArray("fonts")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name")
                        val path = obj.optString("filePath")
                        if (name.isNotBlank() && path.isNotBlank()) {
                            fonts += PersistedFontRecord(name, path)
                        }
                    }
                }

                val swObj = root.optJSONObject("switches")
                val switches = if (swObj != null) {
                    SwitchSettings(
                        autoSync = swObj.optBoolean("autoSync", true),
                        autoDownload = swObj.optBoolean("autoDownload", false),
                        wifiOnly = swObj.optBoolean("wifiOnly", true),
                        longPressSelect = swObj.optBoolean("longPressSelect", true),
                        volumeKeyPage = swObj.optBoolean("volumeKeyPage", false),
                        keepScreenOn = swObj.optBoolean("keepScreenOn", true)
                    )
                } else SwitchSettings()

                val etag = root.optString("webDavEtag").takeIf(String::isNotBlank)

                StoreLoadResult.Success(
                    state = PersistedAppState(
                        schemaVersion = PersistedAppState.CURRENT_SCHEMA_VERSION,
                        books = books,
                        notes = notes,
                        deletedNoteIds = deletedNoteIds,
                        deletedBookHashes = deletedBookHashes,
                        fonts = fonts,
                        readerThemeIndex = root.optInt("readerThemeIndex", 0),
                        fontIndex = root.optInt("fontIndex", 0),
                        fontSizeSp = root.optInt("fontSizeSp", 18).coerceIn(14, 26),
                        lineHeightRatio = root.optDouble("lineHeightRatio", 1.9).toFloat().coerceIn(1.4f, 2.4f),
                        isVerticalScroll = root.optBoolean("isVerticalScroll", false),
                        useBookStyles = root.optBoolean("useBookStyles", true),
                        translateToolIndex = root.optInt("translateToolIndex", 0),
                        darkModeIndex = root.optInt("darkModeIndex", 0),
                        switches = switches,
                        hasAccount = root.optBoolean("hasAccount", false),
                        provider = SyncProvider.WEBDAV,
                        webDavUrl = root.optString("webDavUrl"),
                        webDavUser = root.optString("webDavUser"),
                        webDavEtag = etag
                    ),
                    migratedFromVersion = if (isLegacyV1) schemaVersion else null
                )
            } catch (e: Exception) {
                StoreLoadResult.Corrupt(e.message ?: "JSON 解析失败", null)
            }
        }

        fun serializeStateJson(state: PersistedAppState): String {
            val root = JSONObject()
            root.put("schemaVersion", state.schemaVersion)

            val booksArr = JSONArray()
            state.books.forEach { rec ->
                booksArr.put(
                    JSONObject().apply {
                        put("id", rec.book.id)
                        put("title", rec.book.title)
                        put("author", rec.book.author)
                        put("status", rec.book.status.name)
                        put("progressPct", rec.book.progressPct)
                        put("sizeText", rec.book.sizeText)
                        put("description", rec.book.description)
                        put("isDownloaded", rec.book.isDownloaded)
                        if (rec.filePath != null) put("filePath", rec.filePath) else put("filePath", JSONObject.NULL)
                        put("sha256", rec.sha256)
                        put("addedAt", rec.addedAt)
                        put("updatedAt", rec.updatedAt)
                        put("locator", rec.locator?.serialize().orEmpty())
                    }
                )
            }
            root.put("books", booksArr)

            val notesArr = JSONArray()
            state.notes.forEach { note ->
                notesArr.put(
                    JSONObject().apply {
                        put("id", note.id)
                        put("bookId", note.bookId)
                        put("time", note.time)
                        put("quoteText", note.quoteText)
                        put("noteText", note.noteText)
                        put("updatedAt", note.updatedAt)
                    }
                )
            }
            root.put("notes", notesArr)

            val delNotesArr = JSONArray()
            state.deletedNoteIds.forEach(delNotesArr::put)
            root.put("deletedNoteIds", delNotesArr)

            val delBooksObj = JSONObject()
            state.deletedBookHashes.forEach { (hash, deletedAt) ->
                if (hash.isNotBlank()) delBooksObj.put(hash, deletedAt)
            }
            root.put("deletedBookHashes", delBooksObj)

            val fontsArr = JSONArray()
            state.fonts.forEach { f ->
                fontsArr.put(
                    JSONObject().apply {
                        put("name", f.name)
                        put("filePath", f.filePath)
                    }
                )
            }
            root.put("fonts", fontsArr)

            root.put("readerThemeIndex", state.readerThemeIndex)
            root.put("fontIndex", state.fontIndex)
            root.put("fontSizeSp", state.fontSizeSp)
            root.put("lineHeightRatio", state.lineHeightRatio.toDouble())
            root.put("isVerticalScroll", state.isVerticalScroll)
            root.put("useBookStyles", state.useBookStyles)
            root.put("translateToolIndex", state.translateToolIndex)
            root.put("darkModeIndex", state.darkModeIndex)
            root.put("hasAccount", state.hasAccount)
            root.put("provider", state.provider.name)
            root.put("webDavUrl", state.webDavUrl)
            root.put("webDavUser", state.webDavUser)
            if (!state.webDavEtag.isNullOrBlank()) root.put("webDavEtag", state.webDavEtag)

            root.put(
                "switches",
                JSONObject().apply {
                    put("autoSync", state.switches.autoSync)
                    put("autoDownload", state.switches.autoDownload)
                    put("wifiOnly", state.switches.wifiOnly)
                    put("longPressSelect", state.switches.longPressSelect)
                    put("volumeKeyPage", state.switches.volumeKeyPage)
                    put("keepScreenOn", state.switches.keepScreenOn)
                }
            )
            return root.toString()
        }
    }
}
