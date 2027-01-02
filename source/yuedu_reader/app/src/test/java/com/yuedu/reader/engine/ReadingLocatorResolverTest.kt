package com.yuedu.reader.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingLocatorResolverTest {
    private val resolver = ReadingLocatorResolver()

    @Test
    fun keepsSavedOffsetWhenFollowingTextStillMatchesAfterSupplementaryCharacter() {
        val text = "甲😀乙丙丁"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 2,
            textLength = 5,
            savedAfter = "乙丙",
            fragmentOffset = 0
        )

        assertEquals(2, offset)
    }

    @Test
    fun findsMovedTextAnchorUsingCodePointOffsetAfterSupplementaryCharacter() {
        val text = "a😀x b😀target"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 0,
            textLength = text.codePointCount(0, text.length),
            savedAfter = "target",
            fragmentOffset = null
        )

        assertEquals(6, offset)
    }

    @Test
    fun fallsBackToFragmentWhenSavedTextWasRemoved() {
        val text = "alpha beta"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 0,
            textLength = text.length,
            savedAfter = "missing",
            fragmentOffset = 6
        )

        assertEquals(6, offset)
    }

    @Test
    fun extractsContextUsingCodePointBoundaries() {
        val text = "a😀bc"
        val context = resolver.extractBeforeAfter(text, CodePointIndex(text), 2)

        assertEquals("a😀" to "bc", context)
    }
}
