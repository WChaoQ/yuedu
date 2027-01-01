package com.yuedu.reader.data.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Room entities for Yuedu Reader (clean v1 schema, no legacy JSON migration).
 */
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val sha256: String,
    val title: String,
    val author: String,
    val status: String,
    val progressPct: Int,
    val sizeText: String,
    val description: String,
    val isDownloaded: Boolean,
    val remoteFileName: String = "",
    val locatorJson: String? = null,
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val progressUpdatedAt: Long = 0L
)

@Entity(tableName = "thought_notes")
data class ThoughtNoteEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val time: String,
    val quoteText: String,
    val noteText: String,
    val updatedAt: Long,
    val baseContentHash: String? = null,
    val startLocatorJson: String? = null,
    val endLocatorJson: String? = null
)

@Entity(tableName = "deleted_tombstones")
data class DeletedTombstoneEntity(
    @PrimaryKey val key: String,
    val kind: String, // "book" or "note"
    val deletedAt: Long
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val action: String, // "UPLOAD_BOOK", "DELETE_REMOTE_BOOK"
    val bookId: String,
    val remotePath: String,
    val sha256: String = "",
    val retryCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
