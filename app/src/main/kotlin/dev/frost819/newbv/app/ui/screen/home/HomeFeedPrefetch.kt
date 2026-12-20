package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchScope
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchStrategy
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.layout.LazyLayoutPrefetchState
import androidx.compose.foundation.lazy.layout.NestedPrefetchScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun rememberHomeFeedGridState(
    active: Boolean,
    prefetchEnabled: Boolean = true,
): LazyGridState {
    val strategy = remember { HomeFeedPrefetch() }
    SideEffect { strategy.setEnabled(active && prefetchEnabled) }
    if (active) {
        DisposableEffect(strategy) { onDispose { strategy.clear() } }
    }
    return rememberLazyGridState(prefetchStrategy = strategy)
}

/** 遥控器每次移动一行。交给 Compose 在空闲帧预排上下各一行，无需等下一次按键再决定方向。 */
@OptIn(ExperimentalFoundationApi::class)
internal class HomeFeedPrefetch : LazyGridPrefetchStrategy {
    private val pending = mutableMapOf<Int, List<LazyLayoutPrefetchState.PrefetchHandle>>()
    private var enabled = true

    fun setEnabled(enabled: Boolean) {
        if (this.enabled == enabled) return
        this.enabled = enabled
        if (!enabled) clear()
    }

    override fun LazyGridPrefetchScope.onVisibleItemsUpdated(layoutInfo: LazyGridLayoutInfo) {
        if (!enabled) {
            clear()
            return
        }
        val visible = layoutInfo.visibleItemsInfo
        val first = visible.firstOrNull()
        val last = visible.lastOrNull()
        if (first == null || last == null || first.row < 0 || last.row < 0) {
            clear()
            return
        }
        val above = first.row - 1
        val below = if (last.index + 1 < layoutInfo.totalItemsCount) last.row + 1 else -1
        pending.entries.removeAll { (line, handles) ->
            if (line == above || line == below) return@removeAll false
            handles.forEach { it.cancel() }
            true
        }
        if (below >= 0) pending.getOrPut(below) { scheduleLinePrefetch(below) }
        if (above >= 0) pending.getOrPut(above) { scheduleLinePrefetch(above) }
    }

    override fun LazyGridPrefetchScope.onScroll(
        delta: Float,
        layoutInfo: LazyGridLayoutInfo,
    ) = Unit

    override fun NestedPrefetchScope.onNestedPrefetch(firstVisibleItemIndex: Int) = Unit

    fun clear() {
        pending.values.forEach { handles -> handles.forEach { it.cancel() } }
        pending.clear()
    }
}
