package dev.frost819.newbv.app.ui.component.videocard

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.tv.material3.MaterialTheme as TvMaterialTheme

/**
 * [SmallVideoCard] 的插桩测试。
 *
 * 验证卡片显示内容（标题、UP 主名、播放数、时长）。
 * 验证长按操作面板仅在展开时获取焦点和处理返回。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SmallVideoCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val fakeData =
        VideoCardData(
            avid = 12345L,
            title = "测试视频标题",
            cover = "http://example.com/cover.jpg",
            upName = "测试UP主",
            upMid = 100L,
            playString = "1.0万",
            danmakuString = "500",
            timeString = "02:00",
            pubTime = "2024-01-01",
        )

    private fun setContent(content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.setContent {
            TvMaterialTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun displays_title() {
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {})
            }
        }
        composeRule.onNodeWithText("测试视频标题").assertIsDisplayed()
    }

    @Test
    fun displays_upName() {
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {})
            }
        }
        composeRule.onNodeWithText("测试UP主").assertIsDisplayed()
    }

    @Test
    fun displays_playCount() {
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {})
            }
        }
        composeRule.onNodeWithText("1.0万").assertIsDisplayed()
    }

    @Test
    fun displays_duration() {
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {})
            }
        }
        composeRule.onNodeWithText("02:00").assertIsDisplayed()
    }

    @Test
    fun displays_allFieldsTogether() {
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {})
            }
        }
        composeRule.onNodeWithText("测试视频标题").assertIsDisplayed()
        composeRule.onNodeWithText("测试UP主").assertIsDisplayed()
        composeRule.onNodeWithText("1.0万").assertIsDisplayed()
        composeRule.onNodeWithText("02:00").assertIsDisplayed()
    }

    @Test
    fun longAndShortTitlesUseOneLine() {
        val longTitle = "这是会超过卡片宽度的一条标题，焦点停留后用循环滚动展示补充信息"
        setContent {
            androidx.compose.foundation.layout.Row {
                Box(Modifier.width(130.dp)) {
                    SmallVideoCard(data = fakeData.copy(cover = ""), onClick = {})
                }
                Box(Modifier.width(130.dp)) {
                    SmallVideoCard(data = fakeData.copy(title = longTitle, cover = ""), onClick = {})
                }
            }
        }
        for (title in listOf(fakeData.title, longTitle)) {
            val layouts = mutableListOf<TextLayoutResult>()
            composeRule
                .onNodeWithText(title, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertEquals(1, layouts.single().lineCount)
        }
    }

    @Test
    fun remoteAndTouchEachOpenTheFocusedCardOnce() {
        var opened = 0
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData.copy(cover = ""), onClick = { opened++ })
            }
        }
        val card = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
        card.requestFocus()
        card.assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.runOnIdle { assertEquals(1, opened) }
        card.performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(2, opened) }
    }

    @Test
    fun holdingRemoteConfirmationOpensActionsWithoutOpeningTheVideo() {
        var opened = 0
        var actionInvoked = 0
        setContent {
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(
                    data = fakeData.copy(cover = ""),
                    onClick = { opened++ },
                    onAddWatchLater = { actionInvoked++ },
                )
            }
        }
        val card = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick))
        card.requestFocus()
        card.performKeyInput { keyDown(Key.DirectionCenter) }
        composeRule.mainClock.advanceTimeBy(650L)
        val action = composeRule.onNodeWithContentDescription("稍后再看")
        action.assertIsDisplayed().assertIsFocused()
        action.performKeyInput { keyUp(Key.DirectionCenter) }
        composeRule.runOnIdle {
            assertEquals(0, opened)
            assertEquals(0, actionInvoked)
        }
    }

    @Test
    fun actionsOpenWithFocusAndBackHidesThem() {
        lateinit var backDispatcher: OnBackPressedDispatcher
        setContent {
            backDispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            Box(modifier = Modifier.width(300.dp)) {
                SmallVideoCard(data = fakeData, onClick = {}, onAddWatchLater = {})
            }
        }
        val action = composeRule.onNodeWithContentDescription("稍后再看")
        action.assertDoesNotExist()
        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick))
            .performSemanticsAction(SemanticsActions.OnLongClick)
        action.assertIsDisplayed().assertIsFocused()
        composeRule.runOnIdle { backDispatcher.onBackPressed() }
        action.assertDoesNotExist()
        composeRule.onNodeWithText("1.0万").assertIsDisplayed()
    }
}
