package com.yuedu.reader.engine

import android.util.Base64
import com.yuedu.reader.R
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class LocalizedEngineException(val messageRes: Int) : IllegalArgumentException()

data class WebDavConfig(
    val baseUrl: String,
    val user: String,
    val password: String
) {
    val normalizedBaseUrl: String get() = baseUrl.trim().trimEnd('/')
}

sealed interface WebDavSyncResult {
    data class Success(val merged: SyncSnapshot, val etag: String?, val syncedAtRes: Int = R.string.just_now) : WebDavSyncResult
    data object AuthExpired : WebDavSyncResult
    data object Offline : WebDavSyncResult
    data object VersionTooOld : WebDavSyncResult
    data class Failure(val message: String) : WebDavSyncResult
}

/**
 * Full WebDAV sync engine over standard [HttpURLConnection].
 *
 * - Remote layout: `<baseUrl>/yuedu/sync_state.json` and `<baseUrl>/yuedu/books/<sha256>.epub`.
 * - Conditional uploads use HTTP `If-Match` ETag; on HTTP 412 conflict, automatically
 *   re-pulls and re-merges via [SyncMergeEngine].
 * - Removes deleted remote book files cleanly after tombstone merge.
 */
class WebDavSyncEngine {
    suspend fun testWebDav(url: String, user: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val cleanUrl = url.trim()
            if (!cleanUrl.startsWith("https://")) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_https_required))
            }
            if (user.isBlank() || password.isBlank()) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_credentials_required))
            }
            var connection: HttpURLConnection? = null
            try {
                connection = openAuthConnection(cleanUrl, "PROPFIND", user, password).apply {
                    setRequestProperty("Depth", "0")
                }
                val code = connection.responseCode
                when {
                    code in 200..299 || code == 207 -> Result.success(Unit)
                    code == 401 || code == 403 -> Result.failure(LocalizedEngineException(R.string.error_credentials_invalid))
                    else -> Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
                }
            } catch (_: Exception) {
                Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun syncSnapshot(
        config: WebDavConfig,
        local: SyncSnapshot,
        knownEtag: String?,
        conflictTag: String
    ): WebDavSyncResult = withContext(Dispatchers.IO) {
        if (!config.normalizedBaseUrl.startsWith("https://") || config.user.isBlank() || config.password.isBlank()) {
            return@withContext WebDavSyncResult.AuthExpired
        }
        try {
            ensureRemoteDirs(config)
            var currentEtag = knownEtag
            var merged = local
            repeat(3) {
                val (remote, fetchedEtag) = fetchRemoteSnapshot(config)
                if (remote != null && remote.schemaVersion > SyncSnapshot.CURRENT_SCHEMA_VERSION) {
                    return@withContext WebDavSyncResult.VersionTooOld
                }
                merged = if (remote != null) {
                    SyncMergeEngine.mergeSnapshots(local, remote, conflictTag)
                } else {
                    local
                }
                val uploadRes = uploadRemoteSnapshot(config, merged, fetchedEtag ?: currentEtag)
                when (uploadRes) {
                    is UploadSnapshotResult.Ok -> {
                        currentEtag = uploadRes.etag
                        return@withContext WebDavSyncResult.Success(merged, currentEtag)
                    }
                    UploadSnapshotResult.Conflict -> {
                        // HTTP 412: another device uploaded first — loop to re-pull & re-merge
                        currentEtag = null
                    }
                }
            }
            WebDavSyncResult.Failure("同步冲突重试次数过多，请稍后重试")
        } catch (e: HttpStatusException) {
            when (e.code) {
                401, 403 -> WebDavSyncResult.AuthExpired
                else -> WebDavSyncResult.Failure("同步服务返回错误 (${e.code})")
            }
        } catch (_: IOException) {
            WebDavSyncResult.Offline
        } catch (e: Exception) {
            WebDavSyncResult.Failure(e.message ?: "同步失败")
        }
    }

    suspend fun uploadBook(config: WebDavConfig, localFile: File, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!localFile.exists() || sha256.isBlank()) {
                return@withContext Result.failure(IOException("本地书籍文件不存在"))
            }
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            if (remoteExists(config, endpoint)) return@withContext Result.success(Unit)
            var conn: HttpURLConnection? = null
            try {
                ensureRemoteDirs(config)
                conn = openAuthConnection(endpoint, "PUT", config.user, config.password).apply {
                    doOutput = true
                    readTimeout = 60_000
                    setRequestProperty("Content-Type", "application/epub+zip")
                    setFixedLengthStreamingMode(localFile.length())
                }
                localFile.inputStream().use { input ->
                    conn.outputStream.use { output -> input.copyTo(output) }
                }
                val code = conn.responseCode
                if (code in 200..299) Result.success(Unit) else Result.failure(HttpStatusException(code))
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun deleteRemoteBook(config: WebDavConfig, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (sha256.isBlank()) return@withContext Result.success(Unit)
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            var conn: HttpURLConnection? = null
            try {
                conn = openAuthConnection(endpoint, "DELETE", config.user, config.password)
                val code = conn.responseCode
                if (code in 200..299 || code == 404) Result.success(Unit)
                else Result.failure(HttpStatusException(code))
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                conn?.disconnect()
            }
        }

    fun downloadBook(config: WebDavConfig, sha256: String, targetFile: File): Flow<Int> = flow {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
        val tempFile = File(targetFile.parentFile, "dl-${System.nanoTime()}.epub")
        var conn: HttpURLConnection? = null
        try {
            conn = openAuthConnection(endpoint, "GET", config.user, config.password).apply {
                readTimeout = 60_000
            }
            if (conn.responseCode !in 200..299) {
                throw HttpStatusException(conn.responseCode)
            }
            val total = conn.contentLengthLong.coerceAtLeast(1L)
            var downloaded = 0L
            var lastEmitted = -1
            conn.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                        if (pct >= lastEmitted + 5) {
                            emit(pct)
                            lastEmitted = pct
                        }
                    }
                }
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            emit(100)
        } catch (e: Exception) {
            tempFile.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    private fun ensureRemoteDirs(config: WebDavConfig) {
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_ROOT_DIR")
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR")
    }

    private fun mkcolIgnoreExists(config: WebDavConfig, url: String) {
        var conn: HttpURLConnection? = null
        try {
            conn = openAuthConnection(url, "MKCOL", config.user, config.password)
            conn.responseCode // 201 Created, 405 Already Exists, etc.
        } catch (_: Exception) {
            // Best-effort; subsequent GET/PUT will surface real errors.
        } finally {
            conn?.disconnect()
        }
    }

    private fun remoteExists(config: WebDavConfig, url: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(url, "HEAD", config.user, config.password)
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchRemoteSnapshot(config: WebDavConfig): Pair<SyncSnapshot?, String?> {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(endpoint, "GET", config.user, config.password)
            when (val code = conn.responseCode) {
                404 -> null to null
                in 200..299 -> {
                    val etag = conn.getHeaderField("ETag")
                    val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    deserializeSnapshot(text) to etag
                }
                else -> throw HttpStatusException(code)
            }
        } finally {
            conn?.disconnect()
        }
    }

    private sealed interface UploadSnapshotResult {
        data class Ok(val etag: String?) : UploadSnapshotResult
        data object Conflict : UploadSnapshotResult
    }

    private fun uploadRemoteSnapshot(
        config: WebDavConfig,
        snapshot: SyncSnapshot,
        ifMatchEtag: String?
    ): UploadSnapshotResult {
        val payload = serializeSnapshot(snapshot).toByteArray(Charsets.UTF_8)
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(endpoint, "PUT", config.user, config.password).apply {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (!ifMatchEtag.isNullOrBlank()) {
                    setRequestProperty("If-Match", ifMatchEtag)
                }
                setFixedLengthStreamingMode(payload.size)
            }
            conn.outputStream.use { it.write(payload) }
            when (val code = conn.responseCode) {
                in 200..299 -> UploadSnapshotResult.Ok(conn.getHeaderField("ETag"))
                412 -> UploadSnapshotResult.Conflict
                else -> throw HttpStatusException(code)
            }
        } finally {
            conn?.disconnect()
        }
    }

    private fun openAuthConnection(
        endpoint: String,
        method: String,
        user: String,
        password: String
    ): HttpURLConnection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = 10_000
        readTimeout = 20_000
        val rawAuth = "$user:$password".toByteArray(Charsets.UTF_8)
        val encoded = Base64.encodeToString(rawAuth, Base64.NO_WRAP)
        setRequestProperty("Authorization", "Basic $encoded")
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    companion object {
        private const val REMOTE_ROOT_DIR = "yuedu"
        private const val REMOTE_BOOKS_DIR = "yuedu/books"
        private const val REMOTE_STATE_PATH = "yuedu/sync_state.json"

        fun serializeSnapshot(snapshot: SyncSnapshot): String {
            val root = JSONObject()
            root.put("schemaVersion", snapshot.schemaVersion)
            root.put("updatedAt", snapshot.updatedAt)

            val booksArr = JSONArray()
            snapshot.books.forEach { b ->
                booksArr.put(
                    JSONObject().apply {
                        put("id", b.id)
                        put("sha256", b.sha256)
                        put("title", b.title)
                        put("author", b.author)
                        put("description", b.description)
                        put("sizeText", b.sizeText)
                        put("remoteFileName", b.remoteFileName)
                        put("progressPct", b.progressPct)
                        put("status", b.status.name)
                        put("locator", b.locator?.serialize().orEmpty())
                        put("updatedAt", b.updatedAt)
                    }
                )
            }
            root.put("books", booksArr)

            val notesArr = JSONArray()
            snapshot.notes.forEach { n ->
                notesArr.put(
                    JSONObject().apply {
                        put("id", n.id)
                        put("bookId", n.bookId)
                        put("time", n.time)
                        put("quoteText", n.quoteText)
                        put("noteText", n.noteText)
                        put("updatedAt", n.updatedAt)
                    }
                )
            }
            root.put("notes", notesArr)

            val delNotesArr = JSONArray()
            snapshot.deletedNoteIds.forEach(delNotesArr::put)
            root.put("deletedNoteIds", delNotesArr)

            val delBooksArr = JSONArray()
            snapshot.deletedBookHashes.forEach(delBooksArr::put)
            root.put("deletedBookHashes", delBooksArr)

            return root.toString()
        }

        fun deserializeSnapshot(json: String): SyncSnapshot {
            val root = JSONObject(json)
            val books = mutableListOf<SyncBookItem>()
            root.optJSONArray("books")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val status = runCatching { BookReadingStatus.valueOf(o.optString("status")) }
                        .getOrDefault(BookReadingStatus.UNREAD)
                    val sha256 = o.optString("sha256")
                    val id = o.optString("id").ifBlank { sha256 }
                    books += SyncBookItem(
                        id = id,
                        sha256 = sha256.ifBlank { id },
                        title = o.optString("title"),
                        author = o.optString("author"),
                        description = o.optString("description"),
                        sizeText = o.optString("sizeText"),
                        remoteFileName = o.optString("remoteFileName").ifBlank { "${sha256.ifBlank { id }}.epub" },
                        progressPct = o.optInt("progressPct", 0),
                        status = status,
                        locator = Locator.deserialize(o.optString("locator").takeIf(String::isNotBlank)),
                        updatedAt = o.optLong("updatedAt", 0L)
                    )
                }
            }
            val notes = mutableListOf<ThoughtNote>()
            root.optJSONArray("notes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    notes += ThoughtNote(
                        id = id,
                        bookId = o.optString("bookId"),
                        time = o.optString("time"),
                        quoteText = o.optString("quoteText"),
                        noteText = o.optString("noteText"),
                        updatedAt = o.optLong("updatedAt", 0L)
                    )
                }
            }
            val delNotes = mutableSetOf<String>()
            root.optJSONArray("deletedNoteIds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf(String::isNotBlank)?.let(delNotes::add)
                }
            }
            val delBooks = mutableSetOf<String>()
            root.optJSONArray("deletedBookHashes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf(String::isNotBlank)?.let(delBooks::add)
                }
            }
            return SyncSnapshot(
                schemaVersion = root.optInt("schemaVersion", 1),
                updatedAt = root.optLong("updatedAt", 0L),
                books = books,
                notes = notes,
                deletedNoteIds = delNotes,
                deletedBookHashes = delBooks
            )
        }
    }
}
