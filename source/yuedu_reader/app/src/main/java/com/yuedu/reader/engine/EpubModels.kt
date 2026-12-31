package com.yuedu.reader.engine

/** Metadata extracted from an EPUB package document (OPF). */
data class BookMetadata(
    val title: String,
    val author: String = "",
    val description: String = "",
    val language: String = "",
    val identifier: String = "",
    val coverEntryPath: String? = null,
    val coverBytes: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BookMetadata) return false
        return title == other.title &&
            author == other.author &&
            description == other.description &&
            language == other.language &&
            identifier == other.identifier &&
            coverEntryPath == other.coverEntryPath &&
            coverBytes.contentEquals(other.coverBytes)
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + author.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + language.hashCode()
        result = 31 * result + identifier.hashCode()
        result = 31 * result + (coverEntryPath?.hashCode() ?: 0)
        result = 31 * result + (coverBytes?.contentHashCode() ?: 0)
        return result
    }
}

data class EpubManifestItem(
    val id: String,
    val href: String,
    val mediaType: String,
    val properties: String = ""
)

data class EpubTocEntry(
    val id: String,
    val title: String,
    val href: String,
    val fragment: String = "",
    val chapterIndex: Int = 0,
    val level: Int = 0,
    val charOffset: Int = 0
)

/** Resolved inline text styling for a span inside a block. */
data class InlineSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val superscript: Boolean = false,
    val subscript: Boolean = false,
    val monospace: Boolean = false,
    val colorArgb: Long? = null,
    val backgroundArgb: Long? = null,
    val fontScale: Float = 1f,
    val href: String? = null,
    val inlineImagePath: String? = null,
    val inlineImageAspect: Float? = null,
    val letterSpacingEm: Float = 0f,
    val smallCaps: Boolean = false,
    val textTransform: String? = null,
    val imageWidthEm: Float? = null,
    val imageHeightEm: Float? = null,
    val verticalAlign: String? = null,
    val footnoteId: String? = null,
    val footnoteText: String? = null,
    val isFootnoteRef: Boolean = false,
    val rubyText: String? = null,
    val emphasisDot: Boolean = false
)

enum class TextAlignMode {
    START, CENTER, END, JUSTIFY
}

enum class BorderStyle {
    NONE, SOLID, DASHED, DOTTED, DOUBLE
}

/** Style properties resolved from CSS subset for a block element. */
data class BlockStyle(
    val fontSizeScale: Float = 1f,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val textAlign: TextAlignMode = TextAlignMode.JUSTIFY,
    val textIndentEm: Float = 0f,
    val lineHeightRatio: Float? = null,
    val letterSpacingEm: Float = 0f,
    val marginTopEm: Float = 0f,
    val marginBottomEm: Float = 0.65f,
    val marginLeftEm: Float = 0f,
    val marginRightEm: Float = 0f,
    val marginLeftAuto: Boolean = false,
    val marginRightAuto: Boolean = false,
    val paddingLeftEm: Float = 0f,
    val paddingRightEm: Float = 0f,
    val paddingTopEm: Float = 0f,
    val paddingBottomEm: Float = 0f,
    val maxWidthRatio: Float? = null,
    val colorArgb: Long? = null,
    val backgroundColorArgb: Long? = null,
    val pageBreakBefore: Boolean = false,
    val pageBreakAfter: Boolean = false,
    val monospace: Boolean = false,
    val quoteDepth: Int = 0,
    val borderWidthEm: Float = 0f,
    val borderColorArgb: Long? = null,
    val borderTopWidthEm: Float = 0f,
    val borderRightWidthEm: Float = 0f,
    val borderBottomWidthEm: Float = 0f,
    val borderLeftWidthEm: Float = 0f,
    val borderTopColorArgb: Long? = null,
    val borderRightColorArgb: Long? = null,
    val borderBottomColorArgb: Long? = null,
    val borderLeftColorArgb: Long? = null,
    val borderStyle: BorderStyle = BorderStyle.SOLID,
    val borderRadiusEm: Float = 0f,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val textTransform: String? = null,
    val smallCaps: Boolean = false,
    val opacity: Float = 1f,
    val listStyleType: String? = null,
    val emphasisDot: Boolean = false,
    val floatMode: String? = null
)

data class EpubTableCell(
    val text: String,
    val spans: List<InlineSpan> = emptyList(),
    val style: BlockStyle = BlockStyle(),
    val colspan: Int = 1,
    val rowspan: Int = 1,
    val isHeader: Boolean = false,
    val blocks: List<EpubBlock> = emptyList(),
    val verticalAlign: String = "middle"
)

data class EpubTableRow(
    val cells: List<EpubTableCell>,
    val isHeader: Boolean = false
)

sealed interface EpubBlock {
    val id: String
    val anchorIds: Set<String>
    val charOffset: Int
    val codePointLength: Int
    val plainText: String
    /** Text that contributes to chapter charOffset calculations (excludes image alt text). */
    val offsetText: String get() = if (codePointLength > 0) plainText else ""
    val style: BlockStyle

    data class Heading(
        override val id: String,
        val level: Int,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(
            fontSizeScale = when (level) {
                1 -> 1.45f
                2 -> 1.3f
                3 -> 1.18f
                4 -> 1.08f
                else -> 1.0f
            },
            bold = true,
            textAlign = TextAlignMode.START,
            marginTopEm = if (level <= 2) 1.0f else 0.7f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class Paragraph(
        override val id: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0,
        val isBlankSpacer: Boolean = false,
        val isCaption: Boolean = false
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class BlockQuote(
        override val id: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f,
            marginLeftEm = 1.0f,
            paddingLeftEm = 0.75f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class ListItem(
        override val id: String,
        val marker: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        val depth: Int = 0,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginBottomEm = 0.35f,
            marginLeftEm = 1.2f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class Preformatted(
        override val id: String,
        val text: String,
        override val style: BlockStyle = BlockStyle(
            fontSizeScale = 0.88f,
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f,
            paddingTopEm = 0.5f,
            paddingBottomEm = 0.5f,
            paddingLeftEm = 0.7f,
            monospace = true
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class ImageBlock(
        override val id: String,
        val entryPath: String,
        val alt: String = "",
        val widthRatio: Float? = null,
        val aspectHint: Float? = null,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.CENTER,
            marginTopEm = 0.6f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = alt
        override val codePointLength: Int get() = 0
    }

    data class Table(
        override val id: String,
        val caption: String? = null,
        val rows: List<EpubTableRow>,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.6f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String
            get() = rows.joinToString("\n") { r -> r.cells.joinToString("\t") { it.text } }
        override val codePointLength: Int get() = plainText.codePointCount(0, plainText.length)
    }

    data class HorizontalRule(
        override val id: String,
        override val style: BlockStyle = BlockStyle(
            marginTopEm = 0.8f,
            marginBottomEm = 0.8f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = ""
        override val codePointLength: Int get() = 0
    }

    data class ContainerBox(
        override val id: String,
        val children: List<EpubBlock>,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = children.joinToString("\n") { it.plainText }
        override val offsetText: String get() = children.joinToString("") { it.offsetText }
        override val codePointLength: Int get() = children.sumOf { it.codePointLength }
    }

    data class MediaPlaceholder(
        override val id: String,
        val mediaKind: String, // "audio" or "video"
        val label: String,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.CENTER,
            marginTopEm = 0.5f,
            marginBottomEm = 0.5f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = label
        override val codePointLength: Int get() = 0
    }
}

data class EpubChapter(
    val id: String,
    val href: String,
    val title: String,
    val blocks: List<EpubBlock>,
    val textLength: Int = blocks.sumOf { it.codePointLength },
    val footnotes: Map<String, List<EpubBlock>> = emptyMap()
) {
    /** Plain paragraph texts for sentence iteration and search. */
    val paragraphs: List<String>
        get() = blocks.mapNotNull { it.plainText.takeIf(String::isNotBlank) }

    /** Joined chapter text strictly matching block.charOffset / codePointLength (no image alt). */
    val offsetJoinedText: String
        get() = blocks.joinToString("") { it.offsetText }
}

data class EpubBookData(
    val metadata: BookMetadata,
    val chapters: List<EpubChapter>,
    val toc: List<TocItem>,
    val tocEntries: List<EpubTocEntry>,
    val imageEntries: Map<String, String> = emptyMap(),
    val fontEntries: Map<String, ByteArray> = emptyMap()
) {
    val totalChars: Int = chapters.sumOf { it.textLength }.coerceAtLeast(1)
    val chapterStartOffsets: IntArray = IntArray(chapters.size).also { starts ->
        var acc = 0
        for (i in chapters.indices) {
            starts[i] = acc
            acc += chapters[i].textLength
        }
    }
}
