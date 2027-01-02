package com.yuedu.reader.engine

import java.util.concurrent.ConcurrentHashMap

internal class ChapterLayoutCache {
    private val chapters = ConcurrentHashMap<Int, EpubChapter>()
    private val pageTables = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollSlices = ConcurrentHashMap<Int, List<ScrollChunkData>>()
    private val joinedTexts = ConcurrentHashMap<Int, String>()
    private val codePointIndices = ConcurrentHashMap<Int, CodePointIndex>()
    private val blocksById = ConcurrentHashMap<String, EpubBlock>()
    private val blockIdsByChapter = ConcurrentHashMap<Int, List<String>>()

    fun chapter(chapterIndex: Int): EpubChapter? = chapters[chapterIndex]

    fun cacheChapter(chapterIndex: Int, chapter: EpubChapter) {
        chapters[chapterIndex] = chapter
        val joinedText = chapter.offsetJoinedText
        joinedTexts[chapterIndex] = joinedText
        codePointIndices[chapterIndex] = CodePointIndex(joinedText)
        val ids = ArrayList<String>(chapter.blocks.size)
        chapter.blocks.forEach { block ->
            blocksById[block.id] = block
            ids += block.id
        }
        blockIdsByChapter[chapterIndex] = ids
    }

    fun joinedText(chapterIndex: Int): String? = joinedTexts[chapterIndex]

    fun codePointIndex(chapterIndex: Int): CodePointIndex? = codePointIndices[chapterIndex]

    fun block(blockId: String): EpubBlock? = blocksById[blockId]

    fun pageTable(chapterIndex: Int): ChapterLayoutTable? = pageTables[chapterIndex]

    fun cachePageTable(chapterIndex: Int, table: ChapterLayoutTable) {
        pageTables[chapterIndex] = table
    }

    fun scrollSlices(chapterIndex: Int): List<ScrollChunkData>? = scrollSlices[chapterIndex]

    fun cacheScrollSlices(chapterIndex: Int, slices: List<ScrollChunkData>) {
        scrollSlices[chapterIndex] = slices
    }

    fun hasLayout(chapterIndex: Int, isVerticalScroll: Boolean): Boolean =
        if (isVerticalScroll) scrollSlices.containsKey(chapterIndex)
        else pageTables.containsKey(chapterIndex)

    fun hasScrollSlices(chapterIndex: Int): Boolean = scrollSlices.containsKey(chapterIndex)

    fun clearLayouts() {
        pageTables.clear()
        scrollSlices.clear()
    }

    fun totalPageCount(): Int = pageTables.values.sumOf { it.pages.size }

    fun clear() {
        chapters.clear()
        clearLayouts()
        joinedTexts.clear()
        codePointIndices.clear()
        blocksById.clear()
        blockIdsByChapter.clear()
    }

    fun pruneAround(
        centerChapter: Int,
        windowRadius: Int,
        archive: EpubPackageParser.LazyEpubArchive
    ) {
        val keepRange = (centerChapter - windowRadius)..(centerChapter + windowRadius)
        chapters.pruneOutside(keepRange)
        pageTables.pruneOutside(keepRange)
        scrollSlices.pruneOutside(keepRange)
        joinedTexts.pruneOutside(keepRange)
        codePointIndices.pruneOutside(keepRange)
        blockIdsByChapter.keys.filter { it !in keepRange }.forEach { chapterIndex ->
            blockIdsByChapter.remove(chapterIndex)?.forEach { blocksById.remove(it) }
        }
        archive.pruneChaptersAround(centerChapter, windowRadius)
    }

    private fun <V> ConcurrentHashMap<Int, V>.pruneOutside(keepRange: IntRange) {
        keys.filter { it !in keepRange }.forEach { remove(it) }
    }
}
