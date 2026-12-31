package com.yuedu.reader.engine

import android.util.Log

/**
 * Lightweight diagnostic recorder for graceful EPUB parsing/CSS/layout degradation.
 * Never crashes or blocks opening a book when a single resource or CSS property fails.
 */
object EpubDiagnostics {
    private const val TAG = "YueduEpub"
    private const val MAX_ENTRIES = 200

    data class Entry(
        val book: String,
        val chapter: String,
        val reason: String,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val entries = ArrayDeque<Entry>()

    @Synchronized
    fun record(book: String, chapter: String, reason: String) {
        if (entries.size >= MAX_ENTRIES) entries.removeFirst()
        entries.addLast(Entry(book, chapter, reason))
        runCatching { Log.d(TAG, "[$book][$chapter] $reason") }
    }

    @Synchronized
    fun snapshot(): List<Entry> = entries.toList()

    @Synchronized
    fun clear() = entries.clear()
}
