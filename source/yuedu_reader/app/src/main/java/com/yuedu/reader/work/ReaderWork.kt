package com.yuedu.reader.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.PersistedAppState
import com.yuedu.reader.data.PersistedBookRecord
import com.yuedu.reader.data.ReaderRepository
import com.yuedu.reader.data.StoreLoadResult
import com.yuedu.reader.engine.EpubPackageParser
import com.yuedu.reader.engine.SyncBookItem
import com.yuedu.reader.engine.SyncMergeEngine
import com.yuedu.reader.engine.SyncSnapshot
import com.yuedu.reader.engine.WebDavConfig
import com.yuedu.reader.engine.WebDavSyncEngine
import com.yuedu.reader.engine.WebDavSyncResult
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext

object ReaderWork {
    const val BACKGROUND_SYNC = "yuedu-background-sync"
    const val DOWNLOAD_TAG = "yuedu-book-download"
    const val DOWNLOAD_BOOK_TAG = "yuedu-download-book:"
    const val DOWNLOAD_SHA_TAG = "yuedu-download-sha:"

    fun enqueueBackgroundSync(context: Context, wifiOnly: Boolean) {
        val request = OneTimeWorkRequestBuilder<BackgroundSyncWorker>()
            .setConstraints(networkConstraints(wifiOnly))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            BACKGROUND_SYNC,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun enqueueDownload(
        context: Context,
        bookId: String,
        sha256: String,
        wifiOnly: Boolean
    ): Pair<String, OneTimeWorkRequest> {
        val uniqueName = "yuedu-download-$sha256"
        val request = OneTimeWorkRequestBuilder<BookDownloadWorker>()
            .setInputData(
                workDataOf(
                    BookDownloadWorker.BOOK_ID to bookId,
                    BookDownloadWorker.SHA256 to sha256,
                    BookDownloadWorker.WIFI_ONLY to wifiOnly
                )
            )
            .setConstraints(networkConstraints(wifiOnly))
            .addTag(DOWNLOAD_TAG)
            .addTag("$DOWNLOAD_BOOK_TAG$bookId")
            .addTag("$DOWNLOAD_SHA_TAG$sha256")
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(uniqueName, ExistingWorkPolicy.KEEP, request)
        return uniqueName to request
    }

    fun cancelDownload(context: Context, uniqueName: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueName)
    }

    fun cancelDownloads(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(DOWNLOAD_TAG)
    }

    fun cancelBackgroundSync(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(BACKGROUND_SYNC)
    }

    private fun networkConstraints(wifiOnly: Boolean) = Constraints.Builder()
        .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
        .build()
}

internal object SyncStateMapper {
    fun snapshot(state: PersistedAppState): SyncSnapshot = SyncSnapshot(
        books = state.books.map { record ->
            val book = record.book
            val hash = record.sha256.ifBlank { book.sha256.ifBlank { book.id } }
            SyncBookItem(
                id = book.id,
                sha256 = hash,
                title = book.title,
                author = book.author,
                description = book.description,
                sizeText = book.sizeText,
                remoteFileName = "$hash.epub",
                progressPct = book.progressPct,
                status = book.status,
                locator = record.locator,
                updatedAt = record.updatedAt.takeIf { it > 0L } ?: book.updatedAt,
                addedAt = record.addedAt.takeIf { it > 0L } ?: book.addedAt,
                progressUpdatedAt = record.progressUpdatedAt
            )
        },
        notes = state.notes,
        deletedNoteIds = state.deletedNoteIds,
        deletedBookHashes = state.deletedBookHashes
    )

    fun merge(
        current: PersistedAppState,
        incoming: SyncSnapshot,
        conflictTag: String
    ): PersistedAppState {
        val merged = SyncMergeEngine.mergeSnapshots(snapshot(current), incoming, conflictTag)
        val localByHash = current.books.associateBy { it.sha256.ifBlank { it.book.sha256.ifBlank { it.book.id } } }
        val records = merged.books.mapNotNull { remote ->
            val hash = remote.sha256.ifBlank { remote.id }
            val addedAt = remote.addedAt.takeIf { it > 0L } ?: remote.updatedAt
            val deletedAt = merged.deletedBookHashes[hash]
            if (deletedAt != null && deletedAt > addedAt) return@mapNotNull null

            val local = localByHash[hash]
            val localPath = local?.filePath?.takeIf { File(it).isFile }
            val book = local?.book?.copy(
                title = remote.title,
                author = remote.author,
                description = remote.description,
                sizeText = remote.sizeText,
                progressPct = remote.progressPct,
                status = remote.status,
                isDownloaded = localPath != null,
                sha256 = hash,
                addedAt = addedAt,
                updatedAt = remote.updatedAt,
                progressUpdatedAt = remote.progressUpdatedAt
            ) ?: Book(
                id = hash,
                title = remote.title,
                author = remote.author,
                status = remote.status,
                progressPct = remote.progressPct,
                sizeText = remote.sizeText,
                description = remote.description,
                isDownloaded = false,
                sha256 = hash,
                addedAt = addedAt,
                updatedAt = remote.updatedAt,
                progressUpdatedAt = remote.progressUpdatedAt
            )
            PersistedBookRecord(
                book = book,
                filePath = localPath,
                sha256 = hash,
                locator = remote.locator,
                addedAt = addedAt,
                updatedAt = remote.updatedAt,
                progressUpdatedAt = remote.progressUpdatedAt
            )
        }
        return current.copy(
            books = records,
            notes = merged.notes,
            deletedNoteIds = merged.deletedNoteIds,
            deletedBookHashes = merged.deletedBookHashes
        )
    }
}

class BackgroundSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val repository = ReaderRepository(applicationContext)
        val loaded = repository.loadState()
        if (loaded !is StoreLoadResult.Success) {
            return if (loaded == StoreLoadResult.NoFile) Result.success() else Result.failure()
        }
        val storedState = loaded.state
        if (!storedState.hasAccount) return Result.success()
        if (!storedState.switches.autoSync) return Result.success()
        if (storedState.switches.wifiOnly && !repository.isWifiConnected()) return Result.retry()
        if (repository.isWriteBlocked) return Result.failure()
        val password = withContext(Dispatchers.IO) { repository.loadWebDavPassword() }
        if (password.isBlank()) return Result.failure()

        val config = WebDavConfig(storedState.webDavUrl, storedState.webDavUser, password)
        val engine = WebDavSyncEngine()
        val conflictTag = applicationContext.getString(R.string.sync_conflict_note_tag)
        return when (val result = engine.syncSnapshot(config, SyncStateMapper.snapshot(storedState), storedState.webDavEtag, conflictTag)) {
            is WebDavSyncResult.Success -> {
                var failedBookOperations = false
                val latestLoad = repository.loadState()
                if (latestLoad !is StoreLoadResult.Success || !latestLoad.state.hasAccount) return Result.success()
                var latest = SyncStateMapper.merge(latestLoad.state, result.merged, conflictTag)
                val uploadedHashes = latest.uploadedBookHashes.toMutableSet()
                val deletedRemoteHashes = latest.deletedRemoteBookHashes.toMutableSet()
                val liveHashes = latest.books.map { it.sha256.ifBlank { it.book.sha256 } }.toSet()

                latest.books.forEach { record ->
                    val hash = record.sha256.ifBlank { record.book.sha256 }
                    val path = record.filePath
                    val localFile = path?.let(::File)
                    val deletedAt = latest.deletedBookHashes[hash]
                    val stillAlive = deletedAt == null || record.addedAt >= deletedAt
                    if (stillAlive && localFile?.isFile == true && hash !in uploadedHashes) {
                        if (engine.uploadBook(config, localFile, hash).isSuccess) {
                            uploadedHashes += hash
                            deletedRemoteHashes -= hash
                        } else {
                            failedBookOperations = true
                        }
                    }
                }

                latest.deletedBookHashes.forEach { (hash, _) ->
                    if (hash !in liveHashes && hash !in deletedRemoteHashes) {
                        if (engine.deleteRemoteBook(config, hash).isSuccess) {
                            deletedRemoteHashes += hash
                            uploadedHashes -= hash
                        } else {
                            failedBookOperations = true
                        }
                    }
                }

                if (latest.switches.autoDownload) {
                    latest.books.forEachIndexed { index, record ->
                        if (record.filePath != null && File(record.filePath).isFile) return@forEachIndexed
                        val target = File(repository.booksDir, "${record.sha256.ifBlank { record.book.sha256 }}.epub")
                        try {
                            engine.downloadBook(config, record.sha256.ifBlank { record.book.sha256 }, target).collect { }
                            val parsed = withContext(Dispatchers.IO) { EpubPackageParser.parseMetadataOnly(target) }
                            if (parsed is EpubPackageParser.ParseResult.Success) {
                                latest = latest.copy(books = latest.books.toMutableList().apply {
                                    this[index] = record.copy(
                                        book = record.book.copy(isDownloaded = true),
                                        filePath = target.absolutePath
                                    )
                                })
                            } else {
                                target.delete()
                                failedBookOperations = true
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            failedBookOperations = true
                        }
                    }
                }

                val downloadedByHash = latest.books
                    .filter { it.filePath?.let { path -> File(path).isFile } == true }
                    .associateBy { it.sha256.ifBlank { it.book.sha256 } }
                val saveSucceeded = repository.updateState { current ->
                    if (!current.hasAccount) current
                    else {
                        val mergedCurrent = SyncStateMapper.merge(current, result.merged, conflictTag)
                        val booksWithDownloads = mergedCurrent.books.map { record ->
                            val downloaded = downloadedByHash[record.sha256.ifBlank { record.book.sha256 }]
                            val downloadedPath = downloaded?.filePath?.takeIf { File(it).isFile }
                            if (downloadedPath != null) {
                                record.copy(book = record.book.copy(isDownloaded = true), filePath = downloadedPath)
                            } else record
                        }
                        mergedCurrent.copy(
                            books = booksWithDownloads,
                            webDavEtag = result.etag,
                            uploadedBookHashes = (current.uploadedBookHashes + uploadedHashes) - deletedRemoteHashes,
                            deletedRemoteBookHashes = (current.deletedRemoteBookHashes + deletedRemoteHashes) - uploadedHashes
                        )
                    }
                }
                if (!saveSucceeded) return Result.retry()
                if (failedBookOperations) Result.retry() else Result.success()
            }
            WebDavSyncResult.AuthExpired, WebDavSyncResult.VersionTooOld -> Result.failure()
            WebDavSyncResult.Offline, is WebDavSyncResult.Failure -> Result.retry()
        }
    }
}

class BookDownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val bookId = inputData.getString(BOOK_ID) ?: return Result.failure()
        val sha256 = inputData.getString(SHA256) ?: return Result.failure()
        val wifiOnly = inputData.getBoolean(WIFI_ONLY, false)
        val repository = ReaderRepository(applicationContext)
        val loaded = repository.loadState()
        if (loaded !is StoreLoadResult.Success) return Result.failure()
        val state = loaded.state
        if (!state.hasAccount) return Result.failure()
        if (wifiOnly && !repository.isWifiConnected()) return Result.retry()
        val record = state.books.firstOrNull {
            it.book.id == bookId && it.sha256.ifBlank { it.book.sha256 } == sha256
        } ?: return Result.success()
        val password = withContext(Dispatchers.IO) { repository.loadWebDavPassword() }
        if (password.isBlank()) return Result.failure()
        val config = WebDavConfig(state.webDavUrl, state.webDavUser, password)
        val target = File(repository.booksDir, "$sha256.epub")

        return try {
            if (!target.isFile) {
                WebDavSyncEngine().downloadBook(config, sha256, target).collect { progress ->
                    setProgress(workDataOf(PROGRESS to progress))
                }
            }
            val parsed = withContext(Dispatchers.IO) { EpubPackageParser.parseMetadataOnly(target) }
            if (parsed !is EpubPackageParser.ParseResult.Success) {
                target.delete()
                return Result.failure(workDataOf(ERROR to ""))
            }
            var bookStillExists = false
            val updated = repository.updateState { current ->
                if (!current.hasAccount) return@updateState current
                val currentRecord = current.books.firstOrNull {
                    it.book.id == bookId && it.sha256.ifBlank { it.book.sha256 } == sha256
                } ?: return@updateState current
                bookStillExists = true
                current.copy(books = current.books.map {
                    if (it === currentRecord) currentRecord.copy(
                        book = currentRecord.book.copy(isDownloaded = true),
                        filePath = target.absolutePath
                    ) else it
                })
            }
            if (!updated) return Result.retry()
            if (!bookStillExists) {
                target.delete()
                return Result.success()
            }
            Result.success(workDataOf(BOOK_ID to bookId, FILE_PATH to target.absolutePath))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val BOOK_ID = "book_id"
        const val SHA256 = "sha256"
        const val PROGRESS = "progress"
        const val FILE_PATH = "file_path"
        const val ERROR = "error"
        const val WIFI_ONLY = "wifi_only"
    }
}
