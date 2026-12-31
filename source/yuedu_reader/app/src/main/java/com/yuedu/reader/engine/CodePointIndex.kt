package com.yuedu.reader.engine

/**
 * Prefix index enabling O(log n) conversion between UTF-16 indices and Unicode code-point offsets
 * without repeatedly scanning the entire chapter text via `codePointCount`.
 */
class CodePointIndex(val text: String) {
    // surrogatePairUtf16[k] stores the UTF-16 index of the high surrogate of the k-th surrogate pair.
    private val surrogatePairUtf16: IntArray
    val totalCodePoints: Int

    init {
        val len = text.length
        var pairCount = 0
        var i = 0
        while (i < len) {
            if (i + 1 < len && Character.isHighSurrogate(text[i]) && Character.isLowSurrogate(text[i + 1])) {
                pairCount++
                i += 2
            } else {
                i++
            }
        }
        val pairs = IntArray(pairCount)
        var p = 0
        i = 0
        while (i < len) {
            if (i + 1 < len && Character.isHighSurrogate(text[i]) && Character.isLowSurrogate(text[i + 1])) {
                pairs[p++] = i
                i += 2
            } else {
                i++
            }
        }
        surrogatePairUtf16 = pairs
        totalCodePoints = len - pairCount
    }

    /** Converts a UTF-16 index to a Unicode code-point offset in O(log p). */
    fun utf16ToCodePoint(utf16Index: Int): Int {
        if (utf16Index <= 0) return 0
        val safe = utf16Index.coerceAtMost(text.length)
        if (surrogatePairUtf16.isEmpty()) return safe
        // Count pairs strictly before safe
        var lo = 0
        var hi = surrogatePairUtf16.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (surrogatePairUtf16[mid] < safe) lo = mid + 1 else hi = mid
        }
        return (safe - lo).coerceIn(0, totalCodePoints)
    }

    /** Converts a Unicode code-point offset to a UTF-16 index in O(log p). */
    fun codePointToUtf16(codePointOffset: Int): Int {
        if (codePointOffset <= 0) return 0
        if (codePointOffset >= totalCodePoints) return text.length
        if (surrogatePairUtf16.isEmpty()) return codePointOffset
        // Find smallest k such that surrogatePairUtf16[k] - k >= codePointOffset
        var lo = 0
        var hi = surrogatePairUtf16.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            val cpOfPair = surrogatePairUtf16[mid] - mid
            if (cpOfPair < codePointOffset) lo = mid + 1 else hi = mid
        }
        return (codePointOffset + lo).coerceIn(0, text.length)
    }

    /** Returns a substring given Unicode code-point bounds [startCp, endCp). */
    fun substringCp(startCp: Int, endCp: Int): String {
        val s = codePointToUtf16(startCp)
        val e = codePointToUtf16(endCp)
        return if (e > s) text.substring(s, e) else ""
    }
}
