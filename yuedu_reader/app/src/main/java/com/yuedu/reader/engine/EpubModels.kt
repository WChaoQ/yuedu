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
    val chapterIndex: Int = 0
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
    val href: String? = null
)

enum class TextAlignMode {
    START, CENTER, END, JUSTIFY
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
    val paddingLeftEm: Float = 0f,
    val paddingTopEm: Float = 0f,
    val paddingBottomEm: Float = 0f,
    val colorArgb: Long? = null,
    val backgroundColorArgb: Long? = null,
    val pageBreakBefore: Boolean = false,
    val pageBreakAfter: Boolean = false,
    val monospace: Boolean = false
)

sealed interface EpubBlock {
    val id: String
    val anchorIds: Set<String>
    val charOffset: Int
    val codePointLength: Int
    val plainText: String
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
        override val charOffset: Int = 0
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
}

data class EpubChapter(
    val id: String,
    val href: String,
    val title: String,
    val blocks: List<EpubBlock>,
    val textLength: Int = blocks.sumOf { it.codePointLength }
) {
    /** Plain paragraph texts for sentence iteration and search. */
    val paragraphs: List<String>
        get() = blocks.mapNotNull { it.plainText.takeIf(String::isNotBlank) }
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
