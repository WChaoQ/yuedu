package com.yuedu.reader.engine

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    }

    private fun createEpub(
        extraEntries: Map<String, String> = emptyMap(),
        chapter1Override: String? = null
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
                """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">测试书</dc:title></metadata>
<manifest>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml" properties="nav"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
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
}
