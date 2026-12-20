package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.core.focus.TvFocus
import dev.frost819.newbv.core.theme.BVTheme
import dev.frost819.newbv.core.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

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

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun darkTheme_keepsBlueSelectionAfterFocusLeaves() {
        verifySelectionColors(ThemeMode.Dark, TvFocus.Blue, Color(0xFF253550))
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun lightTheme_keepsBlueSelectionAfterFocusLeaves() {
        verifySelectionColors(ThemeMode.Light, TvFocus.Blue, Color(0xFFE6EEFB))
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun focusedFirstTabHasTwoUnclippedRoundedEnds() {
        composeRule.setContent {
            BVTheme(themeMode = ThemeMode.Light) {
                TopNav(items = items, modifier = Modifier.testTag("tab-row"))
            }
        }
        composeRule.onNodeWithText("推荐").requestFocus().assertIsFocused()

        val pixels = composeRule.onNodeWithTag("tab-row").captureToImage().toPixelMap()
        val spans =
            (0 until pixels.height).mapNotNull { row ->
                val matching =
                    (0 until pixels.width).filter { column ->
                        pixels[column, row].toArgb() ==
                            TvFocus.Blue.toArgb()
                    }
                if (matching.isEmpty()) null else matching.first()..matching.last()
            }
        val middle = spans[spans.size / 2]
        for (shoulder in listOf(spans[2], spans[spans.lastIndex - 2])) {
            val leftInset = shoulder.first - middle.first
            val rightInset = middle.last - shoulder.last
            assertThat(leftInset).isAtLeast(5)
            assertThat(rightInset).isAtLeast(5)
            assertThat(abs(leftInset - rightInset)).isAtMost(2)
        }
    }

    private fun verifySelectionColors(
        themeMode: ThemeMode,
        focusedColor: Color,
        restingColor: Color,
    ) {
        composeRule.setContent {
            BVTheme(themeMode = themeMode) {
                Column {
                    TopNav(items = items)
                    Box(Modifier.size(32.dp).testTag("content").focusable())
                }
            }
        }

        val tab = composeRule.onNodeWithText("推荐")
        tab.requestFocus()
        tab.assertIsFocused().assertIsSelected()
        assertThat(selectionFill(tab)).isEqualTo(focusedColor.toArgb())

        composeRule.mainClock.autoAdvance = false
        tab.performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.mainClock.advanceTimeBy(32)
        val nextTab = composeRule.onNodeWithText("热门")
        nextTab.assertIsFocused().assertIsSelected()
        assertThat(selectionFill(nextTab)).isEqualTo(focusedColor.toArgb())
        composeRule.mainClock.autoAdvance = true

        composeRule.onNodeWithTag("content").requestFocus().assertIsFocused()
        nextTab.assertIsSelected()
        assertThat(selectionFill(nextTab)).isEqualTo(restingColor.toArgb())
    }

    private fun selectionFill(tab: SemanticsNodeInteraction): Int {
        val pixels = tab.captureToImage().toPixelMap()
        return pixels[pixels.width / 8, pixels.height / 2].toArgb()
    }

    private fun setContent(selected: AtomicReference<String?>) {
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                TopNav(
                    items = items,
                    onSelectedChanged = { selected.set(it.displayName) },
                )
            }
        }
        composeRule.waitForIdle()
    }
}
