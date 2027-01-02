package com.yuedu.reader.data

import android.content.Context
import android.util.AtomicFile
import com.yuedu.reader.engine.Locator
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import org.json.JSONArray
import org.json.JSONObject

data class PersistedBookRecord(
    val book: Book,
    val filePath: String? = null,
    val sha256: String = "",
    val locator: Locator? = null,
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val progressUpdatedAt: Long = book.progressUpdatedAt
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
    val uploadedBookHashes: Set<String> = emptySet(),
    val deletedRemoteBookHashes: Set<String> = emptySet(),
    val fonts: List<PersistedFontRecord> = emptyList(),
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = ReaderOptions.FONT_SIZE_DEFAULT_SP,
    val lineHeightRatio: Float = ReaderOptions.LINE_HEIGHT_DEFAULT,
    val isVerticalScroll: Boolean = true,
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
    data class Success(
        val state: PersistedAppState,
        val migratedFromVersion: Int? = null,
        val recoveredFromBackup: Boolean = false
    ) : StoreLoadResult
    data class Corrupt(val reason: String, val backupPath: String?) : StoreLoadResult
    data class VersionTooNew(val foundVersion: Int, val supportedVersion: Int) : StoreLoadResult
}

/**
 * Crash-safe local persistence using [AtomicFile] with backup recovery & serialized writes.
 *
 * Guarantees:
 * - Distinguishes "no file" (first launch) from "corrupt file" (read failure).
 * - Attempts recovery from `yuedu_state.json.bak` before entering read-only mode.
 * - Serializes concurrent saves with [writeLock] and a monotonic sequence number so stale
 *   snapshots can never overwrite newer state.
 * - Persists `baseContentHash` (local 3-way merge baseline), `progressUpdatedAt`, and
 *   remote sync tracking sets (`uploadedBookHashes`, `deletedRemoteBookHashes`).
 */
class LocalStore(private val context: Context) {
    private val writeLock = processWriteLock
    private val nextSeq = processNextSeq

    private val storeFile: File
        get() = File(context.filesDir, "yuedu_state.json")

    private val backupFile: File
        get() = File(context.filesDir, "yuedu_state.json.bak")

    private val atomicFile: AtomicFile
        get() = AtomicFile(storeFile)

    @Volatile
    var writeBlocked: Boolean = false
        private set

    fun nextWriteSeq(): Long = nextSeq.incrementAndGet()

    fun updateState(transform: (PersistedAppState) -> PersistedAppState): Boolean = synchronized(writeLock) {
        val current = (load() as? StoreLoadResult.Success)?.state ?: return false
        save(transform(current), nextWriteSeq())
    }

    fun load(): StoreLoadResult = synchronized(writeLock) {
        val file = storeFile
        if (!file.exists()) {
            val bak = backupFile
            if (bak.exists() && bak.length() > 0L) {
                val bakParsed = tryLoadBackup(bak)
                if (bakParsed != null) {
                    writeBlocked = false
                    return bakParsed
                }
            }
            writeBlocked = false
            return StoreLoadResult.NoFile
        }
        val raw = runCatching {
            String(atomicFile.readFully(), Charsets.UTF_8)
        }.getOrElse { err ->
            val backupPath = backupCorruptFile(file)
            tryLoadBackup(backupFile)?.let { recovered ->
                writeBlocked = false
                return recovered
            }
            writeBlocked = true
            return StoreLoadResult.Corrupt(err.message ?: "无法读取状态文件", backupPath)
        }
        val parsed = parseStateJson(raw)
        if (parsed is StoreLoadResult.Corrupt) {
            val backupPath = backupCorruptFile(file)
            tryLoadBackup(backupFile)?.let { recovered ->
                writeBlocked = false
                return recovered
            }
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

    private fun tryLoadBackup(bak: File): StoreLoadResult.Success? {
        if (!bak.exists() || bak.length() == 0L) return null
        val bakRaw = runCatching { bak.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        val bakParsed = parseStateJson(bakRaw)
        return if (bakParsed is StoreLoadResult.Success) {
            bakParsed.copy(recoveredFromBackup = true)
        } else null
    }

    /**
     * Attempts to save [state] atomically under [writeLock].
     * Stale snapshots (with [seq] lower than the last applied sequence) are dropped cleanly.
     */
    fun save(state: PersistedAppState, seq: Long = nextWriteSeq()): Boolean = synchronized(writeLock) {
        if (writeBlocked) return false
        if (seq < processLastAppliedSeq) return false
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
            processLastAppliedSeq = seq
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
        private val processWriteLock = Any()
        private val processNextSeq = AtomicLong(0L)
        private var processLastAppliedSeq = -1L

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
                        val progressPct = obj.optInt("progressPct", 0)
                        val updatedAt = obj.optLong("updatedAt", 0L)
                        val addedAt = if (obj.has("addedAt")) obj.optLong("addedAt", updatedAt) else updatedAt
                        val progressUpdatedAt = if (obj.has("progressUpdatedAt")) {
                            obj.optLong("progressUpdatedAt", 0L)
                        } else {
                            if (progressPct > 0) updatedAt else 0L
                        }
                        val book = Book(
                            id = canonicalId,
                            title = obj.optString("title"),
                            author = obj.optString("author"),
                            status = status,
                            progressPct = progressPct,
                            sizeText = obj.optString("sizeText"),
                            description = obj.optString("description"),
                            isDownloaded = obj.optBoolean("isDownloaded", nullablePath != null),
                            sha256 = sha256.ifBlank { canonicalId },
                            addedAt = addedAt,
                            updatedAt = updatedAt,
                            progressUpdatedAt = progressUpdatedAt
                        )
                        val locator = Locator.deserialize(obj.optString("locator").takeIf(String::isNotBlank))
                        books += PersistedBookRecord(
                            book = book,
                            filePath = nullablePath,
                            sha256 = sha256,
                            locator = locator,
                            addedAt = addedAt,
                            updatedAt = updatedAt,
                            progressUpdatedAt = progressUpdatedAt
                        )
                    }
                }

                val notes = mutableListOf<ThoughtNote>()
                root.optJSONArray("notes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val rawNoteId = obj.optString("id")
                        val noteId = if (rawNoteId.isBlank() || rawNoteId.all { it.isDigit() }) {
                            val seed = "yuedu-legacy-note-$rawNoteId".toByteArray(Charsets.UTF_8)
                            UUID.nameUUIDFromBytes(seed).toString()
                        } else rawNoteId
                        val rawBookId = obj.optString("bookId")
                        val mappedBookId = migratedBookIds[rawBookId] ?: rawBookId
                        val baseContentHash = obj.optString("baseContentHash").takeIf(String::isNotBlank)
                        notes += ThoughtNote(
                            id = noteId,
                            bookId = mappedBookId,
                            time = obj.optString("time"),
                            quoteText = obj.optString("quoteText"),
                            noteText = obj.optString("noteText"),
                            updatedAt = obj.optLong("updatedAt", 0L),
                            baseContentHash = baseContentHash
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
                    root.optJSONArray("deletedBookHashes")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            arr.optString(i).takeIf(String::isNotBlank)?.let { hash ->
                                deletedBookHashes[hash] = 0L
                            }
                        }
                    }
                }

                val uploadedBookHashes = mutableSetOf<String>()
                root.optJSONArray("uploadedBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let(uploadedBookHashes::add)
                    }
                }

                val deletedRemoteBookHashes = mutableSetOf<String>()
                root.optJSONArray("deletedRemoteBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let(deletedRemoteBookHashes::add)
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
                        keepScreenOn = swObj.optBoolean("keepScreenOn", true),
                        useDynamicColor = swObj.optBoolean("useDynamicColor", false)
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
                        uploadedBookHashes = uploadedBookHashes,
                        deletedRemoteBookHashes = deletedRemoteBookHashes,
                        fonts = fonts,
                        readerThemeIndex = root.optInt("readerThemeIndex", 0),
                        fontIndex = root.optInt("fontIndex", 0),
                        fontSizeSp = root.optInt("fontSizeSp", ReaderOptions.FONT_SIZE_DEFAULT_SP)
                            .coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP),
                        lineHeightRatio = root.optDouble("lineHeightRatio", ReaderOptions.LINE_HEIGHT_DEFAULT.toDouble()).toFloat()
                            .coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX),
                        isVerticalScroll = root.optBoolean("isVerticalScroll", true),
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
                        put("progressUpdatedAt", rec.progressUpdatedAt)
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
                        if (!note.baseContentHash.isNullOrBlank()) {
                            put("baseContentHash", note.baseContentHash)
                        }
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

            val uploadedArr = JSONArray()
            state.uploadedBookHashes.forEach { if (it.isNotBlank()) uploadedArr.put(it) }
            root.put("uploadedBookHashes", uploadedArr)

            val delRemoteArr = JSONArray()
            state.deletedRemoteBookHashes.forEach { if (it.isNotBlank()) delRemoteArr.put(it) }
            root.put("deletedRemoteBookHashes", delRemoteArr)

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
                    put("useDynamicColor", state.switches.useDynamicColor)
                }
            )
            return root.toString()
        }
    }
}
