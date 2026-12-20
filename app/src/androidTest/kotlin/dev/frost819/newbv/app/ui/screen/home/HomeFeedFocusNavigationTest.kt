package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import dev.frost819.newbv.app.ui.component.TvLazyVerticalGrid
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.rememberFocusSaver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class HomeFeedFocusNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rapidKeysCrossUncomposedRowsWithoutChangingTheColumn() {
        setGrid()
        val first = composeRule.onNodeWithTag("card_1")
        first.requestFocus()
        first.performKeyInput { repeat(8) { pressKey(Key.DirectionDown) } }
        val deep = composeRule.onNodeWithTag("card_25")
        deep.assertIsFocused().assertIsDisplayed()
        deep.performKeyInput { repeat(8) { pressKey(Key.DirectionUp) } }
        first.assertIsFocused().assertIsDisplayed()
    }

    @Test
    fun excessDownKeysDoNotChangeColumnsWhileTheLastRowIsStillQueued() {
        setGrid()
        val first = composeRule.onNodeWithTag("card_1")
        first.requestFocus()
        first.performKeyInput { repeat(25) { pressKey(Key.DirectionDown) } }
        val last = composeRule.onNodeWithTag("card_58")
        last.assertIsFocused().assertIsDisplayed()
        last.performKeyInput { repeat(19) { pressKey(Key.DirectionUp) } }
        first.assertIsFocused().assertIsDisplayed()
    }

    @Test
    fun aHorizontalPressUsesTheQueuedRowInsteadOfThePreviouslyVisibleRow() {
        setGrid()
        val first = composeRule.onNodeWithTag("card_1")
        first.requestFocus()
        composeRule.mainClock.autoAdvance = false
        try {
            first.performKeyInput {
                repeat(8) { pressKey(Key.DirectionDown) }
                pressKey(Key.DirectionRight)
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        composeRule.onNodeWithTag("card_26").assertIsFocused().assertIsDisplayed()
    }

    @Test
    fun reversingQueuedKeysReturnsToTheSameCardAndTopRowCanLeaveTheGrid() {
        setGrid()
        val first = composeRule.onNodeWithTag("card_1")
        first.requestFocus()
        first.performKeyInput {
            repeat(8) {
                pressKey(Key.DirectionDown)
                pressKey(Key.DirectionUp)
            }
        }
        first.assertIsFocused().assertIsDisplayed()
        first.performKeyInput { pressKey(Key.DirectionUp) }
        composeRule.onNodeWithTag("top").assertIsFocused()
    }

    private fun setGrid() {
        composeRule.setContent {
            val state = rememberLazyGridState()
            val saver = rememberFocusSaver()
            val navigation = rememberHomeFeedFocusNavigation(state, saver, "test_", 60, active = true)
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .testTag("top")
                        .focusable(),
                )
                TvLazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = state,
                    modifier = Modifier.height(208.dp).then(navigation.modifier),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    pivotFraction = null,
                    focusViewportPadding = 56.dp,
                    shortFocusScroll = true,
                ) {
                    items(60) { index ->
                        Column {
                            Box(
                                Modifier
                                    .height(48.dp)
                                    .fillMaxWidth()
                                    .focusSaverItem(saver, "test_$index")
                                    .then(navigation.itemModifier(index))
                                    .testTag("card_$index")
                                    .focusable(),
                            )
                            Spacer(Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
    }
}
