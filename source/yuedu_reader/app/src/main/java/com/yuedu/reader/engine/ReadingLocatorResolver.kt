package com.yuedu.reader.engine

internal class ReadingLocatorResolver {
    fun resolveOffset(
        text: String,
        codePointIndex: CodePointIndex?,
        currentOffset: Int,
        textLength: Int,
        savedAfter: String,
        fragmentOffset: Int?
    ): Int {
        var offset = currentOffset
        val currentUtf16 = codePointIndex?.codePointToUtf16(offset)
            ?: ChineseTextLayout.codePointToUtf16Index(text, offset)
        var snippetMatched = savedAfter.isNotBlank() && text.startsWith(savedAfter, currentUtf16)

        if (savedAfter.isNotBlank() && !snippetMatched) {
            val matchedUtf16 = findClosestIndex(text, savedAfter, currentUtf16)
            if (matchedUtf16 >= 0) {
                offset = codePointIndex?.utf16ToCodePoint(matchedUtf16)
                    ?: ChineseTextLayout.utf16ToCodePointIndex(text, matchedUtf16)
                snippetMatched = true
            }
        }

        if (!snippetMatched && (offset <= 0 || savedAfter.isNotBlank()) && fragmentOffset != null) {
            offset = fragmentOffset
        }
        return offset.coerceIn(0, textLength.coerceAtLeast(0))
    }

    fun extractBeforeAfter(
        text: String,
        codePointIndex: CodePointIndex?,
        codePointOffset: Int
    ): Pair<String, String> {
        if (text.isEmpty()) return "" to ""
        val utf16Idx = codePointIndex?.codePointToUtf16(codePointOffset)
            ?: ChineseTextLayout.codePointToUtf16Index(text, codePointOffset)
        val beforeStartCp = (codePointOffset - 32).coerceAtLeast(0)
        val beforeStartUtf16 = codePointIndex?.codePointToUtf16(beforeStartCp)
            ?: ChineseTextLayout.codePointToUtf16Index(text, beforeStartCp)
        val afterEndCp = codePointOffset + 32
        val afterEndUtf16 = codePointIndex?.codePointToUtf16(afterEndCp)
            ?: ChineseTextLayout.codePointToUtf16Index(text, afterEndCp)
        return text.substring(beforeStartUtf16, utf16Idx) to text.substring(utf16Idx, afterEndUtf16)
    }

    private fun findClosestIndex(haystack: String, probe: String, targetOffset: Int): Int {
        if (probe.isEmpty() || haystack.isEmpty()) return -1
        var bestIdx = -1
        var bestDist = Int.MAX_VALUE
        var idx = haystack.indexOf(probe)
        while (idx >= 0) {
            val dist = kotlin.math.abs(idx - targetOffset)
            if (dist < bestDist) {
                bestDist = dist
                bestIdx = idx
            }
            idx = haystack.indexOf(probe, idx + 1)
        }
        return bestIdx
    }
}
