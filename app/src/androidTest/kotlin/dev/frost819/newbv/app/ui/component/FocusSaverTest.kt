package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证记录浏览焦点和恢复页面焦点各自的行为。 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class FocusSaverTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun recordingFocusWhilePageIsVisibleDoesNotRunRestoration() {
        val saver = FocusSaver(mutableStateOf(""))
        composeRule.setContent {
            saver.RestoreFocus()
            CardsForFocusTest(saver)
        }

        composeRule.onNodeWithTag("first").requestFocus()
        composeRule.runOnIdle { saver.saveFocusedKey("second") }
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("first").assertIsFocused()
    }

    @Test
    fun returningToPageRestoresSavedCard() {
        val saver = FocusSaver(mutableStateOf(""))
        val showingPage = mutableStateOf(true)
        composeRule.setContent {
            if (showingPage.value) {
                saver.RestoreFocus()
                CardsForFocusTest(saver)
            }
        }

        composeRule.onNodeWithTag("second").requestFocus().assertIsFocused()
        composeRule.runOnIdle { showingPage.value = false }
        composeRule.onNodeWithTag("second").assertDoesNotExist()
        composeRule.runOnIdle { showingPage.value = true }
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("second").assertIsFocused()
    }
}

@Composable
private fun CardsForFocusTest(saver: FocusSaver) {
    Row {
        FocusTestCard(saver, "first")
        FocusTestCard(saver, "second")
    }
}

@Composable
private fun FocusTestCard(
    saver: FocusSaver,
    key: String,
) {
    Box(
        Modifier
            .size(60.dp)
            .testTag(key)
            .focusSaverItem(saver, key)
            .focusable(),
    )
}
