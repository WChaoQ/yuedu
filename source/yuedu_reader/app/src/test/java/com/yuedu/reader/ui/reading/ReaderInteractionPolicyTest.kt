package com.yuedu.reader.ui.reading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderInteractionPolicyTest {
    @Test
    fun userCanScrollWhenReaderIsIdle() {
        assertTrue(isReaderUserScrollEnabled(hasSelection = false, controlsVisible = false))
    }

    @Test
    fun selectionPreventsUserScrolling() {
        assertFalse(isReaderUserScrollEnabled(hasSelection = true, controlsVisible = false))
    }

    @Test
    fun visibleControlsPreventUserScrolling() {
        assertFalse(isReaderUserScrollEnabled(hasSelection = false, controlsVisible = true))
    }

    @Test
    fun draggingSelectionHandlePreventsPagerScrolling() {
        assertFalse(
            isReaderUserScrollEnabled(
                hasSelection = false,
                controlsVisible = false,
                isDraggingSelectionHandle = true
            )
        )
    }
}
