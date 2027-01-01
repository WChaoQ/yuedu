package com.yuedu.reader.ui.reading

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Official Compose [HorizontalPager] host for horizontal page-turning reading mode.
 * Pre-composes 1 page before and after the current page for smooth, low-jank swiping.
 */
@Composable
fun HorizontalPagerBookView(
    pageCount: Int,
    currentPage: Int,
    onPageSettled: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pageContent: @Composable (pageIndex: Int) -> Unit
) {
    if (pageCount <= 0) return
    val safeInitial = currentPage.coerceIn(0, pageCount - 1)
    val pagerState = rememberPagerState(initialPage = safeInitial) { pageCount }

    LaunchedEffect(currentPage, pageCount) {
        val target = currentPage.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled -> onPageSettled(settled) }
    }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = modifier
    ) { page ->
        pageContent(page)
    }
}
