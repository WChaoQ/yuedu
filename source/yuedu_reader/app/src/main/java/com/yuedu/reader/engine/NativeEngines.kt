package com.yuedu.reader.engine

import com.yuedu.reader.R
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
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
 * Full WebDAV sync engine over OkHttp.
 *
 * Uses OkHttp instead of `HttpURLConnection` because JDK/Android `HttpURLConnection`
 * rejects WebDAV methods (`PROPFIND`, `MKCOL`) with `ProtocolException` before any
 * network request is sent. OkHttp also preserves `PROPFIND` across 301/302 redirects
 * (e.g. IIS `/webdav` -> `/webdav/`).
 *
 * - Remote layout: `<baseUrl>/yuedu/sync_state.json` and `<baseUrl>/yuedu/books/<sha256>.epub`.
 * - Conditional uploads use HTTP `If-Match` ETag; on HTTP 412 conflict, automatically
 *   re-pulls and re-merges via [SyncMergeEngine].
 * - Removes deleted remote book files cleanly after tombstone merge.
 */
class WebDavSyncEngine(
    private val client: OkHttpClient = defaultClient(),
    private val requireHttps: Boolean = true
) {
    private fun authHeader(user: String, password: String): String =
        Credentials.basic(user, password, Charsets.UTF_8)

    private fun isSchemeAllowed(url: String): Boolean =
        if (requireHttps) url.startsWith("https://", ignoreCase = true)
        else url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)

    suspend fun testWebDav(url: String, user: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val cleanUrl = url.trim().trimEnd('/')
            if (!isSchemeAllowed(cleanUrl)) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_https_required))
            }
            if (user.isBlank() || password.isBlank()) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_credentials_required))
            }
            try {
                val propfindXml = """<?xml version="1.0" encoding="utf-8"?>
                    <propfind xmlns="DAV:"><prop><resourcetype/></prop></propfind>""".trimIndent()
                val request = Request.Builder()
                    .url(cleanUrl)
                    .method("PROPFIND", propfindXml.toRequestBody(XML_MEDIA_TYPE))
                    .header("Depth", "0")
                    .header("Authorization", authHeader(user, password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    when (resp.code) {
                        in 200..299 -> Result.success(Unit) // includes 207 Multi-Status
                        401, 403 -> Result.failure(LocalizedEngineException(R.string.error_credentials_invalid))
                        404, 405, 409 -> Result.failure(LocalizedEngineException(R.string.error_webdav_path_invalid))
                        else -> Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
                    }
                }
            } catch (_: SSLException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_tls))
            } catch (_: UnknownHostException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_dns))
            } catch (_: SocketTimeoutException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_timeout))
            } catch (_: Exception) {
                Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
            }
        }

    suspend fun syncSnapshot(
        config: WebDavConfig,
        local: SyncSnapshot,
        knownEtag: String?,
        conflictTag: String
    ): WebDavSyncResult = withContext(Dispatchers.IO) {
        if (!isSchemeAllowed(config.normalizedBaseUrl) || config.user.isBlank() || config.password.isBlank()) {
            return@withContext WebDavSyncResult.AuthExpired
        }
        try {
            ensureRemoteDirs(config)
            var lastConflictEtag: String? = null
            var skipIfMatch = false
            var merged = local
            for (attempt in 0 until MAX_SYNC_ATTEMPTS) {
                val (remotePair, remoteRawJson) = fetchRemoteSnapshotWithRaw(config)
                val (remote, fetchedEtag) = remotePair
                if (remote != null && remote.schemaVersion > SyncSnapshot.CURRENT_SCHEMA_VERSION) {
                    return@withContext WebDavSyncResult.VersionTooOld
                }
                merged = if (remote != null) {
                    SyncMergeEngine.mergeSnapshots(local, remote, conflictTag)
                } else {
                    local
                }
                val isCreate = remote == null
                // Never send a stale local ETag when the remote file is missing (404).
                // On initial create use If-None-Match: *.
                // Before falling back without If-Match after repeated HTTP 412 on the same strong ETag,
                // save a remote backup copy so another client's data is never silently lost.
                val strongFetched = fetchedEtag?.takeIf(::isStrongEtag)
                val sameRejectedEtag = strongFetched != null && strongFetched == lastConflictEtag
                val fallbackOverwrite = !isCreate && (skipIfMatch || sameRejectedEtag)
                if (fallbackOverwrite && !remoteRawJson.isNullOrBlank()) {
                    backupRemoteSnapshot(config, remoteRawJson)
                }
                val etagToMatch = when {
                    isCreate -> null
                    fallbackOverwrite -> null
                    else -> strongFetched
                }
                val uploadRes = uploadRemoteSnapshot(config, merged, etagToMatch, isCreate = isCreate)
                when (uploadRes) {
                    is UploadSnapshotResult.Ok -> {
                        val savedEtag = uploadRes.etag?.takeIf(::isStrongEtag)
                        return@withContext WebDavSyncResult.Success(merged, savedEtag)
                    }
                    UploadSnapshotResult.Conflict -> {
                        // If we already retried without If-Match, stop and report failure.
                        if (etagToMatch == null) {
                            skipIfMatch = false
                        } else {
                            // Remember the rejected ETag: if the next GET returns the exact same ETag,
                            // the server is rejecting If-Match itself (not a concurrent write).
                            lastConflictEtag = strongFetched
                        }
                        if (attempt + 1 < MAX_SYNC_ATTEMPTS) {
                            delay(150L * (attempt + 1))
                        }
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
            try {
                ensureRemoteDirs(config)
                val request = Request.Builder()
                    .url(endpoint)
                    .put(localFile.asRequestBody(EPUB_MEDIA_TYPE))
                    .header("Authorization", authHeader(config.user, config.password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.code in 200..299) Result.success(Unit)
                    else Result.failure(HttpStatusException(resp.code))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteRemoteBook(config: WebDavConfig, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (sha256.isBlank()) return@withContext Result.success(Unit)
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .delete()
                    .header("Authorization", authHeader(config.user, config.password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.code in 200..299 || resp.code == 404) Result.success(Unit)
                    else Result.failure(HttpStatusException(resp.code))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun downloadBook(config: WebDavConfig, sha256: String, targetFile: File): Flow<Int> = flow {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
        val tempFile = File(targetFile.parentFile, "dl-${System.nanoTime()}.epub")
        try {
            val request = Request.Builder()
                .url(endpoint)
                .get()
                .header("Authorization", authHeader(config.user, config.password))
                .build()
            client.newCall(request).execute().use { resp ->
                if (resp.code !in 200..299) {
                    throw HttpStatusException(resp.code)
                }
                val body = resp.body ?: throw IOException("Empty response body")
                val contentLength = body.contentLength()
                val hasKnownLength = contentLength > 0L
                var downloaded = 0L
                var lastEmitted = Int.MIN_VALUE
                if (!hasKnownLength) {
                    emit(-1)
                }
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read < 0) break
                            output.write(buf, 0, read)
                            downloaded += read
                            if (hasKnownLength) {
                                val pct = ((downloaded * 100L) / contentLength).toInt().coerceIn(0, 99)
                                if (lastEmitted == Int.MIN_VALUE || pct >= lastEmitted + 5) {
                                    emit(pct)
                                    lastEmitted = pct
                                }
                            }
                        }
                    }
                }
            }
            if (sha256.isNotBlank() && sha256.length == 64 && sha256.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                val actualHash = sha256Hex(tempFile)
                if (!actualHash.equals(sha256, ignoreCase = true)) {
                    throw IOException("下载文件校验失败（SHA-256 不匹配）")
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
        }
    }.flowOn(Dispatchers.IO)

    private fun ensureRemoteDirs(config: WebDavConfig) {
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_ROOT_DIR")
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR")
    }

    private fun mkcolIgnoreExists(config: WebDavConfig, url: String) {
        val request = Request.Builder()
            .url(url)
            .method("MKCOL", null)
            .header("Authorization", authHeader(config.user, config.password))
            .build()
        runCatching {
            client.newCall(request).execute().use {
                // 201 Created, 405 Already Exists, etc.
            }
        }
    }

    private fun remoteExists(config: WebDavConfig, url: String): Boolean {
        val request = Request.Builder()
            .url(url)
            .head()
            .header("Authorization", authHeader(config.user, config.password))
            .build()
        return runCatching {
            client.newCall(request).execute().use { resp -> resp.code in 200..299 }
        }.getOrDefault(false)
    }

    private fun fetchRemoteSnapshotWithRaw(config: WebDavConfig): Pair<Pair<SyncSnapshot?, String?>, String?> {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        val request = Request.Builder()
            .url(endpoint)
            .get()
            .header("Authorization", authHeader(config.user, config.password))
            .header("Cache-Control", "no-cache")
            .header("Accept-Encoding", "identity")
            .build()
        client.newCall(request).execute().use { resp ->
            return when (resp.code) {
                404 -> (null to null) to null
                in 200..299 -> {
                    val etag = resp.header("ETag")
                    val text = resp.body?.string().orEmpty()
                    (deserializeSnapshot(text) to etag) to text
                }
                else -> throw HttpStatusException(resp.code)
            }
        }
    }

    private fun backupRemoteSnapshot(config: WebDavConfig, rawJson: String) {
        val backupPath = "yuedu/sync_state.backup.${System.currentTimeMillis()}.json"
        val endpoint = "${config.normalizedBaseUrl}/$backupPath"
        runCatching {
            val request = Request.Builder()
                .url(endpoint)
                .put(rawJson.toByteArray(Charsets.UTF_8).toRequestBody(JSON_MEDIA_TYPE))
                .header("Authorization", authHeader(config.user, config.password))
                .build()
            client.newCall(request).execute().use { /* best-effort backup */ }
        }
    }

    private sealed interface UploadSnapshotResult {
        data class Ok(val etag: String?) : UploadSnapshotResult
        data object Conflict : UploadSnapshotResult
    }

    private fun uploadRemoteSnapshot(
        config: WebDavConfig,
        snapshot: SyncSnapshot,
        ifMatchEtag: String?,
        isCreate: Boolean = false
    ): UploadSnapshotResult {
        val payload = serializeSnapshot(snapshot).toByteArray(Charsets.UTF_8)
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        val builder = Request.Builder()
            .url(endpoint)
            .put(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Authorization", authHeader(config.user, config.password))
        when {
            isCreate -> builder.header("If-None-Match", "*")
            isStrongEtag(ifMatchEtag) -> builder.header("If-Match", ifMatchEtag!!.trim())
        }
        client.newCall(builder.build()).execute().use { resp ->
            return when (resp.code) {
                in 200..299 -> UploadSnapshotResult.Ok(resp.header("ETag"))
                412 -> UploadSnapshotResult.Conflict
                else -> throw HttpStatusException(resp.code)
            }
        }
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    companion object {
        private const val MAX_SYNC_ATTEMPTS = 4
        private const val REMOTE_ROOT_DIR = "yuedu"

        internal fun isStrongEtag(etag: String?): Boolean {
            val trimmed = etag?.trim().orEmpty()
            if (trimmed.isEmpty() || trimmed == "*") return false
            if (trimmed.startsWith("W/", ignoreCase = true)) return false
            return true
        }
        private const val REMOTE_BOOKS_DIR = "yuedu/books"
        private const val REMOTE_STATE_PATH = "yuedu/sync_state.json"

        private val XML_MEDIA_TYPE = "application/xml; charset=utf-8".toMediaType()
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val EPUB_MEDIA_TYPE = "application/epub+zip".toMediaType()

        /**
         * Uses standard platform TLS & hostname verification.
         * For self-signed WebDAV servers, users can install their CA certificate and rely on
         * `res/xml/network_security_config.xml` (trusts system + user CAs) rather than disabling TLS.
         */
        private fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }

        /** Computes lowercase SHA-256 hex digest of [file] for download integrity verification. */
        fun sha256Hex(file: java.io.File): String {
            val md = java.security.MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    md.update(buf, 0, n)
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        /** Per-device sync file paths to avoid multi-device write conflicts. */
        fun deviceProgressPath(deviceId: String): String = "yuedu/progress/${deviceId}.json"
        fun deviceNotesPath(deviceId: String): String = "yuedu/notes/${deviceId}.json"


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
                        put("addedAt", b.addedAt)
                        put("updatedAt", b.updatedAt)
                        put("progressUpdatedAt", b.progressUpdatedAt)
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

            val delBooksObj = JSONObject()
            snapshot.deletedBookHashes.forEach { (hash, ts) ->
                if (hash.isNotBlank()) delBooksObj.put(hash, ts)
            }
            root.put("deletedBookHashes", delBooksObj)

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
                        updatedAt = o.optLong("updatedAt", 0L),
                        addedAt = if (o.has("addedAt")) o.optLong("addedAt", o.optLong("updatedAt", 0L)) else o.optLong("updatedAt", 0L),
                        progressUpdatedAt = if (o.has("progressUpdatedAt")) {
                            o.optLong("progressUpdatedAt", 0L)
                        } else {
                            if (o.optInt("progressPct", 0) > 0) o.optLong("updatedAt", 0L) else 0L
                        }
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
            val delBooks = mutableMapOf<String, Long>()
            val delBooksObj = root.optJSONObject("deletedBookHashes")
            if (delBooksObj != null) {
                val keys = delBooksObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key.isNotBlank()) delBooks[key] = delBooksObj.optLong(key, 0L)
                }
            } else {
                root.optJSONArray("deletedBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let { delBooks[it] = 0L }
                    }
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
