package com.yuedu.reader.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Primary persistent database replacing the monolithic JSON file.
 * Clean v1 schema with destructive fallback (no legacy JSON migration required).
 */
@Database(
    entities = [
        BookEntity::class,
        ThoughtNoteEntity::class,
        DeletedTombstoneEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class YueduDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun noteDao(): NoteDao
    abstract fun tombstoneDao(): TombstoneDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var instance: YueduDatabase? = null

        fun getInstance(context: Context): YueduDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    YueduDatabase::class.java,
                    "yuedu_reader.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
