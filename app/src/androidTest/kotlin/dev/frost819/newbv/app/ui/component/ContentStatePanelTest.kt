package dev.frost819.newbv.app.ui.component

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.frost819.newbv.core.theme.BVTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ContentStatePanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyAndErrorHaveDifferentActions() {
        composeRule.setContent {
            BVTheme {
                ListFooterTip(isLoading = false, isError = false, hasMore = false, itemsIsEmpty = true)
            }
        }
        composeRule.onNodeWithText("这里还没有内容").assertIsDisplayed()
        composeRule.onNodeWithText("重试").assertDoesNotExist()
    }

    @Test
    fun guestPromptOffersSignInFromTheRemote() {
        var sent = 0
        composeRule.setContent {
            BVTheme {
                SignInPrompt(
                    title = "登录后查看关注直播",
                    description = "同步你关注的主播。",
                    onSignIn = { sent++ },
                )
            }
        }
        composeRule.onNodeWithText("登录后查看关注直播").assertIsDisplayed()
        val signIn = composeRule.onNodeWithText("去登录")
        signIn.requestFocus()
        signIn.performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.runOnIdle { assertEquals(1, sent) }
    }
}
