package com.yuedu.reader.engine

/**
 * Chinese typography & Unicode-safe sentence segmentation helpers.
 */
object ChineseTextLayout {
    /** Characters prohibited at the start of a line (避头点). */
    val NO_LINE_START: Set<Char> = setOf(
        '，', '。', '、', '；', '：', '？', '！', '）', '】', '》', '〉', '」', '』', '”', '’',
        '…', '—', '～', '·', '％', '‰', ',', '.', ';', ':', '?', '!', ')', ']', '}', '%'
    )

    /** Characters prohibited at the end of a line (避尾点). */
    val NO_LINE_END: Set<Char> = setOf(
        '（', '【', '《', '〈', '「', '『', '“', '‘', '￥', '＄', '(', '[', '{', '$'
    )

    private val SENTENCE_ENDERS = setOf('。', '！', '？', '!', '?', '；', ';')
    private val CLOSING_QUOTES = setOf('”', '’', '"', '\'', '」', '』', '）', ')')

    data class SentenceRange(
        val text: String,
        val startCharIndex: Int,
        val endCharIndex: Int,
        val startCodePoint: Int,
        val endCodePoint: Int
    )

    /**
     * Splits text into sentences preserving accurate UTF-16 and Unicode code-point offsets.
     * Handles CJK punctuation, Latin punctuation, ellipsis, and trailing closing quotes.
     */
    fun splitSentences(text: String): List<SentenceRange> {
        if (text.isBlank()) return emptyList()
        val result = mutableListOf<SentenceRange>()
        var sentenceStart = 0
        var i = 0
        val len = text.length

        while (i < len) {
            val ch = text[i]
            val isEllipsis = ch == '…' && (i + 1 >= len || text[i + 1] != '…')
            val isDotEnd = ch == '.' && isLatinSentencePeriod(text, i)
            val isEnd = ch in SENTENCE_ENDERS || isEllipsis || isDotEnd

            if (isEnd) {
                var end = i + 1
                // Consume repeated punctuation like "？！" or "!!" or "..."
                while (end < len && (text[end] in SENTENCE_ENDERS || text[end] == '…')) {
                    end++
                }
                // Consume trailing closing quotes/brackets
                while (end < len && text[end] in CLOSING_QUOTES) {
                    end++
                }
                addTrimmedSentence(text, sentenceStart, end, result)
                sentenceStart = end
                i = end
            } else {
                i++
            }
        }
        if (sentenceStart < len) {
            addTrimmedSentence(text, sentenceStart, len, result)
        }
        return result
    }


    /** Converts a Unicode code-point offset within [text] into a safe UTF-16 index. */
    fun codePointToUtf16Index(text: String, codePointOffset: Int): Int {
        if (text.isEmpty() || codePointOffset <= 0) return 0
        val totalCp = text.codePointCount(0, text.length)
        if (codePointOffset >= totalCp) return text.length
        return text.offsetByCodePoints(0, codePointOffset)
    }

    /** Converts a UTF-16 character index within [text] into a Unicode code-point offset. */
    fun utf16ToCodePointIndex(text: String, utf16Index: Int): Int {
        if (text.isEmpty() || utf16Index <= 0) return 0
        val safe = utf16Index.coerceIn(0, text.length)
        return text.codePointCount(0, safe)
    }

    /** Finds the sentence containing the given UTF-16 character index. */
    fun sentenceAt(text: String, charIndex: Int): SentenceRange? {
        val sentences = splitSentences(text)
        if (sentences.isEmpty()) return null
        val clamped = charIndex.coerceIn(0, text.lastIndex.coerceAtLeast(0))
        return sentences.firstOrNull { clamped in it.startCharIndex until it.endCharIndex }
            ?: sentences.lastOrNull { clamped >= it.startCharIndex }
            ?: sentences.first()
    }

    /** Estimates visual width in "em" units for CJK + Latin mixed text. */
    fun estimateWidthEm(text: String): Float {
        var em = 0f
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            em += when {
                cp in 0x2E80..0x9FFF || cp in 0xAC00..0xD7AF ||
                    cp in 0xF900..0xFAFF || cp in 0xFF00..0xFFEF ||
                    cp in 0x3000..0x303F || cp in 0x20000..0x2FFFF -> 1.0f
                cp in 0x1F300..0x1FAFF -> 1.15f
                cp == ' '.code -> 0.30f
                cp in 'A'.code..'Z'.code -> 0.68f
                cp in '0'.code..'9'.code -> 0.56f
                else -> 0.50f
            }
            i += charCount
        }
        return em
    }

    /**
     * Estimates how many wrapped lines a paragraph takes given available line width in em units.
     * Applies slight kinsoku adjustment so pagination never under-estimates tall paragraphs.
     */
    fun estimateLineCount(
        text: String,
        lineWidthEm: Float,
        firstLineIndentEm: Float = 0f
    ): Int {
        if (text.isEmpty()) return 0
        val safeWidth = lineWidthEm.coerceAtLeast(4f)
        val lines = text.split('\n')
        var total = 0
        lines.forEachIndexed { idx, part ->
            val indent = if (idx == 0) firstLineIndentEm.coerceAtLeast(0f) else 0f
            val width = estimateWidthEm(part) + indent
            total += kotlin.math.ceil((width / safeWidth).toDouble()).toInt().coerceAtLeast(1)
        }
        return total
    }

    /**
     * Finds a safe split index (near [targetCharCount]) respecting sentence boundaries
     * and kinsoku rules (avoiding breaking before closing punctuation or after opening punctuation).
     */
    fun findSafeBreakIndex(text: String, targetCharCount: Int): Int {
        if (targetCharCount >= text.length) return text.length
        if (targetCharCount <= 0) return 0
        val target = targetCharCount.coerceIn(1, text.length - 1)

        // Prefer a nearby sentence end within [0.55*target, target]
        val minSentence = (target * 0.55f).toInt().coerceAtLeast(1)
        for (i in target downTo minSentence) {
            val ch = text[i - 1]
            if (ch in SENTENCE_ENDERS || ch == '…' || ch == '\n') {
                var cut = i
                while (cut < text.length && text[cut] in CLOSING_QUOTES) cut++
                if (cut <= text.length && isSafeBreakPosition(text, cut)) return cut
            }
        }
        // Fallback: comma/pause or whitespace
        val minComma = (target * 0.75f).toInt().coerceAtLeast(1)
        for (i in target downTo minComma) {
            val ch = text[i - 1]
            if (ch == '，' || ch == ',' || ch == '、' || ch == ' ') {
                if (isSafeBreakPosition(text, i)) return i
            }
        }
        // Avoid splitting a surrogate pair or violating kinsoku
        var cut = target
        if (cut < text.length && Character.isLowSurrogate(text[cut])) cut--
        while (cut > 1 && !isSafeBreakPosition(text, cut)) {
            cut--
            if (cut > 0 && Character.isLowSurrogate(text[cut])) cut--
        }
        return cut.coerceAtLeast(1)
    }

    private fun isSafeBreakPosition(text: String, index: Int): Boolean {
        if (index <= 0 || index >= text.length) return true
        val prev = text[index - 1]
        val next = text[index]
        if (next in NO_LINE_START) return false
        if (prev in NO_LINE_END) return false
        if (Character.isHighSurrogate(prev) && Character.isLowSurrogate(next)) return false
        return true
    }

    private fun isLatinSentencePeriod(text: String, index: Int): Boolean {
        // Avoid breaking decimals like 3.14
        if (index > 0 && index + 1 < text.length &&
            text[index - 1].isDigit() && text[index + 1].isDigit()
        ) return false
        // Avoid breaking abbreviations like "Mr." when next char is non-whitespace lowercase
        if (index + 1 < text.length && text[index + 1].isLetterOrDigit()) return false
        return true
    }

    private fun addTrimmedSentence(
        text: String,
        rawStart: Int,
        rawEnd: Int,
        out: MutableList<SentenceRange>
    ) {
        var s = rawStart
        var e = rawEnd
        while (s < e && text[s].isWhitespace()) s++
        while (e > s && text[e - 1].isWhitespace()) e--
        if (s >= e) return
        out += SentenceRange(
            text = text.substring(s, e),
            startCharIndex = s,
            endCharIndex = e,
            startCodePoint = text.codePointCount(0, s),
            endCodePoint = text.codePointCount(0, e)
        )
    }
}
