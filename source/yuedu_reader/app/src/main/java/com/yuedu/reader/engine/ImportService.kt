package com.yuedu.reader.engine

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.PersistedFontRecord
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ImportOutcome(
    val importedIndices: Set<Int>,
    val failures: Map<Int, String>,
    val importedFiles: Map<Int, File> = emptyMap(),
    val importedHashes: Map<Int, String> = emptyMap()
) {
    val succeeded: Boolean get() = importedIndices.isNotEmpty()
}

object ImportHashHelper {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buf)
                if (read < 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

interface ImportService {
    suspend fun candidatesFromUris(uris: List<Uri>): List<ImportFileCandidate>
    suspend fun importFiles(selectedIndices: Set<Int>): ImportOutcome
    suspend fun importFontFromUri(uri: Uri): Result<PersistedFontRecord>
    fun registerExistingHashes(hashes: Set<String>) = Unit
}

private data class ImportUriSource(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long
)

/**
 * Storage Access Framework (SAF) importer.
 * Zero broad storage permissions required — works solely with URIs returned by
 * `OpenMultipleDocuments` (EPUB) and `OpenDocument` (TTF/OTF fonts).
 * Stores imported EPUBs atomically under `filesDir/books/<sha256>.epub`.
 */
class RealImportService(
    private val context: Context
) : ImportService {
    private var candidates = emptyList<ImportUriSource>()
    private val existingHashes = mutableSetOf<String>()

    override fun registerExistingHashes(hashes: Set<String>) {
        existingHashes.clear()
        existingHashes.addAll(hashes.filter(String::isNotBlank))
    }

    override suspend fun candidatesFromUris(uris: List<Uri>): List<ImportFileCandidate> =
        withContext(Dispatchers.IO) {
            candidates = uris.mapNotNull { uri ->
                val name = getName(uri).substringAfterLast('/')
                if (name.endsWith(".epub", ignoreCase = true) || isEpubMime(uri)) {
                    ImportUriSource(uri, name.ifBlank { "book.epub" }, getSize(uri))
                } else null
            }
            candidates.map { src -> ImportFileCandidate(src.displayName, formatSize(src.sizeBytes)) }
        }

    override suspend fun importFiles(selectedIndices: Set<Int>): ImportOutcome =
        withContext(Dispatchers.IO) {
            if (selectedIndices.isEmpty()) return@withContext ImportOutcome(emptySet(), emptyMap())
            val importedIndices = mutableSetOf<Int>()
            val importedFiles = mutableMapOf<Int, File>()
            val importedHashes = mutableMapOf<Int, String>()
            val batchHashes = mutableSetOf<String>()
            val failures = linkedMapOf<Int, String>()

            val booksDir = File(context.filesDir, "books").apply { mkdirs() }
            selectedIndices.forEach { index ->
                val source = candidates.getOrNull(index)
                if (source == null) {
                    failures[index] = "文件不存在"
                    return@forEach
                }
                val input = runCatching { context.contentResolver.openInputStream(source.uri) }.getOrNull()
                    ?: run {
                        failures[index] = "无法读取文件"
                        return@forEach
                    }

                val tempTarget = File(booksDir, "tmp-${System.nanoTime()}.epub")
                try {
                    val digest = MessageDigest.getInstance("SHA-256")
                    var copied = 0L
                    var headerRead = 0
                    val header = ByteArray(4)

                    input.use { src ->
                        tempTarget.outputStream().use { destination ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            while (true) {
                                val read = src.read(buffer)
                                if (read < 0) break
                                if (headerRead < 4) {
                                    val copyLen = minOf(4 - headerRead, read)
                                    System.arraycopy(buffer, 0, header, headerRead, copyLen)
                                    headerRead += copyLen
                                }
                                copied += read
                                if (copied > EpubPackageParser.MAX_FILE_BYTES) {
                                    throw FileTooLargeException()
                                }
                                digest.update(buffer, 0, read)
                                destination.write(buffer, 0, read)
                            }
                        }
                    }

                    if (copied == 0L) {
                        tempTarget.delete()
                        failures[index] = "EPUB 文件为空"
                        return@forEach
                    }
                    val isZip = headerRead >= 2 && header[0] == 'P'.code.toByte() && header[1] == 'K'.code.toByte()
                    if (!isZip) {
                        tempTarget.delete()
                        failures[index] = "EPUB 文件已损坏"
                        return@forEach
                    }

                    val hash = digest.digest().joinToString("") { "%02x".format(it) }
                    if (hash in existingHashes || hash in batchHashes) {
                        tempTarget.delete()
                        failures[index] = "该图书已在书库中"
                        return@forEach
                    }

                    // Store strictly by SHA-256 digest: books/<sha256>.epub
                    val target = File(booksDir, "$hash.epub")
                    if (target.exists()) target.delete()
                    if (!tempTarget.renameTo(target)) {
                        tempTarget.copyTo(target, overwrite = true)
                        tempTarget.delete()
                    }
                    batchHashes += hash
                    existingHashes += hash
                    importedIndices += index
                    importedFiles[index] = target
                    importedHashes[index] = hash
                } catch (_: FileTooLargeException) {
                    tempTarget.delete()
                    failures[index] = "超过 200 MB"
                } catch (_: Exception) {
                    tempTarget.delete()
                    failures[index] = "文件读取失败"
                }
            }
            ImportOutcome(importedIndices, failures, importedFiles, importedHashes)
        }

    /** Copies a real TTF/OTF font file selected via SAF into `filesDir/fonts/` (max 50 MB). */
    override suspend fun importFontFromUri(uri: Uri): Result<PersistedFontRecord> =
        withContext(Dispatchers.IO) {
            val rawName = getName(uri).substringAfterLast('/')
            val lower = rawName.lowercase()
            if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
                return@withContext Result.failure(IllegalArgumentException("仅支持 TTF 或 OTF 字体文件"))
            }
            val fontsDir = File(context.filesDir, "fonts").apply { mkdirs() }
            val safeFileName = sanitizeFileName(rawName)
            val tempFile = File(fontsDir, "tmp-${System.nanoTime()}-$safeFileName")
            try {
                val input = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalStateException("无法读取字体文件"))
                var copied = 0L
                input.use { src ->
                    tempFile.outputStream().use { dst ->
                        val buf = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = src.read(buf)
                            if (read < 0) break
                            copied += read
                            if (copied > MAX_FONT_BYTES) throw FileTooLargeException()
                            dst.write(buf, 0, read)
                        }
                    }
                }
                if (copied < 1024L) {
                    tempFile.delete()
                    return@withContext Result.failure(IllegalArgumentException("字体文件无效"))
                }
                val hash = ImportHashHelper.sha256(tempFile).take(12)
                val finalFile = File(fontsDir, "$hash-$safeFileName")
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                val displayName = rawName.substringBeforeLast('.').ifBlank { "自定义字体" }
                Result.success(PersistedFontRecord(name = displayName, filePath = finalFile.absolutePath))
            } catch (_: FileTooLargeException) {
                tempFile.delete()
                Result.failure(IllegalArgumentException("字体文件超过 50 MB"))
            } catch (e: Exception) {
                tempFile.delete()
                Result.failure(e)
            }
        }

    private class FileTooLargeException : RuntimeException()

    private fun isEpubMime(uri: Uri): Boolean =
        runCatching { context.contentResolver.getType(uri) }
            .getOrNull()?.equals("application/epub+zip", ignoreCase = true) == true

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .replace("..", "_")
            .trim()
            .ifBlank { "font.ttf" }

    private fun getName(uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    if (index >= 0) return cursor.getString(index).orEmpty()
                }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }

    private fun getSize(uri: Uri): Long {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(DocumentsContract.Document.COLUMN_SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    if (index >= 0) return cursor.getLong(index)
                }
            }
        }
        return 0L
    }

    private fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) "%.1f MB".format(mb) else "${bytes / 1024L} KB"
    }

    companion object {
        const val MAX_FONT_BYTES = 50L * 1024L * 1024L
    }
}
