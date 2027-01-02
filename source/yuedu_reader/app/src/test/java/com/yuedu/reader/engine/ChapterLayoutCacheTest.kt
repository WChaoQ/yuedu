package com.yuedu.reader.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class ChapterLayoutCacheTest {
    @Test
    fun cachingChapterKeepsTextIndexAndBlockLookupTogether() {
        val block = EpubBlock.Paragraph(id = "paragraph-1", text = "甲😀乙")
        val chapter = EpubChapter(
            id = "chapter-1",
            href = "chapter1.xhtml",
            title = "第一章",
            blocks = listOf(block)
        )
        val cache = ChapterLayoutCache()

        cache.cacheChapter(0, chapter)

        assertSame(chapter, cache.chapter(0))
        assertEquals("甲😀乙", cache.joinedText(0))
        assertEquals(3, cache.codePointIndex(0)?.totalCodePoints)
        assertSame(block, cache.block("paragraph-1"))
    }

    @Test
    fun clearingCacheRemovesChapterAndDerivedIndexes() {
        val chapter = EpubChapter(
            id = "chapter-1",
            href = "chapter1.xhtml",
            title = "第一章",
            blocks = listOf(EpubBlock.Paragraph(id = "paragraph-1", text = "正文"))
        )
        val cache = ChapterLayoutCache()
        cache.cacheChapter(0, chapter)

        cache.clear()

        assertNull(cache.chapter(0))
        assertNull(cache.joinedText(0))
        assertNull(cache.codePointIndex(0))
        assertNull(cache.block("paragraph-1"))
    }
}
