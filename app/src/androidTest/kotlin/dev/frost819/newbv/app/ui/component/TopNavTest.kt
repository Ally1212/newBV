package dev.frost819.newbv.app.ui.component

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicReference

/** [TopNav] 的焦点、选中与点击回调测试。 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TopNavTest {
    @get:Rule
    val composeRule = createComposeRule()

    private data class Item(
        override val displayName: String,
    ) : TopNavItem

    private val items = listOf(Item("推荐"), Item("热门"), Item("动态"))

    @Test
    fun dpadRight_selectsNextTabAndNotifies() {
        val selected = AtomicReference<String?>(null)
        setContent(selected)

        composeRule.onNodeWithText("推荐").requestFocus()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("推荐").performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("热门").assertIsFocused().assertIsSelected()
        composeRule.onNodeWithText("推荐").assertIsNotSelected()
        assertThat(selected.get()).isEqualTo("热门")
    }

    @Test
    fun clickingCurrentTab_invokesRefreshCallback() {
        val clicked = AtomicReference<String?>(null)
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                TopNav(
                    items = items,
                    isLargePadding = true,
                    onClick = { clicked.set(it.displayName) },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("推荐").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("推荐").assertIsSelected()
        assertThat(clicked.get()).isEqualTo("推荐")
    }

    private fun setContent(selected: AtomicReference<String?>) {
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                TopNav(
                    items = items,
                    isLargePadding = true,
                    onSelectedChanged = { selected.set(it.displayName) },
                )
            }
        }
        composeRule.waitForIdle()
    }
}
