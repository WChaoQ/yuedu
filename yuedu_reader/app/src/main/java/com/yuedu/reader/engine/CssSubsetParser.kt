package com.yuedu.reader.engine

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * Lightweight, fault-tolerant CSS subset parser tailored for EPUB 2/3 reflowable books.
 * Supports P0 selectors (type, class, id, compound, descendant, child, grouped),
 * specificity-based cascading, common typography/box declarations, @font-face,
 * and theme-aware color contrast adjustment.
 */
class CssStylesheet(
    val rules: List<CssRule> = emptyList(),
    val fontFaces: List<FontFaceRule> = emptyList()
) {
    data class CssRule(
        val selector: CssSelector,
        val declarations: Map<String, String>,
        val order: Int
    )

    data class FontFaceRule(
        val family: String,
        val src: String,
        val weight: String = "normal",
        val style: String = "normal"
    )

    data class CssSelector(
        val raw: String,
        val segments: List<Pair<Combinator, SimpleSelector>>,
        val specificity: Int
    ) {
        enum class Combinator { NONE, DESCENDANT, CHILD }
    }

    data class SimpleSelector(
        val tag: String? = null,
        val id: String? = null,
        val classes: List<String> = emptyList()
    ) {
        fun matches(element: ElementNode): Boolean {
            if (tag != null && tag != "*" && !tag.equals(element.tag, ignoreCase = true)) return false
            if (id != null && !id.equals(element.id, ignoreCase = true)) return false
            if (classes.isNotEmpty() && !classes.all { cls -> element.classes.any { it.equals(cls, ignoreCase = true) } }) {
                return false
            }
            return true
        }
    }

    data class ElementNode(
        val tag: String,
        val id: String? = null,
        val classes: Set<String> = emptySet(),
        val inlineStyle: String? = null
    )

    /** Resolves cascaded declarations for the element stack (root -> leaf). */
    fun resolveDeclarations(stack: List<ElementNode>): Map<String, String> {
        val target = stack.lastOrNull() ?: return emptyMap()
        val matched = rules.filter { matchesSelector(it.selector, stack) }
            .sortedWith(compareBy<CssRule> { it.selector.specificity }.thenBy { it.order })

        val result = linkedMapOf<String, String>()
        for (rule in matched) {
            result.putAll(rule.declarations)
        }
        target.inlineStyle?.let { inline ->
            result.putAll(parseDeclarations(inline))
        }
        return result
    }

    /** Applies resolved CSS declarations onto a base [BlockStyle]. */
    fun applyToBlockStyle(base: BlockStyle, declarations: Map<String, String>): BlockStyle {
        if (declarations.isEmpty()) return base
        var style = base

        declarations["font-size"]?.let { value ->
            parseScale(value, base.fontSizeScale)?.let { scale ->
                style = style.copy(fontSizeScale = scale.coerceIn(0.65f, 2.8f))
            }
        }
        declarations["font-weight"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            val isBold = v == "bold" || v == "bolder" || (v.toIntOrNull()?.let { it >= 600 } == true)
            val isNormal = v == "normal" || v == "lighter" || (v.toIntOrNull()?.let { it < 600 } == true)
            if (isBold) style = style.copy(bold = true)
            else if (isNormal) style = style.copy(bold = false)
        }
        declarations["font-style"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v == "italic" || v == "oblique") style = style.copy(italic = true)
            else if (v == "normal") style = style.copy(italic = false)
        }
        declarations["font-family"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("monospace") || v.contains("courier") || v.contains("consolas")) {
                style = style.copy(monospace = true)
            }
        }
        declarations["text-align"]?.let { value ->
            val align = when (value.lowercase(Locale.ROOT)) {
                "center" -> TextAlignMode.CENTER
                "right", "end" -> TextAlignMode.END
                "justify" -> TextAlignMode.JUSTIFY
                "left", "start" -> TextAlignMode.START
                else -> null
            }
            if (align != null) style = style.copy(textAlign = align)
        }
        declarations["text-indent"]?.let { value ->
            parseEm(value)?.let { style = style.copy(textIndentEm = it.coerceIn(0f, 6f)) }
        }
        declarations["line-height"]?.let { value ->
            parseLineHeight(value)?.let { style = style.copy(lineHeightRatio = it.coerceIn(1.1f, 3.0f)) }
        }
        declarations["letter-spacing"]?.let { value ->
            parseEm(value)?.let { style = style.copy(letterSpacingEm = it.coerceIn(-0.05f, 0.5f)) }
        }
        declarations["margin"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    marginTopEm = sides[0].coerceIn(0f, 4f),
                    marginRightEm = sides[1].coerceIn(0f, 4f),
                    marginBottomEm = sides[2].coerceIn(0f, 4f),
                    marginLeftEm = sides[3].coerceIn(0f, 4f)
                )
            }
        }
        declarations["margin-top"]?.let { parseEm(it)?.let { v -> style = style.copy(marginTopEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(marginBottomEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-left"]?.let { parseEm(it)?.let { v -> style = style.copy(marginLeftEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-right"]?.let { parseEm(it)?.let { v -> style = style.copy(marginRightEm = v.coerceIn(0f, 4f)) } }
        declarations["padding"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    paddingTopEm = sides[0].coerceIn(0f, 3f),
                    paddingBottomEm = sides[2].coerceIn(0f, 3f),
                    paddingLeftEm = sides[3].coerceIn(0f, 3f)
                )
            }
        }
        declarations["padding-top"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingTopEm = v.coerceIn(0f, 3f)) } }
        declarations["padding-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingBottomEm = v.coerceIn(0f, 3f)) } }
        declarations["padding-left"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingLeftEm = v.coerceIn(0f, 3f)) } }
        declarations["color"]?.let { value ->
            parseColorArgb(value)?.let { style = style.copy(colorArgb = it) }
        }
        declarations["background-color"]?.let { value ->
            parseColorArgb(value)?.let { style = style.copy(backgroundColorArgb = it) }
        }
        declarations["background"]?.let { value ->
            if (!value.contains("url(")) {
                parseColorArgb(value.split(' ').firstOrNull().orEmpty())?.let {
                    style = style.copy(backgroundColorArgb = it)
                }
            }
        }
        val breakBefore = (declarations["page-break-before"] ?: declarations["break-before"])?.lowercase(Locale.ROOT)
        if (breakBefore in setOf("always", "page", "left", "right")) {
            style = style.copy(pageBreakBefore = true)
        }
        val breakAfter = (declarations["page-break-after"] ?: declarations["break-after"])?.lowercase(Locale.ROOT)
        if (breakAfter in setOf("always", "page", "left", "right")) {
            style = style.copy(pageBreakAfter = true)
        }
        return style
    }

    private fun matchesSelector(selector: CssSelector, stack: List<ElementNode>): Boolean {
        val segs = selector.segments
        if (segs.isEmpty() || stack.isEmpty()) return false
        var stackIdx = stack.lastIndex
        var segIdx = segs.lastIndex

        if (!segs[segIdx].second.matches(stack[stackIdx])) return false
        var lastCombinator = segs[segIdx].first
        segIdx--
        stackIdx--

        while (segIdx >= 0) {
            val (comb, simple) = segs[segIdx]
            if (lastCombinator == CssSelector.Combinator.CHILD) {
                if (stackIdx < 0 || !simple.matches(stack[stackIdx])) return false
                stackIdx--
            } else {
                var found = false
                while (stackIdx >= 0) {
                    if (simple.matches(stack[stackIdx])) {
                        found = true
                        stackIdx--
                        break
                    }
                    stackIdx--
                }
                if (!found) return false
            }
            lastCombinator = comb
            segIdx--
        }
        return true
    }

    companion object {
        private val COMMENT_REGEX = Regex("/\\*.*?\\*/", setOf(RegexOption.DOT_MATCHES_ALL))
        private val BLOCK_REGEX = Regex("([^{}]+)\\{([^{}]*)\\}")
        private val URL_REGEX = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE)

        fun parse(cssSources: List<String>): CssStylesheet {
            val rules = mutableListOf<CssRule>()
            val fontFaces = mutableListOf<FontFaceRule>()
            var order = 0

            for (raw in cssSources) {
                val clean = raw.replace(COMMENT_REGEX, " ")
                for (match in BLOCK_REGEX.findAll(clean)) {
                    val prelude = match.groupValues[1].trim()
                    val body = match.groupValues[2].trim()
                    if (prelude.isEmpty() || body.isEmpty()) continue

                    if (prelude.equals("@font-face", ignoreCase = true)) {
                        val decls = parseDeclarations(body)
                        val family = decls["font-family"]?.trim('\'', '"', ' ').orEmpty()
                        val srcRaw = decls["src"].orEmpty()
                        val url = URL_REGEX.find(srcRaw)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                        if (family.isNotEmpty() && url.isNotEmpty()) {
                            fontFaces += FontFaceRule(
                                family = family,
                                src = url,
                                weight = decls["font-weight"] ?: "normal",
                                style = decls["font-style"] ?: "normal"
                            )
                        }
                        continue
                    }
                    if (prelude.startsWith("@")) continue

                    val declarations = parseDeclarations(body)
                    if (declarations.isEmpty()) continue

                    prelude.split(',').forEach { part ->
                        parseSelector(part.trim())?.let { selector ->
                            rules += CssRule(selector, declarations, order++)
                        }
                    }
                }
            }
            return CssStylesheet(rules, fontFaces)
        }

        fun parseDeclarations(body: String): Map<String, String> {
            val map = linkedMapOf<String, String>()
            body.split(';').forEach { entry ->
                val colon = entry.indexOf(':')
                if (colon <= 0) return@forEach
                val prop = entry.substring(0, colon).trim().lowercase(Locale.ROOT)
                var value = entry.substring(colon + 1).trim()
                val isImportant = value.endsWith("!important", ignoreCase = true)
                if (isImportant) {
                    value = value.dropLast("!important".length).trim()
                }
                if (prop.isNotEmpty() && value.isNotEmpty()) {
                    if (isImportant || !map.containsKey(prop)) {
                        map[prop] = value
                    } else {
                        map[prop] = value
                    }
                }
            }
            return map
        }

        private fun parseSelector(raw: String): CssSelector? {
            if (raw.isEmpty() || raw.contains('[')) return null
            // Strip simple pseudo-classes/elements that we ignore cleanly
            val cleaned = raw.replace(Regex("::?[a-zA-Z-]+(\\([^)]*\\))?"), "").trim()
            if (cleaned.isEmpty()) return null

            val normalized = cleaned.replace(">", " > ").trim()
            val tokens = normalized.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (tokens.isEmpty()) return null

            val segments = mutableListOf<Pair<CssSelector.Combinator, SimpleSelector>>()
            var pendingCombinator = CssSelector.Combinator.NONE
            var specificity = 0

            for (token in tokens) {
                if (token == ">") {
                    pendingCombinator = CssSelector.Combinator.CHILD
                    continue
                }
                if (token == "+" || token == "~") return null
                val simple = parseSimpleSelector(token) ?: return null
                val comb = if (segments.isEmpty()) CssSelector.Combinator.NONE
                else if (pendingCombinator == CssSelector.Combinator.CHILD) CssSelector.Combinator.CHILD
                else CssSelector.Combinator.DESCENDANT
                segments += comb to simple
                pendingCombinator = CssSelector.Combinator.NONE

                if (simple.id != null) specificity += 100
                specificity += simple.classes.size * 10
                if (simple.tag != null && simple.tag != "*") specificity += 1
            }
            return CssSelector(raw, segments, specificity)
        }

        private fun parseSimpleSelector(token: String): SimpleSelector? {
            var tag: String? = null
            var id: String? = null
            val classes = mutableListOf<String>()
            var i = 0
            val len = token.length
            while (i < len) {
                val ch = token[i]
                when (ch) {
                    '.' -> {
                        val start = ++i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val cls = token.substring(start, i)
                        if (cls.isNotEmpty()) classes += cls
                    }
                    '#' -> {
                        val start = ++i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val idVal = token.substring(start, i)
                        if (idVal.isNotEmpty()) id = idVal
                    }
                    else -> {
                        val start = i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val tagVal = token.substring(start, i)
                        if (tagVal.isNotEmpty()) tag = tagVal
                    }
                }
            }
            return if (tag != null || id != null || classes.isNotEmpty()) {
                SimpleSelector(tag, id, classes)
            } else null
        }

        private fun parseScale(value: String, currentScale: Float): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "xx-small" -> 0.72f
                v == "x-small" -> 0.8f
                v == "small" -> 0.9f
                v == "medium" -> 1.0f
                v == "large" -> 1.15f
                v == "x-large" -> 1.35f
                v == "xx-large" -> 1.6f
                v == "larger" -> currentScale * 1.15f
                v == "smaller" -> currentScale * 0.88f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()?.let { it * currentScale }
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f) * currentScale }
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                else -> null
            }
        }

        private fun parseEm(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "0" || v == "none" || v == "auto" -> 0f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                v.endsWith("ex") -> v.removeSuffix("ex").toFloatOrNull()?.let { it * 0.5f }
                v.endsWith("ch") -> v.removeSuffix("ch").toFloatOrNull()?.let { it * 0.55f }
                v.startsWith("calc(") && v.endsWith(")") -> evalSimpleCalcEm(v.substring(5, v.length - 1))
                else -> v.toFloatOrNull()
            }
        }

        private fun parseLineHeight(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "normal" -> null
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { it / 100f }
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                else -> v.toFloatOrNull()
            }
        }

        private fun parseBoxShorthand(value: String): FloatArray? {
            val parts = value.trim().split(Regex("\\s+")).mapNotNull(::parseEm)
            return when (parts.size) {
                1 -> floatArrayOf(parts[0], parts[0], parts[0], parts[0])
                2 -> floatArrayOf(parts[0], parts[1], parts[0], parts[1])
                3 -> floatArrayOf(parts[0], parts[1], parts[2], parts[1])
                4 -> floatArrayOf(parts[0], parts[1], parts[2], parts[3])
                else -> null
            }
        }

        private fun evalSimpleCalcEm(expr: String): Float? {
            val clean = expr.trim()
            val plusIdx = clean.indexOf('+')
            if (plusIdx > 0) {
                val a = parseEm(clean.substring(0, plusIdx)) ?: return null
                val b = parseEm(clean.substring(plusIdx + 1)) ?: return null
                return a + b
            }
            val minusIdx = clean.lastIndexOf(" - ")
            if (minusIdx > 0) {
                val a = parseEm(clean.substring(0, minusIdx)) ?: return null
                val b = parseEm(clean.substring(minusIdx + 3)) ?: return null
                return a - b
            }
            val mulIdx = clean.indexOf('*')
            if (mulIdx > 0) {
                val a = parseEm(clean.substring(0, mulIdx)) ?: return null
                val b = clean.substring(mulIdx + 1).trim().toFloatOrNull() ?: return null
                return a * b
            }
            val divIdx = clean.indexOf('/')
            if (divIdx > 0) {
                val a = parseEm(clean.substring(0, divIdx)) ?: return null
                val b = clean.substring(divIdx + 1).trim().toFloatOrNull() ?: return null
                return if (b != 0f) a / b else null
            }
            return parseEm(clean)
        }

        fun parseColorArgb(raw: String): Long? {
            val v = raw.trim().lowercase(Locale.ROOT)
            if (v.startsWith("#")) {
                val hex = v.substring(1)
                return when (hex.length) {
                    3 -> {
                        val r = hex[0].toString().repeat(2)
                        val g = hex[1].toString().repeat(2)
                        val b = hex[2].toString().repeat(2)
                        ("FF$r$g$b").toLongOrNull(16)
                    }
                    6 -> ("FF$hex").toLongOrNull(16)
                    8 -> hex.toLongOrNull(16)
                    else -> null
                }
            }
            if (v.startsWith("rgb(") && v.endsWith(")")) {
                val nums = v.substring(4, v.length - 1).split(',').mapNotNull { it.trim().toIntOrNull() }
                if (nums.size == 3) {
                    val r = nums[0].coerceIn(0, 255).toLong()
                    val g = nums[1].coerceIn(0, 255).toLong()
                    val b = nums[2].coerceIn(0, 255).toLong()
                    return (0xFFL shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            return NAMED_COLORS[v]
        }

        /**
         * Adjusts a book text color for the active reading theme:
         * - Neutral/grayscale colors yield to the theme foreground color.
         * - Chromatic colors are kept if contrast is sufficient, otherwise shifted to remain readable.
         */
        fun adaptColorForTheme(bookColorArgb: Long?, themeFgArgb: Long, themeBgArgb: Long): Long? {
            if (bookColorArgb == null) return null
            val r = ((bookColorArgb shr 16) and 0xFF).toInt()
            val g = ((bookColorArgb shr 8) and 0xFF).toInt()
            val b = (bookColorArgb and 0xFF).toInt()
            val saturation = maxOf(abs(r - g), abs(g - b), abs(r - b))
            // Map black/white/gray book colors directly to theme foreground
            if (saturation < 28) return themeFgArgb

            val bgLum = relativeLuminance(themeBgArgb)
            val fgLum = relativeLuminance(bookColorArgb)
            val ratio = contrastRatio(fgLum, bgLum)
            if (ratio >= 4.5) return bookColorArgb

            // Iteratively shift lightness toward theme foreground until WCAG 4.5:1 is met
            val targetR = ((themeFgArgb shr 16) and 0xFF).toInt()
            val targetG = ((themeFgArgb shr 8) and 0xFF).toInt()
            val targetB = (themeFgArgb and 0xFF).toInt()
            var mix = 0.25f
            while (mix <= 1.0f) {
                val nr = (r + (targetR - r) * mix).toInt().coerceIn(0, 255)
                val ng = (g + (targetG - g) * mix).toInt().coerceIn(0, 255)
                val nb = (b + (targetB - b) * mix).toInt().coerceIn(0, 255)
                val candidate = (0xFFL shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
                if (contrastRatio(relativeLuminance(candidate), bgLum) >= 4.5) {
                    return candidate
                }
                mix += 0.15f
            }
            return themeFgArgb
        }

        private fun relativeLuminance(argb: Long): Double {
            fun ch(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
            }
            val r = ((argb shr 16) and 0xFF).toInt()
            val g = ((argb shr 8) and 0xFF).toInt()
            val b = (argb and 0xFF).toInt()
            return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)
        }

        private fun contrastRatio(l1: Double, l2: Double): Double {
            val lighter = maxOf(l1, l2)
            val darker = minOf(l1, l2)
            return (lighter + 0.05) / (darker + 0.05)
        }

        private val NAMED_COLORS = mapOf(
            "black" to 0xFF000000L,
            "white" to 0xFFFFFFFFL,
            "red" to 0xFFCC2936L,
            "crimson" to 0xFFDC143CL,
            "darkred" to 0xFF8B0000L,
            "blue" to 0xFF1D4ED8L,
            "navy" to 0xFF001F5BL,
            "green" to 0xFF166534L,
            "teal" to 0xFF0F766EL,
            "gray" to 0xFF6B7280L,
            "grey" to 0xFF6B7280L,
            "darkgray" to 0xFF374151L,
            "darkgrey" to 0xFF374151L,
            "brown" to 0xFF78350FL,
            "orange" to 0xFFC2410CL,
            "purple" to 0xFF6B21A8L
        )
    }
}
