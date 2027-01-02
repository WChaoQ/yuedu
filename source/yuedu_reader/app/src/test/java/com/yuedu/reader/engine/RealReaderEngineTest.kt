package com.yuedu.reader.engine

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RealReaderEngineTest {
    @Test
    fun opensSpineTextAndSentencesFromARealEpub() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val success = result as OpenResult.Success
            val session = success.session
            assertEquals("测试书", success.metadata?.title)
            assertEquals(listOf("第一章", "第二章"), session.toc.map { it.title })
            assertEquals("第一章", session.position.value.chapterTitle)

            val sentences = session.sentences(Locator("chapter-0", 4, 0f)).toList()
            assertTrue(sentences.any { it.text == "丙。" })

            session.goTo(Locator("chapter-1", 0, 0f))
            assertEquals("chapter-1", session.position.value.locator.chapterId)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun parseMetadataOnlyReadsTitleWithoutParsingChapters() {
        val file = createEpub()
        try {
            val result = EpubPackageParser.parseMetadataOnly(file)
            assertTrue(result is EpubPackageParser.ParseResult.Success)
            val data = (result as EpubPackageParser.ParseResult.Success).book
            assertEquals("测试书", data.metadata.title)
            assertTrue(data.chapters.isEmpty())
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesXhtmlWithDoctypeAndNbspWithoutLosingImagesOrStyles() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.1//EN" "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd">
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p id="sec1">甲&nbsp;<b>粗体</b>&mdash;<i>斜体</i>。</p><p id="sec2">第二段正文。</p></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first { "sec1" in it.anchorIds }
            assertTrue(para.spans.any { it.bold })
            assertTrue(para.spans.any { it.italic })
            assertTrue(para.text.contains("粗体"))
            assertTrue(para.text.contains("—"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun codePointHelpersHandleEmojiAndSurrogatePairs() {
        val text = "甲😀乙𠀀丙"
        assertEquals(5, ChineseTextLayout.utf16ToCodePointIndex(text, text.length))
        val afterEmoji = ChineseTextLayout.codePointToUtf16Index(text, 2)
        assertEquals('乙', text[afterEmoji])
        val afterExtB = ChineseTextLayout.codePointToUtf16Index(text, 4)
        assertEquals('丙', text[afterExtB])
    }

    @Test
    fun rejectsDrmProtectedEpub() = runBlocking {
        val encXml = """<encryption><EncryptedData>
<EncryptionMethod Algorithm="http://www.w3.org/2001/04/xmlenc#aes128-cbc"/>
<CipherData><CipherReference URI="OEBPS/chapter1.xhtml"/></CipherData>
</EncryptedData></encryption>"""
        val file = createEpub(mapOf("META-INF/encryption.xml" to encXml))
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.DrmProtected)
        } finally {
            file.delete()
        }
    }

    @Test
    fun allowsFontObfuscationWithoutFalseDrmRejection() = runBlocking {
        val encXml = """<encryption><EncryptedData>
<EncryptionMethod Algorithm="http://www.idpf.org/2008/embedding"/>
<CipherData><CipherReference URI="OEBPS/fonts/book.ttf"/></CipherData>
</EncryptedData></encryption>"""
        val file = createEpub(mapOf("META-INF/encryption.xml" to encXml))
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            (result as OpenResult.Success).session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun locatorJsonSerializationRoundTripsWithFragment() {
        val original = Locator(
            chapterId = "chapter-3",
            charOffset = 128,
            progression = 0.42f,
            snippet = "冬日之窗，半卷旧书。",
            href = "Text/ch04.xhtml",
            before = "屋外的雪下得很轻，",
            after = "冬日之窗，半卷旧书。",
            fragment = "sec2"
        )
        val json = original.serialize()
        assertTrue(json.trim().startsWith("{"))
        val restored = Locator.deserialize(json)
        assertNotNull(restored)
        assertEquals(original.formatVersion, restored!!.formatVersion)
        assertEquals(original.chapterId, restored.chapterId)
        assertEquals(original.href, restored.href)
        assertEquals(original.charOffset, restored.charOffset)
        assertEquals(original.fragment, restored.fragment)
        assertEquals(original.progression, restored.progression, 0.0001f)
    }

    @Test
    fun layoutPreservesInlineSpansAndClreqKinsoku() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val blocks = listOf(
            EpubBlock.Paragraph(
                id = "p1",
                text = "这是一段用来验证避头避尾规则的中文正文，包含「引号」、句号。以及逗号，确保标点不会出现在错误行首或行尾。",
                spans = listOf(InlineSpan(start = 2, end = 6, bold = true)),
                charOffset = 0
            )
        )
        val space = ConstraintSpace(
            widthPx = 160f,
            heightPx = 600f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.6f,
            themeFgArgb = 0xFF1A1A1AL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val result = engine.layout(0, blocks, space)
        val textItems = result.items.filterIsInstance<DrawItem.TextItem>()
        assertTrue(textItems.size >= 2)
        assertTrue(textItems.first().spans.any { it.bold })
        val forbiddenStart = setOf('，', '。', '、', '」', '』', '）', '》', '！', '？', '：', '；')
        val forbiddenEnd = setOf('「', '『', '（', '《', '【')
        for (item in textItems.drop(1)) {
            assertTrue("Line starts with forbidden punctuation: ${item.text}", item.text.first() !in forbiddenStart)
        }
        for (item in textItems.dropLast(1)) {
            assertTrue("Line ends with forbidden punctuation: ${item.text}", item.text.last() !in forbiddenEnd)
        }
        assertTrue(textItems.all { it.charPositions.last() <= space.widthPx + 0.01f })
    }

    @Test
    fun imageAltTextDoesNotShiftJoinedOffsetText() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>图注章</title></head>
<body><p>前文。</p><img src="img.png" alt="这是一段很长的图片说明文字"/><p id="after">后文。</p></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/img.png" to "PNG"),
            chapter1Override = chapter1
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val afterBlock = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first { "after" in it.anchorIds }
            val joined = ch.offsetJoinedText
            val utf16Idx = ChineseTextLayout.codePointToUtf16Index(joined, afterBlock.charOffset)
            assertEquals("后文。", joined.substring(utf16Idx, utf16Idx + 3))
        } finally {
            file.delete()
        }
    }

    @Test
    fun nestedNcxPreservesPreOrderAndLevel() {
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">嵌套目录书</dc:title></metadata>
<manifest>
<item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine toc="ncx"><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
        val ncx = """<?xml version="1.0" encoding="UTF-8"?>
<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
<navMap>
  <navPoint id="p1" playOrder="1">
    <navLabel><text>第一部</text></navLabel>
    <content src="chapter1.xhtml"/>
    <navPoint id="p1-1" playOrder="2">
      <navLabel><text>第一章</text></navLabel>
      <content src="chapter1.xhtml#s1"/>
    </navPoint>
    <navPoint id="p1-2" playOrder="3">
      <navLabel><text>第二章</text></navLabel>
      <content src="chapter2.xhtml"/>
    </navPoint>
  </navPoint>
</navMap></ncx>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/toc.ncx" to ncx),
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val toc = (parsed as EpubPackageParser.ParseResult.Success).book.toc
            assertEquals(listOf("第一部", "第一章", "第二章"), toc.map { it.title })
            assertEquals(listOf(0, 1, 1), toc.map { it.level })
        } finally {
            file.delete()
        }
    }

    @Test
    fun sameFileMultipleAnchorsAndFallbackANamePreserved() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>多锚点</title></head>
<body>
<p id="a1">第一节开头。</p>
<p>中间段落。</p>
<p><a name="a2"></a>第二节开头。</p>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val a1 = ch.blocks.firstOrNull { "a1" in it.anchorIds }
            val a2 = ch.blocks.firstOrNull { "a2" in it.anchorIds }
            assertNotNull(a1)
            assertNotNull(a2)
            assertTrue("a2 offset should follow a1", a2!!.charOffset > a1!!.charOffset)
        } finally {
            file.delete()
        }
    }

    @Test
    fun paginationDoesNotTruncateVeryLongChapter() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val longText = "这是一句用于超长章节分页测试的正文。".repeat(20)
        val blocks = (0 until 210).map { i ->
            EpubBlock.Paragraph(id = "p$i", text = longText, charOffset = i * longText.codePointCount(0, longText.length))
        }
        val space = ConstraintSpace(
            widthPx = 120f,
            heightPx = 120f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val table = engine.paginateChapter(0, blocks, space)
        assertTrue("Expected > 2000 pages without truncation, got ${table.pages.size}", table.pages.size > 2000)
    }

    @Test
    fun englishWordBoundaryIsPreservedWhenWrapping() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val blocks = listOf(
            EpubBlock.Paragraph(
                id = "en1",
                text = "Reading typography internationalization improves readability significantly.",
                charOffset = 0
            )
        )
        val space = ConstraintSpace(
            widthPx = 190f,
            heightPx = 600f,
            density = 1f,
            fontSizePx = 16f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val result = engine.layout(0, blocks, space)
        val lines = result.items.filterIsInstance<DrawItem.TextItem>().map { it.text.trimEnd() }
        assertTrue(lines.size >= 2)
        // Words like "typography" and "readability" should not be split mid-word
        assertTrue(lines.none { it.endsWith("typo") || it.endsWith("reada") })
    }

    @Test
    fun anchorOffsetDoesNotDriftAcrossViewportAndFontRelayout() = runBlocking {
        val file = createEpub(
            chapter1Override = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p>${"这是一段用来验证反复重排时锚点不往前漂移的测试文字😀。".repeat(30)}</p></body></html>"""
        )
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val targetOffset = 123
            session.goTo(Locator("chapter-0", targetOffset, 0.2f), userInitiated = false)
            assertEquals(targetOffset, session.position.value.locator.charOffset)

            // Simulate repeated viewport & font changes (20 cycles)
            for (i in 0 until 20) {
                session.updateViewport(
                    widthPx = if (i % 2 == 0) 600f else 900f,
                    heightPx = if (i % 2 == 0) 1000f else 1200f,
                    density = 2f,
                    isDual = false
                )
                session.apply(ReaderPreferences(fontSizeSp = (16 + (i % 5) * 2).toFloat()))
            }
            assertEquals(targetOffset, session.position.value.locator.charOffset)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesTableWithHeaderAndColspan() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>表格</title></head>
<body>
<table>
  <caption>数据表</caption>
  <thead><tr><th colspan="2">标题栏</th></tr></thead>
  <tbody><tr><td>甲</td><td>乙</td></tr></tbody>
</table>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val table = ch.blocks.filterIsInstance<EpubBlock.Table>().firstOrNull()
            assertNotNull(table)
            assertEquals("数据表", table!!.caption)
            assertEquals(2, table.rows.size)
            assertTrue(table.rows[0].cells[0].isHeader)
            assertEquals(2, table.rows[0].cells[0].colspan)
            assertEquals("甲", table.rows[1].cells[0].text)
            assertEquals("乙", table.rows[1].cells[1].text)
        } finally {
            file.delete()
        }
    }

    @Test
    fun malformedBrInsideBoldPreservesBoldSpanAfterBreak() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>容错</title></head>
<body><p><b>前半段<br>后半段</b>普通文本</p></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
            assertTrue(para.text.contains("前半段"))
            assertTrue(para.text.contains("后半段"))
            val afterIdx = para.text.indexOf("后半段")
            assertTrue(para.spans.any { it.bold && afterIdx in it.start until it.end })
        } finally {
            file.delete()
        }
    }

    @Test
    fun cssInheritanceAndInlineClassApplyFromWrapperDiv() {
        val css = """
            div.wrapper { color: #ff0000; font-size: 1.25em; }
            span.hi { background-color: rgba(255, 235, 59, 0.8); font-weight: bold; }
        """
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">样式书</dc:title></metadata>
<manifest>
<item id="css" href="style.css" media-type="text/css"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/></spine></package>"""
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>样式</title><link rel="stylesheet" href="style.css"/></head>
<body><div class="wrapper"><p>普通<span class="hi">重点</span>文字</p></div></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/style.css" to css),
            chapter1Override = chapter1,
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
            assertEquals(0xFFFF0000L, para.style.colorArgb)
            assertEquals(1.25f, para.style.fontSizeScale, 0.01f)
            assertTrue(para.spans.any { it.bold && it.backgroundArgb != null })
        } finally {
            file.delete()
        }
    }

    @Test
    fun tablePaginationMakesForwardProgressOnTallTable() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val rows = (1..30).map { i ->
            EpubTableRow(
                cells = listOf(
                    EpubTableCell(text = "第 $i 行左列较长文本内容", isHeader = i == 1),
                    EpubTableCell(text = "第 $i 行右列说明", isHeader = i == 1)
                )
            )
        }
        val blocks = listOf(
            EpubBlock.Table(id = "t1", caption = "长表格测试", rows = rows, charOffset = 0)
        )
        val space = ConstraintSpace(
            widthPx = 280f,
            heightPx = 180f,
            density = 1f,
            fontSizePx = 16f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val table = engine.paginateChapter(0, blocks, space)
        assertTrue("Expected tall table to span multiple pages, got ${table.pages.size}", table.pages.size >= 3)
        assertTrue(table.pages.all { it.items.isNotEmpty() })
    }


    @Test
    fun parsesEpub3OpfWithMetaModifiedWithoutError() {
        val opf = """<?xml version="1.0" encoding="utf-8"?>
<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="uid">
  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
    <dc:identifier id="uid">urn:uuid:12345678-1234-1234-1234-123456789012</dc:identifier>
    <dc:title>EPUB3 元数据测试</dc:title>
    <dc:language>zh</dc:language>
    <meta property="dcterms:modified">2024-01-01T00:00:00Z</meta>
  </metadata>
  <manifest>
    <item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml" properties="nav"/>
  </manifest>
  <spine><itemref idref="c1"/></spine>
</package>"""
        val file = createEpub(opfOverride = opf)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue("Expected EPUB3 OPF with <meta property=dcterms:modified> to parse cleanly", parsed is EpubPackageParser.ParseResult.Success)
            val book = (parsed as EpubPackageParser.ParseResult.Success).book
            assertEquals("EPUB3 元数据测试", book.metadata.title)
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesTableCellContainingParagraphWithoutLosingText() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>单元格段落</title></head>
<body>
<table>
  <tr><td><p>第一段文字</p><p>第二段文字</p></td><td rowspan="2">合并行</td></tr>
  <tr><td>普通单元格</td></tr>
</table>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val table = ch.blocks.filterIsInstance<EpubBlock.Table>().firstOrNull()
            assertNotNull(table)
            val cell = table!!.rows[0].cells[0]
            assertTrue("Expected cell text to contain 第一段文字, got: ${cell.text}", cell.text.contains("第一段文字"))
            assertTrue("Expected cell text to contain 第二段文字, got: ${cell.text}", cell.text.contains("第二段文字"))
            assertEquals(2, table.rows[0].cells[1].rowspan)
        } finally {
            file.delete()
        }
    }

    @Test
    fun codePointIndexRoundTripsSurrogatePairsInLogTime() {
        val text = "甲😀乙𠀀丙🚀丁"
        val index = CodePointIndex(text)
        assertEquals(7, index.totalCodePoints)
        assertEquals('甲', text[index.codePointToUtf16(0)])
        assertEquals('乙', text[index.codePointToUtf16(2)])
        assertEquals('丙', text[index.codePointToUtf16(4)])
        assertEquals('丁', text[index.codePointToUtf16(6)])
        assertEquals(4, index.utf16ToCodePoint(index.codePointToUtf16(4)))
        assertEquals(7, index.utf16ToCodePoint(text.length))
    }

    @Test
    fun readerPaletteResolvesSystemDarkAndPreservesReadableColors() {
        assertEquals(3, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 0, isSystemDark = true))
        assertEquals(1, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 0, isSystemDark = false))
        assertEquals(1, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 1, isSystemDark = true))
        assertEquals(3, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 2, isSystemDark = false))
        assertEquals(2, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 2, darkModeSetting = 2, isSystemDark = true))

        // White text on dark background already passes 4.5:1 and must be preserved verbatim
        val white = 0xFFFFFFFFL
        val darkBg = 0xFF121212L
        assertEquals(white, ReaderPalette.adaptForContrast(white, 0xFFE3E3E3L, darkBg))

        // Dark gray text on dark background is adjusted until contrast >= 4.5:1
        val adjusted = ReaderPalette.adaptForContrast(0xFF222222L, 0xFFE3E3E3L, darkBg)
        val ratio = ReaderPalette.contrastRatio(
            ReaderPalette.relativeLuminance(adjusted),
            ReaderPalette.relativeLuminance(darkBg)
        )
        assertTrue("Expected adjusted contrast >= 4.5, got $ratio", ratio >= 4.5)
    }

    @Test
    fun cssLexerHandlesCharsetImportsMediaAndDropsUnsupportedPseudoClasses() {
        val css = """
            @charset "utf-8";
            @import url("sub.css");
            @media print { p { color: #00ff00; } }
            p:hover { color: #ff0000; }
            p.lead::first-line { font-weight: bold; }
            p.ok { color: #123456; }
        """
        val sheet = CssStylesheet.parse(listOf(css))
        assertEquals(listOf("sub.css"), sheet.imports)
        assertTrue("Print-only rule should be skipped", sheet.rules.none { r -> r.declarations.any { it.value.equals("#00ff00", true) } })
        assertTrue("Unsupported :hover selector should be dropped", sheet.rules.none { r -> r.declarations.any { it.value.equals("#ff0000", true) } })
        assertTrue("Unsupported ::first-line selector should be dropped", sheet.rules.none { r -> r.declarations.any { it.key == "font-weight" } })
        assertTrue("Valid rule should be preserved", sheet.rules.any { r -> r.declarations.any { it.value == "#123456" } })
    }

    @Test
    fun listItemContainingParagraphPreservesListMarker() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>列表</title></head>
<body><ul><li><p>第一项内容</p><p>第一项续段</p></li></ul></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val listItem = ch.blocks.filterIsInstance<EpubBlock.ListItem>().firstOrNull()
            assertNotNull("Expected first li>p to emit EpubBlock.ListItem", listItem)
            assertTrue(listItem!!.marker.isNotBlank())
            assertTrue(listItem.text.contains("第一项内容"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun headingKeepsDefaultScaleWhenBodySetsFontSize() {
        val css = "body { font-size: 16px; }"
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">标题层级</dc:title></metadata>
<manifest>
<item id="css" href="style.css" media-type="text/css"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/></spine></package>"""
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>标题</title><link rel="stylesheet" href="style.css"/></head>
<body><h1>大标题</h1><p>正文内容</p></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/style.css" to css),
            chapter1Override = chapter1,
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val heading = ch.blocks.filterIsInstance<EpubBlock.Heading>().first()
            assertTrue("Expected h1 to stay larger than body text, got scale=${heading.style.fontSizeScale}",
                heading.style.fontSizeScale > 1.2f)
        } finally {
            file.delete()
        }
    }

    @Test
    fun suspendingGoToReturnsNavResultArrived() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val nav = session.goTo(Locator("chapter-1", 0, 0f))
            assertTrue(nav is NavResult.Arrived)
            assertEquals("chapter-1", (nav as NavResult.Arrived).position.locator.chapterId)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun progressHasAStableEstimateBeforeChapterTextIsLoaded() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val nav = session.goTo(Locator("chapter-1", 0, 0f))
            assertTrue(nav is NavResult.Arrived)
            val progress = (nav as NavResult.Arrived).position.progress
            assertTrue(progress > 0f)
            assertTrue(progress < 1f)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun progressUsesBodyTextLengthsWhenChapterLengthsAreKnown() {
        val index = ReadingProgressIndex(longArrayOf(1_000L, 1_000L))
        index.recordTextLength(0, 100)

        assertEquals(0.5f, index.progress(1, 0), 0.0001f)

        index.recordTextLength(1, 900)

        assertEquals(0.1f, index.progress(1, 0), 0.0001f)
        assertEquals(0.55f, index.progress(1, 450), 0.0001f)
    }

    private fun createEpub(
        extraEntries: Map<String, String> = emptyMap(),
        chapter1Override: String? = null,
        opfOverride: String? = null
    ): File {
        val file = Files.createTempFile("real-engine", ".epub").toFile()
        ZipOutputStream(file.outputStream()).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("mimetype", "application/epub+zip")
            put(
                "META-INF/container.xml",
                """<?xml version="1.0"?>
<container><rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles></container>"""
            )
            put(
                "OEBPS/content.opf",
                opfOverride ?: """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">测试书</dc:title></metadata>
<manifest>
<item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
            )
            put(
                "OEBPS/nav.xhtml",
                """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><nav epub:type="toc"><ol><li><a href="chapter1.xhtml">第一章</a></li><li><a href="chapter2.xhtml">第二章</a></li></ol></nav></body>
</html>"""
            )
            put(
                "OEBPS/chapter1.xhtml",
                chapter1Override ?: """<?xml version="1.0" encoding="utf-8"?><html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p>甲😀。乙!丙。</p></body></html>"""
            )
            put(
                "OEBPS/chapter2.xhtml",
                """<?xml version="1.0" encoding="utf-8"?><html xmlns="http://www.w3.org/1999/xhtml"><head><title>第二章</title></head>
<body><h1>第二章</h1><p>第二章正文。</p></body></html>"""
            )
            extraEntries.forEach(::put)
        }
        return file
    }

    @Test
    fun stylePolicyNormalizesAndCompressesFontScales() {
        assertEquals(0.75f, StylePolicy.displayScale(0.5f, 1.0f), 0.001f)
        assertEquals(1.2f, StylePolicy.displayScale(1.2f, 1.0f), 0.001f)
        assertEquals(1.4125f, StylePolicy.displayScale(1.45f, 1.0f), 0.001f)
        assertEquals(1.55f, StylePolicy.displayScale(2.0f, 1.0f), 0.001f)
        assertEquals(1.6f, StylePolicy.displayScale(2.8f, 1.0f), 0.001f)
        assertEquals(1.0f, StylePolicy.displayScale(0.8f, 0.8f), 0.001f)
    }

    @Test
    fun stylePolicyNearBlackAndMarginClamps() {
        assertTrue(StylePolicy.isNearBlack(0xFF000000L))
        assertTrue(StylePolicy.isNearBlack(0xFF333333L))
        assertFalse(StylePolicy.isNearBlack(0xFF0B57D0L))
        val (l, r) = StylePolicy.clampHorizontalMargins(120f, 120f, 400f)
        assertEquals(100f, l + r, 0.01f)
        val v = StylePolicy.clampVerticalMargin(200f, 16f, 600f)
        assertEquals(32f, v, 0.01f)
    }

    @Test
    fun darkThemeAdaptsLightBackgroundInsteadOfDroppingIt() {
        val adaptedBg = ReaderPalette.DARK.adaptBackgroundForTheme(0xFFF5F5F5L)
        val bgAlpha = (adaptedBg ushr 24) and 0xFFL
        assertTrue("Adapted background must remain visible in dark theme", bgAlpha >= 0xE0L)
        val fg = ReaderPalette.DARK.resolve(InkColor.Book(0xFF111111L, on = 0xFFF5F5F5L), isForeground = true)
        val contrast = ReaderPalette.contrastRatio(
            ReaderPalette.relativeLuminance(fg.toLong() and 0xFFFFFFFFL),
            ReaderPalette.relativeLuminance(adaptedBg)
        )
        assertTrue("Dark theme fg/bg contrast should be >= 4.5, got $contrast", contrast >= 4.5)
    }

    @Test
    fun duplicatedLeadingLinkedTocIsRemovedButBodyIsKept() {
        val heading = EpubBlock.Heading(id = "toc-title", level = 1, text = "Contents", charOffset = 0)
        var offset = heading.codePointLength
        val rows = (1..5).map { index ->
            val text = "Chapter $index"
            EpubBlock.Paragraph(
                id = "toc-$index",
                text = text,
                spans = listOf(InlineSpan(start = 0, end = text.length, href = "chapter$index.xhtml")),
                charOffset = offset
            ).also { offset += it.codePointLength }
        }
        val blocks = listOf(heading) + rows + EpubBlock.Paragraph(id = "body", text = "Actual body", charOffset = offset)
        val stripped = ChapterXhtmlParser.stripLeadingToc(blocks)
        assertEquals(listOf("Actual body"), stripped.map { it.plainText })
        assertEquals(0, stripped.first().charOffset)
    }

    @Test
    fun semanticTocNavigationIsNotRenderedInsideChapterBody() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><nav epub:type="toc"><ol><li><a href="chapter1.xhtml">Contents entry</a></li></ol></nav>
<p>Actual chapter text</p></body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        assertTrue(parsed.blocks.any { it.plainText == "Actual chapter text" })
        assertTrue(parsed.blocks.none { it.plainText.contains("Contents entry") })
    }

    @Test
    fun inlineIconImageIsKeptInsideParagraphText() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p>Before <img class="icon" src="icon.png" width="20" height="20" alt="icon"/> after</p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { "OEBPS/icon.png" }
        )
        val paragraph = parsed.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
        assertTrue(paragraph.text.contains('\uFFFC'))
        val iconSpan = paragraph.spans.firstOrNull { it.inlineImagePath == "OEBPS/icon.png" }
        assertNotNull(iconSpan)
        assertEquals(1.25f, iconSpan!!.imageWidthEm ?: 0f, 0.01f)
        assertEquals(1.25f, iconSpan.imageHeightEm ?: 0f, 0.01f)
    }

    @Test
    fun footnoteTextUsesRelativeBodyTypographyScale() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><aside id="fn1" epub:type="footnote"><p>Footnote content</p></aside><p>Body content</p></body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        val footnote = parsed.footnotes["fn1"]?.firstOrNull() as? EpubBlock.Paragraph
        assertNotNull(footnote)
        assertEquals(StylePolicy.FOOTNOTE_SCALE, footnote!!.style.fontSizeScale, 0.01f)
    }

    @Test
    fun titleClassIsRecognizedAsSemanticHeading() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p class="chapter-title">A chapter title</p><p>Body text</p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        val heading = parsed.blocks.firstOrNull() as? EpubBlock.Heading
        assertNotNull(heading)
        assertEquals(2, heading!!.level)
    }

    @Test
    fun semanticHeadingUsesStandardBodyRelativeScale() {
        val heading = EpubBlock.Heading(id = "h1", level = 1, text = "Chapter")
        val resolved = StylePolicy.apply(heading.style, heading, BookContext())
        assertEquals(StylePolicy.HEADING_1_SCALE, resolved.fontSizeScale, 0.01f)
        val body = EpubBlock.Paragraph(id = "p1", text = "Body")
        assertEquals(1f, StylePolicy.apply(body.style, body, BookContext()).fontSizeScale, 0.01f)
    }

    @Test
    fun inlineFontSizeIsNotDoubleMultiplied() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p style="font-size:1.25em"><b>粗体字</b></p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(xhtml = xhtml, chapterBase = "OEBPS", chapterIndex = 0, stylesheet = CssStylesheet(), readCss = { null }, resolveImagePath = { null })
        val p = parsed.blocks.first() as EpubBlock.Paragraph
        assertEquals(1.25f, p.style.fontSizeScale, 0.01f)
        val boldSpan = p.spans.firstOrNull { it.bold }
        assertNotNull(boldSpan)
        assertEquals(1.0f, boldSpan!!.fontScale, 0.01f)
    }

    @Test
    fun longContainerBoxPaginatesPastThreePagesWithoutTruncation() {
        val children = (1..200).map { i ->
            EpubBlock.Paragraph(
                id = "c-p-$i",
                text = "第${i}段：这是一段用于测试长容器跨页分页不会被截断的正文内容。",
                charOffset = i * 30,
                style = BlockStyle()
            )
        }
        val container = EpubBlock.ContainerBox(
            id = "long-box",
            children = children,
            charOffset = 0,
            style = BlockStyle(backgroundColorArgb = 0xFFF2F2F2L, paddingTopEm = 0.5f, paddingBottomEm = 0.5f)
        )
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val space = ConstraintSpace(
            widthPx = 360f,
            heightPx = 560f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.6f
        )
        val table = engine.paginateChapter(0, listOf(container), space)
        assertTrue("Expected > 3 pages for 200-paragraph ContainerBox, got ${table.pages.size}", table.pages.size > 3)
        val lastPageText = table.pages.last().items
            .filterIsInstance<DrawItem.TextItem>()
            .joinToString("") { it.text }
        assertTrue("Last page should contain paragraph 200, got: $lastPageText", lastPageText.contains("第200段"))
    }

    @Test
    fun locatorFallbackPrefersTextSnippetThenFragmentThenProgression() = runBlocking {
        val ch1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body>
<h1>第一章</h1>
<p id="sec-a">前面新增了若干文字用于模拟新版书籍偏移漂移。</p>
<p id="sec-b">这里是目标定位句子的核心内容。</p>
<p id="sec-c">结尾段落。</p>
</body></html>"""
        val file = createEpub(chapter1Override = ch1)
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file) as OpenResult.Success
            val session = result.session
            session.updateViewport(widthPx = 360f, heightPx = 640f, density = 1f, isDual = false)

            // 1) Text snippet matches even when charOffset shifted and fragment points elsewhere
            val textTarget = Locator(
                chapterId = "chapter-0",
                charOffset = 0,
                progression = 0.1f,
                href = "OEBPS/chapter1.xhtml",
                after = "这里是目标定位句子",
                fragment = "sec-c"
            )
            val nav1 = session.goTo(textTarget)
            assertTrue(nav1 is NavResult.Arrived)
            assertTrue((nav1 as NavResult.Arrived).position.locator.after.contains("这里是目标定位句子"))

            // 2) Missing snippet falls back to HTML ID fragment
            val fragTarget = Locator(
                chapterId = "chapter-0",
                charOffset = 0,
                progression = 0.9f,
                href = "OEBPS/chapter1.xhtml",
                after = "不存在的片段文本",
                fragment = "sec-c"
            )
            val nav2 = session.goTo(fragTarget)
            assertTrue(nav2 is NavResult.Arrived)
            assertTrue((nav2 as NavResult.Arrived).position.locator.after.contains("结尾段落"))

            session.close()
        } finally {
            file.delete()
        }
    }
}
