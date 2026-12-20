package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow

private const val HOME_FEED_LOOKAHEAD = 9

/** 靠近网格末尾时发起续页。页内连续滚动复用同一次请求。 */
@Composable
internal fun LoadMoreNearHomeFeedEnd(
    gridState: LazyGridState,
    itemCount: Int,
    enabled: Boolean,
    onLoadMore: () -> Unit,
) {
    val loadMore = rememberUpdatedState(onLoadMore)
    var requestedCount by remember(gridState) { mutableIntStateOf(-1) }
    LaunchedEffect(gridState, itemCount, enabled) {
        if (itemCount == 0) requestedCount = -1
        if (!enabled || itemCount == 0) return@LaunchedEffect
        snapshotFlow {
            val lastVisible =
                gridState.layoutInfo.visibleItemsInfo
                    .lastOrNull()
                    ?.index ?: -1
            lastVisible >= (itemCount - HOME_FEED_LOOKAHEAD).coerceAtLeast(0)
        }.collect { nearEnd ->
            if (!nearEnd) {
                requestedCount = -1
            } else if (requestedCount != itemCount) {
                requestedCount = itemCount
                loadMore.value.invoke()
            }
        }
    }
}
