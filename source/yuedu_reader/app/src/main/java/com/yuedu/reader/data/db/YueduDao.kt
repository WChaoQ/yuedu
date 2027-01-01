package com.yuedu.reader.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books")
    suspend fun getAll(): List<BookEntity>

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(books: List<BookEntity>)

    @Query("UPDATE books SET progressPct = :pct, status = :status, locatorJson = :locatorJson, progressUpdatedAt = :ts, updatedAt = :ts WHERE id = :id")
    suspend fun updateProgress(id: String, pct: Int, status: String, locatorJson: String?, ts: Long)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM thought_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ThoughtNoteEntity>>

    @Query("SELECT * FROM thought_notes WHERE bookId = :bookId ORDER BY updatedAt DESC")
    fun observeForBook(bookId: String): Flow<List<ThoughtNoteEntity>>

    @Query("SELECT * FROM thought_notes")
    suspend fun getAll(): List<ThoughtNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: ThoughtNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notes: List<ThoughtNoteEntity>)

    @Query("DELETE FROM thought_notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TombstoneDao {
    @Query("SELECT * FROM deleted_tombstones")
    suspend fun getAll(): List<DeletedTombstoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tombstone: DeletedTombstoneEntity)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC")
    suspend fun getPending(): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun markDone(id: String)

    @Query("UPDATE sync_queue SET retryCount = retryCount + 1 WHERE id = :id")
    suspend fun incrementRetry(id: String)
}
