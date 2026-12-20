package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.core.theme.BVTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeFeedPagingTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun requestsNearEndWithoutRepeatingUntilTheUserLeavesOrRetries() {
        val hasError = mutableStateOf(false)
        var loadRequests = 0
        var manualRetries = 0
        composeRule.setContent {
            BVTheme {
                val gridState = rememberLazyGridState()
                LoadMoreNearHomeFeedEnd(gridState, itemCount = 36, enabled = !hasError.value) {
                    loadRequests++
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    modifier =
                        Modifier
                            .height(192.dp)
                            .testTag("feed"),
                ) {
                    items(36) { Spacer(Modifier.height(64.dp)) }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ListFooterTip(
                            isLoading = false,
                            isError = hasError.value,
                            hasMore = true,
                            itemsIsEmpty = false,
                            onRetry = { manualRetries++ },
                        )
                    }
                }
            }
        }

        val feed = composeRule.onNodeWithTag("feed")
        composeRule.runOnIdle { assertEquals(0, loadRequests) }
        feed.performScrollToIndex(27)
        composeRule.runOnIdle { assertEquals(1, loadRequests) }
        feed.performScrollToIndex(30)
        composeRule.runOnIdle { assertEquals(1, loadRequests) }

        feed.performScrollToIndex(0)
        feed.performScrollToIndex(27)
        composeRule.runOnIdle {
            assertEquals(2, loadRequests)
            hasError.value = true
        }
        feed.performScrollToIndex(36)
        composeRule.onNodeWithText("重试").assertIsDisplayed().performClick()
        composeRule.runOnIdle {
            assertEquals(2, loadRequests)
            assertEquals(1, manualRetries)
        }
    }
}
