package dev.frost819.newbv.app.ui.screen.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.frost819.newbv.app.ui.component.rememberFocusSaver
import dev.frost819.newbv.data.datastore.LeftNaviItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * [LeftNaviContent] 的插桩测试。
 *
 * 验证可见标签、无障碍名称、点击派发和展示顺序。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class LeftNaviContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var changedItem: LeftNaviItem? = null

    private fun setUpContent(
        showUgc: Boolean = false,
        showPgc: Boolean = false,
    ) {
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                var selected by remember { mutableStateOf<LeftNaviItem?>(LeftNaviItem.Home) }
                LeftNaviContent(
                    selectedItem = selected,
                    onLeftNaviItemChanged = {
                        changedItem = it
                        selected = it
                    },
                    onOpenSettings = { selected = null },
                    onFocusToContent = { false },
                    focusSaver = rememberFocusSaver(),
                    items = visibleLeftNaviItems(showUgc, showPgc),
                )
            }
        }
    }

    @Test
    fun everyNavItemHasAccessibleName() {
        setUpContent(showUgc = true, showPgc = true)

        LeftNaviItem.entries.forEach { item ->
            composeRule.onNodeWithContentDescription(item.displayName).assertIsDisplayed()
        }
        composeRule.onNodeWithContentDescription("设置").assertIsDisplayed()
    }

    @Test
    fun everyNavItemShowsItsLabel() {
        setUpContent(showUgc = true, showPgc = true)

        LeftNaviItem.entries.forEach { item ->
            composeRule.onNodeWithText(item.displayName, useUnmergedTree = true).assertIsDisplayed()
        }
        composeRule.onNodeWithText("设置", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun personalReplacesSeparateLoginEntry() {
        setUpContent()

        composeRule.onNodeWithContentDescription("个人").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("登录").assertDoesNotExist()
    }

    @Test
    fun downMovesFocusAndSelectsSearchWithoutCenter() {
        setUpContent()
        val home = composeRule.onNodeWithContentDescription("主页")
        home.requestFocus()
        home.performKeyInput { pressKey(Key.DirectionDown) }

        composeRule.onNodeWithContentDescription("搜索").assertIsFocused().assertIsSelected()
        composeRule.runOnIdle { assertEquals(LeftNaviItem.Search, changedItem) }
    }

    @Test
    fun downFromPersonalPreviewsSettingsWithoutCenter() {
        setUpContent()
        val personal = composeRule.onNodeWithContentDescription("个人")
        personal.requestFocus()
        personal.performKeyInput { pressKey(Key.DirectionDown) }

        composeRule.onNodeWithContentDescription("设置").assertIsFocused().assertIsSelected()
    }

    @Test
    fun clickOnNavItemDispatchesSelection() {
        setUpContent()

        composeRule.onNodeWithContentDescription(LeftNaviItem.Live.displayName).performClick()

        assertEquals(LeftNaviItem.Live, changedItem)
    }

    @Test
    fun navItemsFollowDisplayOrderFromTopToBottom() {
        setUpContent()

        val labels = listOf("主页", "搜索", "直播", "个人", "设置")
        val tops =
            labels.map { label ->
                composeRule
                    .onNodeWithContentDescription(label)
                    .fetchSemanticsNode()
                    .boundsInRoot.top
            }

        assertEquals(tops.sorted(), tops)
        composeRule.onNodeWithContentDescription("分区").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("影视").assertDoesNotExist()
    }

    @Test
    fun optionalRailEntriesCanBeEnabledIndependently() {
        setUpContent(showPgc = true)

        composeRule.onNodeWithContentDescription("影视").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("分区").assertDoesNotExist()
    }
}
