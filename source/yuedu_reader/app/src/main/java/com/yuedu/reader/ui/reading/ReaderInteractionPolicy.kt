package com.yuedu.reader.ui.reading

internal fun isReaderUserScrollEnabled(
    hasSelection: Boolean,
    controlsVisible: Boolean,
    isDraggingSelectionHandle: Boolean = false
): Boolean = !hasSelection && !controlsVisible && !isDraggingSelectionHandle
