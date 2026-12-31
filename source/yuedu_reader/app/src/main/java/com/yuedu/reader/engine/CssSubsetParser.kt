package com.yuedu.reader.engine

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * Lightweight, fault-tolerant CSS subset parser tailored for EPUB 2/3 reflowable books.
 *
 * Designed to preserve the original book's layout (margins, paddings, indents including
 * negative hanging indents, auto-centered blocks, widths, per-side borders & styles,
 * border-radius, alignment, line-height, letter-spacing, page breaks, list styles,
 * text-transform, small-caps, sibling/attribute/:first-child selectors, specificity +
 * `!important`, inheritance, `@media screen`/`@media print`, `@font-face`, colors)
 * while allowing the reader's chosen typeface to override body font-family.
 */
class CssStylesheet(
    val rules: List<CssRule> = emptyList(),
    val fontFaces: List<FontFaceRule> = emptyList()
) {
    private val rulesById: Map<String, List<CssRule>>
    private val rulesByClass: Map<String, List<CssRule>>
    private val rulesByTag: Map<String, List<CssRule>>
    private val universalRules: List<CssRule>

    init {
        val byId = HashMap<String, MutableList<CssRule>>()
        val byClass = HashMap<String, MutableList<CssRule>>()
        val byTag = HashMap<String, MutableList<CssRule>>()
        val universal = ArrayList<CssRule>()
        for (rule in rules) {
            val rightMost = rule.selector.segments.lastOrNull()?.second
            when {
                rightMost == null -> universal += rule
                rightMost.id != null -> byId.getOrPut(rightMost.id.lowercase(Locale.ROOT)) { mutableListOf() } += rule
                rightMost.classes.isNotEmpty() -> byClass.getOrPut(rightMost.classes.first().lowercase(Locale.ROOT)) { mutableListOf() } += rule
                rightMost.tag != null && rightMost.tag != "*" -> byTag.getOrPut(rightMost.tag.lowercase(Locale.ROOT)) { mutableListOf() } += rule
                else -> universal += rule
            }
        }
        rulesById = byId
        rulesByClass = byClass
        rulesByTag = byTag
        universalRules = universal
    }

    data class CssRule(
        val selector: CssSelector,
        val declarations: Map<String, String>,
        val order: Int,
        val importantProps: Set<String> = emptySet()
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
        enum class Combinator { NONE, DESCENDANT, CHILD, ADJACENT_SIBLING, GENERAL_SIBLING }
    }

    data class AttrMatcher(
        val name: String,
        val operator: String, // "", "=", "~=", "|="
        val value: String? = null
    ) {
        fun matches(element: ElementNode): Boolean {
            val actual = element.attributes[name.lowercase(Locale.ROOT)] ?: return false
            if (operator.isEmpty() || value == null) return true
            return when (operator) {
                "=" -> actual.equals(value, ignoreCase = true)
                "~=" -> actual.split(Regex("\\s+")).any { it.equals(value, ignoreCase = true) }
                "|=" -> actual.equals(value, ignoreCase = true) || actual.startsWith("$value-", ignoreCase = true)
                else -> false
            }
        }
    }

    data class SimpleSelector(
        val tag: String? = null,
        val id: String? = null,
        val classes: List<String> = emptyList(),
        val attrs: List<AttrMatcher> = emptyList(),
        val firstChild: Boolean = false,
        val firstOfType: Boolean = false
    ) {
        fun matches(element: ElementNode): Boolean {
            if (tag != null && tag != "*" && !tag.equals(element.tag, ignoreCase = true)) return false
            if (id != null && !id.equals(element.id, ignoreCase = true)) return false
            if (classes.isNotEmpty() && !classes.all { cls -> element.classes.any { it.equals(cls, ignoreCase = true) } }) {
                return false
            }
            if (attrs.isNotEmpty() && !attrs.all { it.matches(element) }) return false
            if (firstChild && !element.isFirstChild) return false
            if (firstOfType && !element.isFirstOfType) return false
            return true
        }
    }

    data class ElementNode(
        val tag: String,
        val id: String? = null,
        val classes: Set<String> = emptySet(),
        val inlineStyle: String? = null,
        val attributes: Map<String, String> = emptyMap(),
        val isFirstChild: Boolean = false,
        val isFirstOfType: Boolean = false,
        val prevSibling: ElementNode? = null,
        val prevSiblings: List<ElementNode> = emptyList()
    )

    /**
     * Resolves cascaded declarations for the element stack (root -> leaf),
     * propagating CSS inherited properties down from ancestor elements and
     * compounding relative `font-size` values along the stack.
     */
    fun resolveDeclarations(stack: List<ElementNode>): Map<String, String> {
        if (stack.isEmpty()) return emptyMap()
        var inherited = emptyMap<String, String>()
        var currentFontScale = 1f
        for (i in stack.indices) {
            val own = resolveOwnDeclarations(stack.subList(0, i + 1))
            val merged = LinkedHashMap<String, String>()
            inherited.forEach { (k, v) -> if (k in INHERITED_PROPS) merged[k] = v }
            merged.putAll(own)
            own["font-size"]?.let { rawFs ->
                parseScale(rawFs, currentFontScale)?.let { computed ->
                    currentFontScale = computed.coerceIn(0.5f, 3.0f)
                    merged["font-size"] = "${currentFontScale}rem"
                }
            }
            if (i == stack.lastIndex) return merged
            inherited = merged.filterKeys { it in INHERITED_PROPS }
        }
        return inherited
    }

    /** Resolves declarations matching ONLY the leaf element in [stack], honoring `!important` across rules. */
    private fun resolveOwnDeclarations(stack: List<ElementNode>): Map<String, String> {
        val target = stack.lastOrNull() ?: return emptyMap()
        val candidates = ArrayList<CssRule>(16)
        target.id?.let { id -> rulesById[id.lowercase(Locale.ROOT)]?.let(candidates::addAll) }
        for (cls in target.classes) {
            rulesByClass[cls.lowercase(Locale.ROOT)]?.let(candidates::addAll)
        }
        rulesByTag[target.tag.lowercase(Locale.ROOT)]?.let(candidates::addAll)
        candidates.addAll(universalRules)

        val matched = candidates.filter { matchesSelector(it.selector, stack) }
            .sortedWith(compareBy<CssRule> { it.selector.specificity }.thenBy { it.order })

        val result = linkedMapOf<String, String>()
        val lockedImportant = HashSet<String>()
        // Pass 1: normal declarations in specificity+order sequence
        for (rule in matched) {
            for ((prop, value) in rule.declarations) {
                if (prop !in rule.importantProps && prop !in lockedImportant) {
                    result[prop] = value
                }
            }
        }
        // Pass 2: !important declarations in specificity+order sequence (beat normal rules)
        for (rule in matched) {
            for (prop in rule.importantProps) {
                rule.declarations[prop]?.let { value ->
                    result[prop] = value
                    lockedImportant += prop
                }
            }
        }
        target.inlineStyle?.let { inline ->
            val (inlineDecls, inlineImportant) = parseDeclarationsWithImportance(inline)
            for ((prop, value) in inlineDecls) {
                if (prop in inlineImportant || prop !in lockedImportant) {
                    result[prop] = value
                    if (prop in inlineImportant) lockedImportant += prop
                }
            }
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
        declarations["font-variant"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("small-caps")) style = style.copy(smallCaps = true)
            else if (v == "normal") style = style.copy(smallCaps = false)
        }
        // Intentionally preserve user's chosen typeface for body text; only honor monospace semantics.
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
            parseEm(value)?.let { style = style.copy(textIndentEm = it.coerceIn(-4f, 6f)) }
        }
        declarations["text-decoration"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("none")) {
                style = style.copy(underline = false, strikethrough = false)
            } else {
                if (v.contains("underline")) style = style.copy(underline = true)
                if (v.contains("line-through")) style = style.copy(strikethrough = true)
            }
        }
        declarations["text-transform"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            style = when (v) {
                "uppercase", "lowercase", "capitalize" -> style.copy(textTransform = v)
                "none" -> style.copy(textTransform = null)
                else -> style
            }
        }
        declarations["line-height"]?.let { value ->
            parseLineHeight(value)?.let { style = style.copy(lineHeightRatio = it.coerceIn(1.1f, 3.0f)) }
        }
        declarations["letter-spacing"]?.let { value ->
            parseEm(value)?.let { style = style.copy(letterSpacingEm = it.coerceIn(-0.05f, 0.6f)) }
        }
        declarations["opacity"]?.let { value ->
            value.trim().toFloatOrNull()?.let { style = style.copy(opacity = it.coerceIn(0.05f, 1f)) }
        }
        declarations["width"]?.let { value ->
            parseWidthRatio(value)?.let { style = style.copy(maxWidthRatio = it) }
        }
        declarations["max-width"]?.let { value ->
            parseWidthRatio(value)?.let { style = style.copy(maxWidthRatio = it) }
        }
        declarations["margin"]?.let { value ->
            val parts = value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (parts.isNotEmpty() && parts.size <= 4) {
                val topRaw = parts[0]
                val rightRaw = if (parts.size >= 2) parts[1] else parts[0]
                val bottomRaw = if (parts.size >= 3) parts[2] else parts[0]
                val leftRaw = if (parts.size >= 4) parts[3] else rightRaw
                style = style.copy(
                    marginTopEm = parseEm(topRaw)?.coerceIn(0f, 5f) ?: style.marginTopEm,
                    marginRightEm = parseEm(rightRaw)?.coerceIn(0f, 6f) ?: style.marginRightEm,
                    marginBottomEm = parseEm(bottomRaw)?.coerceIn(0f, 5f) ?: style.marginBottomEm,
                    marginLeftEm = parseEm(leftRaw)?.coerceIn(0f, 6f) ?: style.marginLeftEm,
                    marginRightAuto = rightRaw.equals("auto", ignoreCase = true),
                    marginLeftAuto = leftRaw.equals("auto", ignoreCase = true)
                )
            }
        }
        declarations["margin-top"]?.let { parseEm(it)?.let { v -> style = style.copy(marginTopEm = v.coerceIn(0f, 5f)) } }
        declarations["margin-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(marginBottomEm = v.coerceIn(0f, 5f)) } }
        declarations["margin-left"]?.let { value ->
            if (value.trim().equals("auto", ignoreCase = true)) {
                style = style.copy(marginLeftAuto = true, marginLeftEm = 0f)
            } else {
                parseEm(value)?.let { v -> style = style.copy(marginLeftEm = v.coerceIn(0f, 6f), marginLeftAuto = false) }
            }
        }
        declarations["margin-right"]?.let { value ->
            if (value.trim().equals("auto", ignoreCase = true)) {
                style = style.copy(marginRightAuto = true, marginRightEm = 0f)
            } else {
                parseEm(value)?.let { v -> style = style.copy(marginRightEm = v.coerceIn(0f, 6f), marginRightAuto = false) }
            }
        }
        declarations["padding"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    paddingTopEm = sides[0].coerceIn(0f, 4f),
                    paddingRightEm = sides[1].coerceIn(0f, 4f),
                    paddingBottomEm = sides[2].coerceIn(0f, 4f),
                    paddingLeftEm = sides[3].coerceIn(0f, 4f)
                )
            }
        }
        declarations["padding-top"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingTopEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-right"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingRightEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingBottomEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-left"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingLeftEm = v.coerceIn(0f, 4f)) } }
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
        declarations["border"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderWidthEm = parsed.widthEm,
                borderColorArgb = parsed.colorArgb ?: style.borderColorArgb,
                borderTopWidthEm = parsed.widthEm,
                borderRightWidthEm = parsed.widthEm,
                borderBottomWidthEm = parsed.widthEm,
                borderLeftWidthEm = parsed.widthEm,
                borderTopColorArgb = parsed.colorArgb ?: style.borderTopColorArgb,
                borderRightColorArgb = parsed.colorArgb ?: style.borderRightColorArgb,
                borderBottomColorArgb = parsed.colorArgb ?: style.borderBottomColorArgb,
                borderLeftColorArgb = parsed.colorArgb ?: style.borderLeftColorArgb,
                borderStyle = parsed.style
            )
        }
        declarations["border-top"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderTopWidthEm = parsed.widthEm,
                borderTopColorArgb = parsed.colorArgb ?: style.borderTopColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-right"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderRightWidthEm = parsed.widthEm,
                borderRightColorArgb = parsed.colorArgb ?: style.borderRightColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-bottom"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderBottomWidthEm = parsed.widthEm,
                borderBottomColorArgb = parsed.colorArgb ?: style.borderBottomColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-left"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderLeftWidthEm = parsed.widthEm,
                borderLeftColorArgb = parsed.colorArgb ?: style.borderLeftColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-width"]?.let { value ->
            parseBoxShorthand(value)?.let { sides ->
                style = style.copy(
                    borderWidthEm = sides.maxOrNull()?.coerceIn(0f, 0.6f) ?: 0f,
                    borderTopWidthEm = sides[0].coerceIn(0f, 0.6f),
                    borderRightWidthEm = sides[1].coerceIn(0f, 0.6f),
                    borderBottomWidthEm = sides[2].coerceIn(0f, 0.6f),
                    borderLeftWidthEm = sides[3].coerceIn(0f, 0.6f)
                )
            }
        }
        declarations["border-top-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderTopWidthEm = w) } }
        declarations["border-right-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderRightWidthEm = w) } }
        declarations["border-bottom-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderBottomWidthEm = w) } }
        declarations["border-left-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderLeftWidthEm = w) } }
        declarations["border-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderColorArgb = c) } }
        declarations["border-top-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderTopColorArgb = c) } }
        declarations["border-right-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderRightColorArgb = c) } }
        declarations["border-bottom-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderBottomColorArgb = c) } }
        declarations["border-left-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderLeftColorArgb = c) } }
        declarations["border-style"]?.let { parseBorderStyle(it)?.let { bs -> style = style.copy(borderStyle = bs) } }
        declarations["border-radius"]?.let { parseEm(it)?.let { r -> style = style.copy(borderRadiusEm = r.coerceIn(0f, 2f)) } }

        declarations["list-style-type"]?.let { value ->
            style = style.copy(listStyleType = value.trim().lowercase(Locale.ROOT))
        }
        declarations["list-style"]?.let { value ->
            val token = value.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).firstOrNull()
            if (token in LIST_STYLE_TYPES) {
                style = style.copy(listStyleType = token)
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

    fun mergedWith(extra: CssStylesheet): CssStylesheet {
        if (extra.rules.isEmpty() && extra.fontFaces.isEmpty()) return this
        val offset = rules.size
        val shifted = extra.rules.map { it.copy(order = it.order + offset) }
        return CssStylesheet(rules + shifted, fontFaces + extra.fontFaces)
    }

    private fun matchesSelector(selector: CssSelector, stack: List<ElementNode>): Boolean {
        val segs = selector.segments
        if (segs.isEmpty() || stack.isEmpty()) return false
        var stackIdx = stack.lastIndex
        var segIdx = segs.lastIndex
        var currentNode = stack[stackIdx]

        if (!segs[segIdx].second.matches(currentNode)) return false
        var lastCombinator = segs[segIdx].first
        segIdx--

        while (segIdx >= 0) {
            val (comb, simple) = segs[segIdx]
            when (lastCombinator) {
                CssSelector.Combinator.ADJACENT_SIBLING -> {
                    val prev = currentNode.prevSibling ?: return false
                    if (!simple.matches(prev)) return false
                    currentNode = prev
                }
                CssSelector.Combinator.GENERAL_SIBLING -> {
                    val match = currentNode.prevSiblings.asReversed().firstOrNull { simple.matches(it) } ?: return false
                    currentNode = match
                }
                CssSelector.Combinator.CHILD -> {
                    stackIdx--
                    if (stackIdx < 0 || !simple.matches(stack[stackIdx])) return false
                    currentNode = stack[stackIdx]
                }
                else -> {
                    stackIdx--
                    var found = false
                    while (stackIdx >= 0) {
                        if (simple.matches(stack[stackIdx])) {
                            found = true
                            currentNode = stack[stackIdx]
                            break
                        }
                        stackIdx--
                    }
                    if (!found) return false
                }
            }
            lastCombinator = comb
            segIdx--
        }
        return true
    }

    private data class ParsedBorder(
        val widthEm: Float,
        val style: BorderStyle,
        val colorArgb: Long?
    )

    companion object {
        private val COMMENT_REGEX = Regex("/\\*.*?\\*/", setOf(RegexOption.DOT_MATCHES_ALL))
        private val BLOCK_REGEX = Regex("([^{}]+)\\{([^{}]*)\\}")
        private val URL_REGEX = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE)
        private val ATTR_REGEX = Regex("\\[\\s*([^\\]=~|\\s]+)\\s*(?:(=|~=|\\|=)\\s*['\"]?([^\\]'\"]*)['\"]?)?\\s*]")
        private val LIST_STYLE_TYPES = setOf(
            "none", "disc", "circle", "square", "decimal", "decimal-leading-zero",
            "lower-alpha", "upper-alpha", "lower-latin", "upper-latin", "lower-roman", "upper-roman"
        )

        val INHERITED_PROPS: Set<String> = setOf(
            "color", "font-family", "font-size", "font-style", "font-weight",
            "font-variant", "line-height", "letter-spacing", "text-align",
            "text-indent", "text-transform", "direction", "list-style-type", "visibility"
        )

        private fun parseBorderStyle(raw: String): BorderStyle? = when (raw.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).firstOrNull()) {
            "none", "hidden" -> BorderStyle.NONE
            "solid" -> BorderStyle.SOLID
            "dashed" -> BorderStyle.DASHED
            "dotted" -> BorderStyle.DOTTED
            "double" -> BorderStyle.DOUBLE
            else -> null
        }

        private fun parseBorderWidth(raw: String): Float? {
            val lower = raw.trim().lowercase(Locale.ROOT)
            return when (lower) {
                "none", "0" -> 0f
                "thin" -> 0.06f
                "medium" -> 0.12f
                "thick" -> 0.2f
                else -> parseEm(lower)?.coerceIn(0f, 0.6f)
            }
        }

        private fun parseBorderShorthand(value: String): ParsedBorder {
            val parts = value.trim().split(Regex("\\s+"))
            var bw = 0.06f
            var bs = BorderStyle.SOLID
            var bc: Long? = null
            var sawWidth = false
            for (part in parts) {
                val lower = part.lowercase(Locale.ROOT)
                if (lower == "none" || lower == "hidden") {
                    return ParsedBorder(0f, BorderStyle.NONE, null)
                }
                val parsedStyle = parseBorderStyle(lower)
                if (parsedStyle != null) {
                    bs = parsedStyle
                    continue
                }
                val parsedW = when (lower) {
                    "thin" -> 0.06f
                    "medium" -> 0.12f
                    "thick" -> 0.2f
                    else -> if (lower.any { it.isDigit() } && !lower.startsWith("#") && !lower.startsWith("rgb") && !lower.startsWith("hsl")) parseEm(lower) else null
                }
                if (parsedW != null) {
                    bw = parsedW.coerceIn(0f, 0.6f)
                    sawWidth = true
                } else {
                    parseColorArgb(part)?.let { bc = it }
                }
            }
            if (!sawWidth && bs == BorderStyle.NONE) bw = 0f
            return ParsedBorder(bw, bs, bc)
        }

        private fun parseWidthRatio(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "auto" || v == "none" -> null
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f).coerceIn(0.15f, 1.0f) }
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()?.let { (it / 22f).coerceIn(0.15f, 1.0f) }
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()?.let { (it / 22f).coerceIn(0.15f, 1.0f) }
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { (it / 420f).coerceIn(0.15f, 1.0f) }
                else -> null
            }
        }

        /**
         * Preprocesses `@media` blocks: drops `@media print` completely and unwraps
         * `@media screen` / `@media all` blocks so inner rules are parsed normally.
         */
        private fun preprocessMediaBlocks(css: String): String {
            val out = StringBuilder(css.length)
            var i = 0
            val len = css.length
            while (i < len) {
                val atIdx = css.indexOf("@media", i, ignoreCase = true)
                if (atIdx < 0) {
                    out.append(css, i, len)
                    break
                }
                out.append(css, i, atIdx)
                val openBrace = css.indexOf('{', atIdx)
                if (openBrace < 0) {
                    out.append(css, atIdx, len)
                    break
                }
                val query = css.substring(atIdx + 6, openBrace).trim().lowercase(Locale.ROOT)
                var depth = 1
                var j = openBrace + 1
                while (j < len && depth > 0) {
                    if (css[j] == '{') depth++
                    else if (css[j] == '}') depth--
                    j++
                }
                val inner = css.substring(openBrace + 1, (j - 1).coerceAtLeast(openBrace + 1))
                val isPrintOnly = query.contains("print") && !query.contains("screen") && !query.contains("all")
                if (!isPrintOnly) {
                    out.append(inner).append('\n')
                }
                i = j
            }
            return out.toString()
        }

        fun parse(cssSources: List<String>): CssStylesheet {
            val rules = mutableListOf<CssRule>()
            val fontFaces = mutableListOf<FontFaceRule>()
            var order = 0

            for (raw in cssSources) {
                val clean = preprocessMediaBlocks(raw.replace(COMMENT_REGEX, " "))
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

                    val (declarations, importantProps) = parseDeclarationsWithImportance(body)
                    if (declarations.isEmpty()) continue

                    prelude.split(',').forEach { part ->
                        parseSelector(part.trim())?.let { selector ->
                            rules += CssRule(selector, declarations, order++, importantProps)
                        }
                    }
                }
            }
            return CssStylesheet(rules, fontFaces)
        }

        fun parseDeclarationsWithImportance(body: String): Pair<Map<String, String>, Set<String>> {
            val map = linkedMapOf<String, String>()
            val importantProps = HashSet<String>()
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
                    if (isImportant || !importantProps.contains(prop)) {
                        map[prop] = value
                    }
                    if (isImportant) importantProps.add(prop)
                }
            }
            return map to importantProps
        }

        fun parseDeclarations(body: String): Map<String, String> =
            parseDeclarationsWithImportance(body).first

        private fun parseSelector(raw: String): CssSelector? {
            if (raw.isEmpty()) return null
            val normalized = raw
                .replace(">", " > ")
                .replace("+", " + ")
                .replace("~", " ~ ")
                .trim()
            val tokens = tokenizeSelector(normalized)
            if (tokens.isEmpty()) return null

            val segments = mutableListOf<Pair<CssSelector.Combinator, SimpleSelector>>()
            var pendingCombinator = CssSelector.Combinator.NONE
            var specificity = 0

            for (token in tokens) {
                when (token) {
                    ">" -> { pendingCombinator = CssSelector.Combinator.CHILD; continue }
                    "+" -> { pendingCombinator = CssSelector.Combinator.ADJACENT_SIBLING; continue }
                    "~" -> { pendingCombinator = CssSelector.Combinator.GENERAL_SIBLING; continue }
                }
                val simple = parseSimpleSelector(token) ?: return null
                val comb = if (segments.isEmpty()) CssSelector.Combinator.NONE
                else if (pendingCombinator != CssSelector.Combinator.NONE) pendingCombinator
                else CssSelector.Combinator.DESCENDANT
                segments += comb to simple
                pendingCombinator = CssSelector.Combinator.NONE

                if (simple.id != null) specificity += 100
                specificity += (simple.classes.size + simple.attrs.size) * 10
                if (simple.firstChild || simple.firstOfType) specificity += 10
                if (simple.tag != null && simple.tag != "*") specificity += 1
            }
            return if (segments.isNotEmpty()) CssSelector(raw, segments, specificity) else null
        }

        /** Splits a selector string on whitespace outside `[...]` and `(...)`. */
        private fun tokenizeSelector(s: String): List<String> {
            val out = mutableListOf<String>()
            val buf = StringBuilder()
            var bracketDepth = 0
            var parenDepth = 0
            for (ch in s) {
                when {
                    ch == '[' -> { bracketDepth++; buf.append(ch) }
                    ch == ']' -> { if (bracketDepth > 0) bracketDepth--; buf.append(ch) }
                    ch == '(' -> { parenDepth++; buf.append(ch) }
                    ch == ')' -> { if (parenDepth > 0) parenDepth--; buf.append(ch) }
                    ch.isWhitespace() && bracketDepth == 0 && parenDepth == 0 -> {
                        if (buf.isNotEmpty()) { out += buf.toString(); buf.clear() }
                    }
                    else -> buf.append(ch)
                }
            }
            if (buf.isNotEmpty()) out += buf.toString()
            return out
        }

        private fun parseSimpleSelector(rawToken: String): SimpleSelector? {
            var token = rawToken
            var firstChild = false
            var firstOfType = false
            val attrs = mutableListOf<AttrMatcher>()

            // Extract attribute selectors before parsing tag/class/id
            token = ATTR_REGEX.replace(token) { m ->
                val attrName = m.groupValues[1].trim().replace("\\:", ":").substringAfterLast(':')
                val op = m.groupValues[2]
                val valStr = m.groupValues[3].takeIf { op.isNotEmpty() }
                if (attrName.isNotEmpty()) {
                    attrs += AttrMatcher(attrName, op, valStr)
                }
                ""
            }

            // Detect structural pseudo-classes and drop unsupported non-layout pseudo-elements
            val pseudoRegex = Regex("::?([a-zA-Z-]+)(?:\\([^)]*\\))?")
            token = pseudoRegex.replace(token) { m ->
                when (m.groupValues[1].lowercase(Locale.ROOT)) {
                    "first-child", "only-child" -> firstChild = true
                    "first-of-type" -> firstOfType = true
                    else -> Unit
                }
                ""
            }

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
            return if (tag != null || id != null || classes.isNotEmpty() || attrs.isNotEmpty() || firstChild || firstOfType) {
                SimpleSelector(tag, id, classes, attrs, firstChild, firstOfType)
            } else null
        }

        internal fun parseScale(value: String, currentScale: Float): Float? {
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

        internal fun parseEm(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "0" || v == "none" || v == "auto" -> 0f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f) * 20f }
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
                val b = clean.substring(minusIdx + 3).let(::parseEm) ?: return null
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
                    4 -> {
                        val r = hex[0].toString().repeat(2)
                        val g = hex[1].toString().repeat(2)
                        val b = hex[2].toString().repeat(2)
                        val a = hex[3].toString().repeat(2)
                        ("$a$r$g$b").toLongOrNull(16)
                    }
                    6 -> ("FF$hex").toLongOrNull(16)
                    8 -> hex.toLongOrNull(16)
                    else -> null
                }
            }
            if ((v.startsWith("rgb(") || v.startsWith("rgba(")) && v.endsWith(")")) {
                val inner = v.substring(v.indexOf('(') + 1, v.length - 1)
                val parts = inner.split(',', '/').map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size == 3 || parts.size == 4) {
                    val r = parts[0].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val g = parts[1].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val b = parts[2].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val a = if (parts.size == 4) {
                        val rawA = parts[3].removeSuffix("%").toFloatOrNull() ?: return null
                        val alphaF = if (parts[3].endsWith("%")) rawA / 100f else rawA
                        (alphaF.coerceIn(0f, 1f) * 255f).toInt().toLong()
                    } else 0xFFL
                    return (a shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            if ((v.startsWith("hsl(") || v.startsWith("hsla(")) && v.endsWith(")")) {
                val inner = v.substring(v.indexOf('(') + 1, v.length - 1)
                val parts = inner.split(',', '/').map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size == 3 || parts.size == 4) {
                    val h = (parts[0].removeSuffix("deg").toFloatOrNull() ?: return null).mod(360f)
                    val s = (parts[1].removeSuffix("%").toFloatOrNull() ?: return null).coerceIn(0f, 100f) / 100f
                    val l = (parts[2].removeSuffix("%").toFloatOrNull() ?: return null).coerceIn(0f, 100f) / 100f
                    val a = if (parts.size == 4) {
                        val rawA = parts[3].removeSuffix("%").toFloatOrNull() ?: return null
                        val alphaF = if (parts[3].endsWith("%")) rawA / 100f else rawA
                        (alphaF.coerceIn(0f, 1f) * 255f).toInt().toLong()
                    } else 0xFFL
                    val c = (1f - abs(2f * l - 1f)) * s
                    val x = c * (1f - abs((h / 60f).mod(2f) - 1f))
                    val m = l - c / 2f
                    val (r1, g1, b1) = when {
                        h < 60f -> Triple(c, x, 0f)
                        h < 120f -> Triple(x, c, 0f)
                        h < 180f -> Triple(0f, c, x)
                        h < 240f -> Triple(0f, x, c)
                        h < 300f -> Triple(x, 0f, c)
                        else -> Triple(c, 0f, x)
                    }
                    val r = ((r1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    val g = ((g1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    val b = ((b1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    return (a shl 24) or (r shl 16) or (g shl 8) or b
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
            val a = (bookColorArgb shr 24) and 0xFF
            val r = ((bookColorArgb shr 16) and 0xFF).toInt()
            val g = ((bookColorArgb shr 8) and 0xFF).toInt()
            val b = (bookColorArgb and 0xFF).toInt()
            val saturation = maxOf(abs(r - g), abs(g - b), abs(r - b))
            if (saturation < 28) return themeFgArgb

            val bgLum = relativeLuminance(themeBgArgb)
            val fgLum = relativeLuminance(bookColorArgb)
            val ratio = contrastRatio(fgLum, bgLum)
            if (ratio >= 4.5) return bookColorArgb

            val targetR = ((themeFgArgb shr 16) and 0xFF).toInt()
            val targetG = ((themeFgArgb shr 8) and 0xFF).toInt()
            val targetB = (themeFgArgb and 0xFF).toInt()
            var mix = 0.25f
            while (mix <= 1.0f) {
                val nr = (r + (targetR - r) * mix).toInt().coerceIn(0, 255)
                val ng = (g + (targetG - g) * mix).toInt().coerceIn(0, 255)
                val nb = (b + (targetB - b) * mix).toInt().coerceIn(0, 255)
                val candidate = (a shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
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
            "aliceblue" to 0xFFF0F8FFL, "antiquewhite" to 0xFFFAEBD7L, "aqua" to 0xFF00FFFFL,
            "aquamarine" to 0xFF7FFFD4L, "azure" to 0xFFF0FFFFL, "beige" to 0xFFF5F5DCL,
            "bisque" to 0xFFFFE4C4L, "black" to 0xFF000000L, "blanchedalmond" to 0xFFFFEBCDL,
            "blue" to 0xFF0000FFL, "blueviolet" to 0xFF8A2BE2L, "brown" to 0xFFA52A2AL,
            "burlywood" to 0xFFDEB887L, "cadetblue" to 0xFF5F9EA0L, "chartreuse" to 0xFF7FFF00L,
            "chocolate" to 0xFFD2691EL, "coral" to 0xFFFF7F50L, "cornflowerblue" to 0xFF6495EDL,
            "cornsilk" to 0xFFFFF8DCL, "crimson" to 0xFFDC143CL, "cyan" to 0xFF00FFFFL,
            "darkblue" to 0xFF00008BL, "darkcyan" to 0xFF008B8BL, "darkgoldenrod" to 0xFFB8860BL,
            "darkgray" to 0xFFA9A9A9L, "darkgreen" to 0xFF006400L, "darkgrey" to 0xFFA9A9A9L,
            "darkkhaki" to 0xFFBDB76BL, "darkmagenta" to 0xFF8B008BL, "darkolivegreen" to 0xFF556B2FL,
            "darkorange" to 0xFFFF8C00L, "darkorchid" to 0xFF9932CCL, "darkred" to 0xFF8B0000L,
            "darksalmon" to 0xFFE9967AL, "darkseagreen" to 0xFF8FBC8FL, "darkslateblue" to 0xFF483D8BL,
            "darkslategray" to 0xFF2F4F4FL, "darkslategrey" to 0xFF2F4F4FL, "darkturquoise" to 0xFF00CED1L,
            "darkviolet" to 0xFF9400D3L, "deeppink" to 0xFFFF1493L, "deepskyblue" to 0xFF00BFFFL,
            "dimgray" to 0xFF696969L, "dimgrey" to 0xFF696969L, "dodgerblue" to 0xFF1E90FFL,
            "firebrick" to 0xFFB22222L, "floralwhite" to 0xFFFFFAF0L, "forestgreen" to 0xFF228B22L,
            "fuchsia" to 0xFFFF00FFL, "gainsboro" to 0xFFDCDCDCL, "ghostwhite" to 0xFFF8F8FFL,
            "gold" to 0xFFFFD700L, "goldenrod" to 0xFFDAA520L, "gray" to 0xFF808080L,
            "green" to 0xFF008000L, "greenyellow" to 0xFFADFF2FL, "grey" to 0xFF808080L,
            "honeydew" to 0xFFF0FFF0L, "hotpink" to 0xFFFF69B4L, "indianred" to 0xFFCD5C5CL,
            "indigo" to 0xFF4B0082L, "ivory" to 0xFFFFFFF0L, "khaki" to 0xFFF0E68CL,
            "lavender" to 0xFFE6E6FAL, "lavenderblush" to 0xFFFFF0F5L, "lawngreen" to 0xFF7CFC00L,
            "lemonchiffon" to 0xFFFFFACDL, "lightblue" to 0xFFADD8E6L, "lightcoral" to 0xFFF08080L,
            "lightcyan" to 0xFFE0FFFFL, "lightgoldenrodyellow" to 0xFFFAFAD2L, "lightgray" to 0xFFD3D3D3L,
            "lightgreen" to 0xFF90EE90L, "lightgrey" to 0xFFD3D3D3L, "lightpink" to 0xFFFFB6C1L,
            "lightsalmon" to 0xFFFFA07AL, "lightseagreen" to 0xFF20B2AAL, "lightskyblue" to 0xFF87CEFAL,
            "lightslategray" to 0xFF778899L, "lightslategrey" to 0xFF778899L, "lightsteelblue" to 0xFFB0C4DEL,
            "lightyellow" to 0xFFFFFFE0L, "lime" to 0xFF00FF00L, "limegreen" to 0xFF32CD32L,
            "linen" to 0xFFFAF0E6L, "magenta" to 0xFFFF00FFL, "maroon" to 0xFF800000L,
            "mediumaquamarine" to 0xFF66CDAAL, "mediumblue" to 0xFF0000CDL, "mediumorchid" to 0xFFBA55D3L,
            "mediumpurple" to 0xFF9370DBL, "mediumseagreen" to 0xFF3CB371L, "mediumslateblue" to 0xFF7B68EEL,
            "mediumspringgreen" to 0xFF00FA9AL, "mediumturquoise" to 0xFF48D1CCL, "mediumvioletred" to 0xFFC71585L,
            "midnightblue" to 0xFF191970L, "mintcream" to 0xFFF5FFFAL, "mistyrose" to 0xFFFFE4E1L,
            "moccasin" to 0xFFFFE4B5L, "navajowhite" to 0xFFFFDEADL, "navy" to 0xFF000080L,
            "oldlace" to 0xFFFDF5E6L, "olive" to 0xFF808000L, "olivedrab" to 0xFF6B8E23L,
            "orange" to 0xFFFFA500L, "orangered" to 0xFFFF4500L, "orchid" to 0xFFDA70D6L,
            "palegoldenrod" to 0xFFEEE8AAL, "palegreen" to 0xFF98FB98L, "paleturquoise" to 0xFFAFEEEEL,
            "palevioletred" to 0xFFDB7093L, "papayawhip" to 0xFFFFEFD5L, "peachpuff" to 0xFFFFDAB9L,
            "peru" to 0xFFCD853FL, "pink" to 0xFFFFC0CBL, "plum" to 0xFFDDA0DDL,
            "powderblue" to 0xFFB0E0E6L, "purple" to 0xFF800080L, "rebeccapurple" to 0xFF663399L,
            "red" to 0xFFFF0000L, "rosybrown" to 0xFFBC8F8FL, "royalblue" to 0xFF4169E1L,
            "saddlebrown" to 0xFF8B4513L, "salmon" to 0xFFFA8072L, "sandybrown" to 0xFFF4A460L,
            "seagreen" to 0xFF2E8B57L, "seashell" to 0xFFFFF5EEL, "sienna" to 0xFFA0522DL,
            "silver" to 0xFFC0C0C0L, "skyblue" to 0xFF87CEEBL, "slateblue" to 0xFF6A5ACDL,
            "slategray" to 0xFF708090L, "slategrey" to 0xFF708090L, "snow" to 0xFFFFFAFAL,
            "springgreen" to 0xFF00FF7FL, "steelblue" to 0xFF4682B4L, "tan" to 0xFFD2B48CL,
            "teal" to 0xFF008080L, "thistle" to 0xFFD8BFD8L, "tomato" to 0xFFFF6347L,
            "turquoise" to 0xFF40E0D0L, "violet" to 0xFFEE82EEL, "wheat" to 0xFFF5DEB3L,
            "white" to 0xFFFFFFFFL, "whitesmoke" to 0xFFF5F5F5L, "yellow" to 0xFFFFFF00L,
            "yellowgreen" to 0xFF9ACD32L
        )
    }
}
