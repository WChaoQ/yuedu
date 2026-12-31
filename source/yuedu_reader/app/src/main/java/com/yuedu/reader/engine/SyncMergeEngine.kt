package com.yuedu.reader.engine

import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.util.UUID

/**
 * Pure domain sync models & conflict-free merge rules (zero Android dependencies).
 */
data class SyncBookItem(
    val id: String,
    val sha256: String,
    val title: String,
    val author: String,
    val description: String,
    val sizeText: String,
    val remoteFileName: String,
    val progressPct: Int,
    val status: BookReadingStatus,
    val locator: Locator?,
    val updatedAt: Long,
    val addedAt: Long = updatedAt
)

data class SyncSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val updatedAt: Long = System.currentTimeMillis(),
    val books: List<SyncBookItem> = emptyList(),
    val notes: List<ThoughtNote> = emptyList(),
    val deletedNoteIds: Set<String> = emptySet(),
    val deletedBookHashes: Map<String, Long> = emptyMap()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 3
    }
}

object SyncMergeEngine {
    /**
     * Merges [local] and [remote] snapshots without losing data:
     * - Deletion tombstones (`deletedBookHashes`, `deletedNoteIds`) always win.
     * - Books merge by SHA-256; newer `updatedAt` wins.
     * - Notes merge by UUID:
     *   - If only one side has the UUID (and not deleted), keep it.
     *   - If both have the UUID with identical content, keep the newer `updatedAt`.
     *   - If both modified the same UUID concurrently to DIFFERENT content, KEEP BOTH
     *     (local keeps original UUID, remote becomes a conflict copy with a new UUID).
     */
    fun mergeSnapshots(
        local: SyncSnapshot,
        remote: SyncSnapshot,
        conflictTag: String = "【冲突保留】"
    ): SyncSnapshot {
        val deletedBookHashes = linkedMapOf<String, Long>()
        local.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }
        remote.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }
        val deletedNoteIds = local.deletedNoteIds + remote.deletedNoteIds

        val mergedBooks = linkedMapOf<String, SyncBookItem>()
        (local.books + remote.books).forEach { item ->
            val key = item.sha256.ifBlank { item.id }
            val deletedAt = deletedBookHashes[key]
            val effectiveAddedAt = item.addedAt.takeIf { it > 0L } ?: item.updatedAt
            // Only remove a book if the deletion tombstone is strictly newer than its addedAt
            if (deletedAt != null && deletedAt > effectiveAddedAt) return@forEach
            val existing = mergedBooks[key]
            if (existing == null || item.updatedAt > existing.updatedAt ||
                (item.updatedAt == existing.updatedAt && item.addedAt > existing.addedAt)
            ) {
                mergedBooks[key] = item
            }
        }

        val mergedNotes = linkedMapOf<String, ThoughtNote>()
        val localById = local.notes.filter { it.id !in deletedNoteIds }.associateBy { it.id }
        val remoteById = remote.notes.filter { it.id !in deletedNoteIds }.associateBy { it.id }

        val allIds = localById.keys + remoteById.keys
        for (id in allIds) {
            val l = localById[id]
            val r = remoteById[id]
            when {
                l != null && r == null -> mergedNotes[id] = l
                l == null && r != null -> mergedNotes[id] = r
                l != null && r != null -> {
                    val sameContent = l.quoteText == r.quoteText && l.noteText == r.noteText
                    if (sameContent) {
                        mergedNotes[id] = if (r.updatedAt > l.updatedAt) r else l
                    } else {
                        // Concurrent edits on both devices: preserve BOTH copies!
                        val newer = if (r.updatedAt > l.updatedAt) r else l
                        val older = if (r.updatedAt > l.updatedAt) l else r
                        mergedNotes[newer.id] = newer
                        val conflictNote = older.copy(
                            id = UUID.nameUUIDFromBytes(
                                "${older.id}-conflict-${older.updatedAt}".toByteArray(Charsets.UTF_8)
                            ).toString(),
                            noteText = if (older.noteText.startsWith(conflictTag)) older.noteText
                            else "$conflictTag ${older.noteText}".trim(),
                            updatedAt = maxOf(older.updatedAt, newer.updatedAt)
                        )
                        mergedNotes[conflictNote.id] = conflictNote
                    }
                }
            }
        }

        return SyncSnapshot(
            schemaVersion = SyncSnapshot.CURRENT_SCHEMA_VERSION,
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
            books = mergedBooks.values.toList(),
            notes = mergedNotes.values.sortedByDescending { it.updatedAt },
            deletedNoteIds = deletedNoteIds,
            deletedBookHashes = deletedBookHashes
        )
    }
}
