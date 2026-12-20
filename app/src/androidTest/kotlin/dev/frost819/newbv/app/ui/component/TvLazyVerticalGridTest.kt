package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TvLazyVerticalGridTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun movingBetweenRowsKeepsTheColumnAndScrollsOnlyWhenNeeded() = verifyRowNavigation(shortFocusScroll = false)

    @Test
    fun shortFocusScrollKeepsTheColumnAndScrollsOnlyWhenNeeded() = verifyRowNavigation(shortFocusScroll = true)

    private fun verifyRowNavigation(shortFocusScroll: Boolean) {
        val gridState = LazyGridState()
        composeRule.setContent {
            TvLazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = gridState,
                modifier = Modifier.height(208.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                pivotFraction = null,
                focusViewportPadding = 56.dp,
                shortFocusScroll = shortFocusScroll,
            ) {
                items(18) { index ->
                    Column {
                        Box(
                            Modifier
                                .height(48.dp)
                                .fillMaxWidth()
                                .testTag("card_$index")
                                .focusable(),
                        )
                        Spacer(Modifier.height(40.dp))
                    }
                }
            }
        }

        val first = composeRule.onNodeWithTag("card_1")
        first.requestFocus()
        first.performKeyInput { pressKey(Key.DirectionDown) }
        val secondRow = composeRule.onNodeWithTag("card_4")
        secondRow.assertIsFocused()
        composeRule.runOnIdle {
            assertEquals(0, gridState.firstVisibleItemIndex)
            assertEquals(0, gridState.firstVisibleItemScrollOffset)
        }

        for (index in 4..13 step 3) {
            composeRule.onNodeWithTag("card_$index").performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.onNodeWithTag("card_${index + 3}").assertIsFocused().assertIsDisplayed()
        }
        composeRule.runOnIdle { assertTrue(gridState.firstVisibleItemIndex > 0) }

        for (index in 16 downTo 4 step 3) {
            composeRule.onNodeWithTag("card_$index").performKeyInput { pressKey(Key.DirectionUp) }
            composeRule.onNodeWithTag("card_${index - 3}").assertIsFocused().assertIsDisplayed()
        }
        if (shortFocusScroll) {
            first.performKeyInput { repeat(4) { pressKey(Key.DirectionDown) } }
            val deep = composeRule.onNodeWithTag("card_13")
            deep.assertIsFocused().assertIsDisplayed()
            deep.performKeyInput { repeat(4) { pressKey(Key.DirectionUp) } }
            first.assertIsFocused().assertIsDisplayed()
        }
    }
}
