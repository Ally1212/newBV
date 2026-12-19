package dev.frost819.newbv.app.ui.screen.main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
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
 * 侧边栏是纯图标栏，文字不可见，因此名称通过图标 contentDescription 携带：
 * 这里同时验证无障碍名称（读屏可用）与点击派发，并锁死展示顺序。
 */
@RunWith(AndroidJUnit4::class)
class LeftNaviContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var changedItem: LeftNaviItem? = null

    private fun setUpContent(isLogin: Boolean = true) {
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                LeftNaviContent(
                    isLogin = isLogin,
                    avatar = "",
                    selectedItem = LeftNaviItem.Home,
                    onLeftNaviItemChanged = { changedItem = it },
                    onOpenSettings = {},
                    onShowUserPanel = {},
                    onFocusToContent = { false },
                    onLogin = {},
                    focusSaver = rememberFocusSaver(),
                )
            }
        }
    }

    @Test
    fun everyNavItemHasAccessibleName() {
        setUpContent()

        LeftNaviItem.entries.forEach { item ->
            composeRule.onNodeWithContentDescription(item.displayName).assertIsDisplayed()
        }
        composeRule.onNodeWithContentDescription("设置").assertIsDisplayed()
    }

    @Test
    fun showsLoginEntryWhenLoggedOut() {
        setUpContent(isLogin = false)

        composeRule.onNodeWithContentDescription("登录").assertIsDisplayed()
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

        val tops =
            LeftNaviDisplayOrder.map { item ->
                composeRule
                    .onNodeWithContentDescription(item.displayName)
                    .fetchSemanticsNode()
                    .boundsInRoot.top
            }

        assertEquals(tops.sorted(), tops)
        assertEquals("主页", LeftNaviDisplayOrder.first().displayName)
        assertEquals("个人", LeftNaviDisplayOrder.last().displayName)
    }
}
