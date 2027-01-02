package com.yuedu.reader.engine

import com.yuedu.reader.data.Book
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.LocalStore
import com.yuedu.reader.data.PersistedAppState
import com.yuedu.reader.data.PersistedBookRecord
import com.yuedu.reader.data.StoreLoadResult
import com.yuedu.reader.data.SwitchSettings
import com.yuedu.reader.data.ThoughtNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMergeAndStoreTest {

    @Test
    fun corruptStateJsonReturnsCorruptResult() {
        val result = LocalStore.parseStateJson("{invalid-json")
        assertTrue(result is StoreLoadResult.Corrupt)
    }

    @Test
    fun newerSchemaVersionReturnsVersionTooNew() {
        val result = LocalStore.parseStateJson("""{"schemaVersion": 99}""")
        assertTrue(result is StoreLoadResult.VersionTooNew)
    }

    @Test
    fun stateRoundTripPreservesCloudOnlyBooksAndTombstones() {
        val cloudBook = Book(
            id = "sha-cloud-1",
            title = "云端书",
            author = "作者",
            status = BookReadingStatus.UNREAD,
            progressPct = 12,
            sizeText = "2.1 MB",
            description = "未下载到本机",
            isDownloaded = false,
            sha256 = "sha-cloud-1",
            updatedAt = 1000L
        )
        val note = ThoughtNote(
            id = "550e8400-e29b-41d4-a716-446655440000",
            bookId = "sha-cloud-1",
            time = "2026-12-30",
            quoteText = "一句摘录",
            noteText = "一条笔记",
            updatedAt = 2000L
        )
        val original = PersistedAppState(
            books = listOf(PersistedBookRecord(cloudBook, filePath = null, sha256 = "sha-cloud-1", updatedAt = 1000L)),
            notes = listOf(note),
            deletedNoteIds = setOf("del-note-1"),
            deletedBookHashes = mapOf("del-book-1" to 5000L),
            webDavEtag = "\"etag-123\"",
            switches = SwitchSettings(useDynamicColor = true)
        )
        val json = LocalStore.serializeStateJson(original)
        val restored = LocalStore.parseStateJson(json)
        assertTrue(restored is StoreLoadResult.Success)
        val state = (restored as StoreLoadResult.Success).state
        assertEquals(1, state.books.size)
        assertNull(state.books.first().filePath)
        assertEquals(setOf("del-note-1"), state.deletedNoteIds)
        assertEquals(mapOf("del-book-1" to 5000L), state.deletedBookHashes)
        assertEquals("\"etag-123\"", state.webDavEtag)
        assertTrue(state.switches.useDynamicColor)
        assertEquals(note.id, state.notes.first().id)
        assertEquals(note.updatedAt, state.notes.first().updatedAt)
    }

    @Test
    fun mergeSnapshotsDeletionTombstonesAlwaysWin() {
        val local = SyncSnapshot(
            books = emptyList(),
            notes = emptyList(),
            deletedNoteIds = setOf("n-del"),
            deletedBookHashes = mapOf("sha-del" to 10000L)
        )
        val remote = SyncSnapshot(
            books = listOf(
                SyncBookItem("sha-del", "sha-del", "已删书", "", "", "", "sha-del.epub", 50, BookReadingStatus.IN_PROGRESS, null, 9999L)
            ),
            notes = listOf(
                ThoughtNote("n-del", "sha-del", "t", "quote", "note", 9999L)
            )
        )
        val merged = SyncMergeEngine.mergeSnapshots(local, remote)
        assertTrue(merged.books.isEmpty())
        assertTrue(merged.notes.isEmpty())
    }

    @Test
    fun mergeSnapshotsPreservesBothCopiesOnConcurrentNoteEdits() {
        val localNote = ThoughtNote("uuid-1", "sha-1", "t1", "原文", "设备A的笔记", updatedAt = 200L)
        val remoteNote = ThoughtNote("uuid-1", "sha-1", "t1", "原文", "设备B的笔记", updatedAt = 300L)
        val merged = SyncMergeEngine.mergeSnapshots(
            local = SyncSnapshot(notes = listOf(localNote)),
            remote = SyncSnapshot(notes = listOf(remoteNote)),
            conflictTag = "【冲突保留】"
        )
        assertEquals(2, merged.notes.size)
        assertTrue(merged.notes.any { it.noteText == "设备B的笔记" })
        assertTrue(merged.notes.any { it.noteText.contains("设备A的笔记") && it.noteText.contains("【冲突保留】") })
    }

    @Test
    fun mergeSnapshotsKeepsNewerBookProgress() {
        val older = SyncBookItem("sha-1", "sha-1", "书", "", "", "", "sha-1.epub", 15, BookReadingStatus.IN_PROGRESS, null, 100L)
        val newer = SyncBookItem("sha-1", "sha-1", "书", "", "", "", "sha-1.epub", 60, BookReadingStatus.IN_PROGRESS, null, 500L)
        val merged = SyncMergeEngine.mergeSnapshots(
            local = SyncSnapshot(books = listOf(newer)),
            remote = SyncSnapshot(books = listOf(older))
        )
        assertEquals(1, merged.books.size)
        assertEquals(60, merged.books.first().progressPct)
    }

    @Test
    fun mergeSnapshotsAllowsReimportAfterDeletion() {
        val local = SyncSnapshot(
            books = listOf(
                SyncBookItem("sha-reimport", "sha-reimport", "重导书", "", "", "", "sha-reimport.epub", 0, BookReadingStatus.UNREAD, null, updatedAt = 5000L, addedAt = 5000L)
            ),
            deletedBookHashes = mapOf("sha-reimport" to 2000L)
        )
        val remote = SyncSnapshot(
            books = emptyList(),
            deletedBookHashes = mapOf("sha-reimport" to 2000L)
        )
        val merged = SyncMergeEngine.mergeSnapshots(local, remote)
        assertEquals(1, merged.books.size)
        assertEquals("sha-reimport", merged.books.first().sha256)
    }

    @Test
    fun parseStateJsonMigratesLegacyDeletedBookHashesArray() {
        val legacyJson = """{"schemaVersion":2,"books":[],"notes":[],"deletedNoteIds":[],"deletedBookHashes":["old-hash"]}"""
        val result = LocalStore.parseStateJson(legacyJson)
        assertTrue(result is StoreLoadResult.Success)
        val state = (result as StoreLoadResult.Success).state
        assertEquals(mapOf("old-hash" to 0L), state.deletedBookHashes)
    }

    @Test
    fun threeWayMergeDoesNotDuplicateSingleSideEdit() {
        val original = com.yuedu.reader.data.ThoughtNote(
            id = "n1",
            bookId = "b1",
            time = "2027-01-01",
            quoteText = "原文",
            noteText = "初版",
            updatedAt = 100L
        )
        val baseHash = original.contentHash()
        val localEdited = original.copy(
            noteText = "修改后",
            updatedAt = 200L,
            baseContentHash = baseHash
        )
        val remoteOld = original.copy(baseContentHash = baseHash)
        val merged = SyncMergeEngine.mergeSnapshots(
            SyncSnapshot(notes = listOf(localEdited)),
            SyncSnapshot(notes = listOf(remoteOld))
        )
        assertEquals(1, merged.notes.size)
        assertEquals("修改后", merged.notes.first().noteText)
    }

    @Test
    fun newlyImportedUnreadBookDoesNotOverwriteCloudProgress() {
        val cloudBook = SyncBookItem(
            id = "sha-1", sha256 = "sha-1", title = "书", author = "作者",
            description = "", sizeText = "1MB", remoteFileName = "sha-1.epub",
            progressPct = 65, status = com.yuedu.reader.data.BookReadingStatus.IN_PROGRESS,
            locator = null, updatedAt = 1000L, addedAt = 1000L, progressUpdatedAt = 1000L
        )
        val freshImport = cloudBook.copy(
            progressPct = 0, status = com.yuedu.reader.data.BookReadingStatus.UNREAD,
            updatedAt = 5000L, addedAt = 5000L, progressUpdatedAt = 0L
        )
        val merged = SyncMergeEngine.mergeSnapshots(
            SyncSnapshot(books = listOf(freshImport)),
            SyncSnapshot(books = listOf(cloudBook))
        )
        assertEquals(1, merged.books.size)
        assertEquals(65, merged.books.first().progressPct)
    }

    @Test
    fun stateRoundTripPreservesBaseContentHashProgressTimestampAndSyncHashes() {
        val book = Book(
            id = "sha-sync-1",
            title = "同步测试书",
            author = "作者",
            status = BookReadingStatus.IN_PROGRESS,
            progressPct = 42,
            sizeText = "1.5 MB",
            description = "",
            isDownloaded = true,
            sha256 = "sha-sync-1",
            addedAt = 1000L,
            updatedAt = 2000L,
            progressUpdatedAt = 1800L
        )
        val note = ThoughtNote(
            id = "note-base-1",
            bookId = "sha-sync-1",
            time = "2027-01-01",
            quoteText = "引文",
            noteText = "批注",
            updatedAt = 2500L,
            baseContentHash = "0123456789abcdef"
        )
        val original = PersistedAppState(
            books = listOf(
                PersistedBookRecord(
                    book = book,
                    filePath = "/tmp/book.epub",
                    sha256 = "sha-sync-1",
                    addedAt = 1000L,
                    updatedAt = 2000L,
                    progressUpdatedAt = 1800L
                )
            ),
            notes = listOf(note),
            uploadedBookHashes = setOf("sha-sync-1"),
            deletedRemoteBookHashes = setOf("sha-old-del")
        )
        val json = LocalStore.serializeStateJson(original)
        val restored = LocalStore.parseStateJson(json) as StoreLoadResult.Success
        assertEquals("0123456789abcdef", restored.state.notes.first().baseContentHash)
        assertEquals(1800L, restored.state.books.first().progressUpdatedAt)
        assertEquals(1800L, restored.state.books.first().book.progressUpdatedAt)
        assertEquals(setOf("sha-sync-1"), restored.state.uploadedBookHashes)
        assertEquals(setOf("sha-old-del"), restored.state.deletedRemoteBookHashes)
    }
}
