package com.yuedu.reader.data.db

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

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
                    .setDriver(BundledSQLiteDriver())
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
