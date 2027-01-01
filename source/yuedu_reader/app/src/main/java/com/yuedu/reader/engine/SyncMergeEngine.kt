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
    val addedAt: Long = updatedAt,
    val progressUpdatedAt: Long = if (progressPct > 0) updatedAt else 0L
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
            if (existing == null) {
                mergedBooks[key] = item
            } else {
                // Keep metadata from newer updatedAt, but merge reading progress independently
                // using progressUpdatedAt so a newly imported unread book (progressUpdatedAt=0)
                // NEVER wipes cloud reading progress!
                val metaWinner = if (item.updatedAt > existing.updatedAt ||
                    (item.updatedAt == existing.updatedAt && item.addedAt > existing.addedAt)
                ) item else existing
                val progWinner = if (item.progressUpdatedAt > existing.progressUpdatedAt) item else existing
                mergedBooks[key] = metaWinner.copy(
                    progressPct = progWinner.progressPct,
                    status = progWinner.status,
                    locator = progWinner.locator,
                    progressUpdatedAt = progWinner.progressUpdatedAt
                )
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
                    val lHash = l.contentHash()
                    val rHash = r.contentHash()
                    if (lHash == rHash) {
                        val winner = if (r.updatedAt > l.updatedAt) r else l
                        mergedNotes[id] = winner.copy(baseContentHash = lHash)
                    } else {
                        // 3-way merge: only emit a conflict copy when BOTH sides changed relative to base!
                        val baseHash = l.baseContentHash ?: r.baseContentHash
                        when {
                            baseHash != null && rHash == baseHash -> {
                                // Only local changed since last sync -> local wins cleanly
                                mergedNotes[id] = l.copy(baseContentHash = lHash)
                            }
                            baseHash != null && lHash == baseHash -> {
                                // Only remote changed since last sync -> remote wins cleanly
                                mergedNotes[id] = r.copy(baseContentHash = rHash)
                            }
                            else -> {
                                // Both sides modified concurrently -> preserve BOTH copies
                                val newer = if (r.updatedAt > l.updatedAt) r else l
                                val older = if (r.updatedAt > l.updatedAt) l else r
                                val newerHash = newer.contentHash()
                                mergedNotes[newer.id] = newer.copy(baseContentHash = newerHash)
                                val conflictNote = older.copy(
                                    id = UUID.nameUUIDFromBytes(
                                        "${older.id}-conflict-${older.updatedAt}".toByteArray(Charsets.UTF_8)
                                    ).toString(),
                                    noteText = if (older.noteText.startsWith(conflictTag)) older.noteText
                                    else "$conflictTag ${older.noteText}".trim(),
                                    updatedAt = maxOf(older.updatedAt, newer.updatedAt),
                                    baseContentHash = older.contentHash()
                                )
                                mergedNotes[conflictNote.id] = conflictNote
                            }
                        }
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
