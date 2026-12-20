package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchScope
import androidx.compose.foundation.lazy.layout.LazyLayoutPrefetchState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test

@OptIn(ExperimentalFoundationApi::class)
class HomeFeedPrefetchTest {
    private val scope = mockk<LazyGridPrefetchScope>()
    private val strategy = HomeFeedPrefetch()

    private fun show(
        visible: IntRange,
        count: Int = 18,
    ) {
        val items =
            visible.map { number ->
                mockk<LazyGridItemInfo> {
                    every { index } returns number
                    every { row } returns number / 3
                }
            }
        val layout =
            mockk<LazyGridLayoutInfo> {
                every { visibleItemsInfo } returns items
                every { totalItemsCount } returns count
            }
        with(strategy) { scope.onVisibleItemsUpdated(layout) }
    }

    @Test
    fun `prepares at most one row on each side and cancels stale work`() {
        val before = mockk<LazyLayoutPrefetchState.PrefetchHandle>(relaxed = true)
        val after = mockk<LazyLayoutPrefetchState.PrefetchHandle>(relaxed = true)
        every { scope.scheduleLinePrefetch(0) } returns listOf(before)
        every { scope.scheduleLinePrefetch(3) } returns listOf(after)

        show(3..8)
        show(4..8)
        verify(exactly = 1) { scope.scheduleLinePrefetch(0) }
        verify(exactly = 1) { scope.scheduleLinePrefetch(3) }
        show(3..17)
        verify(exactly = 1) { after.cancel() }
        verify(exactly = 0) { before.cancel() }
        strategy.clear()
        verify(exactly = 1) { before.cancel() }
    }

    @Test
    fun `initial view only warms the next row and empty data frees it`() {
        val handle = mockk<LazyLayoutPrefetchState.PrefetchHandle>(relaxed = true)
        every { scope.scheduleLinePrefetch(2) } returns listOf(handle)

        show(0..5)
        show(IntRange.EMPTY, count = 0)
        show(0..5, count = 6)
        verify(exactly = 1) { scope.scheduleLinePrefetch(any()) }
        verify(exactly = 1) { handle.cancel() }
    }

    @Test
    fun `disabled prefetch cancels pending work and schedules nothing`() {
        val handle = mockk<LazyLayoutPrefetchState.PrefetchHandle>(relaxed = true)
        every { scope.scheduleLinePrefetch(2) } returns listOf(handle)

        show(0..5)
        strategy.setEnabled(false)
        show(0..5)

        verify(exactly = 1) { scope.scheduleLinePrefetch(2) }
        verify(exactly = 1) { handle.cancel() }
    }
}
