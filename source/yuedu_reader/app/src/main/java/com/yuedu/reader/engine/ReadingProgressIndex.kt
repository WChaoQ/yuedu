package com.yuedu.reader.engine

import java.util.concurrent.atomic.AtomicReferenceArray

/**
 * Weights chapters by extracted body text when available and uses EPUB entry sizes
 * as a calibrated estimate for chapters that have not been opened yet.
 */
internal class ReadingProgressIndex(private val entrySizes: LongArray) {
    private val textLengths = AtomicReferenceArray<Int>(entrySizes.size)

    fun recordTextLength(chapterIndex: Int, textLength: Int) {
        if (chapterIndex in entrySizes.indices) {
            textLengths.set(chapterIndex, textLength.coerceAtLeast(1))
        }
    }

    fun progress(chapterIndex: Int, charOffset: Int): Float {
        if (entrySizes.isEmpty()) return 0f
        val targetChapter = chapterIndex.coerceIn(entrySizes.indices)
        val bytesPerCodePoint = calibratedBytesPerCodePoint()
        var totalWeight = 0.0
        var precedingWeight = 0.0
        var chapterLength = 1.0
        for (index in entrySizes.indices) {
            val weight = textLengths.get(index)?.toDouble()
                ?: (entrySizes[index].coerceAtLeast(1L).toDouble() / bytesPerCodePoint).coerceAtLeast(1.0)
            totalWeight += weight
            if (index < targetChapter) precedingWeight += weight
            if (index == targetChapter) chapterLength = weight
        }
        val fraction = (charOffset.coerceAtLeast(0) / chapterLength).coerceIn(0.0, 1.0)
        return ((precedingWeight + chapterLength * fraction) / totalWeight.coerceAtLeast(1.0))
            .toFloat().coerceIn(0f, 1f)
    }

    private fun calibratedBytesPerCodePoint(): Double {
        var knownBytes = 0.0
        var knownCodePoints = 0.0
        entrySizes.indices.forEach { index ->
            val length = textLengths.get(index)
            if (length != null) {
                knownBytes += entrySizes[index].coerceAtLeast(1L).toDouble()
                knownCodePoints += length
            }
        }
        return if (knownCodePoints > 0.0) knownBytes / knownCodePoints else 1.0
    }
}
