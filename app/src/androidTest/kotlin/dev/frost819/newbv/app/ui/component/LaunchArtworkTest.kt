package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.tv.material3.Text
import dev.frost819.newbv.R
import dev.frost819.newbv.core.theme.BVTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证开场动画结束后，覆盖层会退出并显示首页。 */
@RunWith(AndroidJUnit4::class)
class LaunchArtworkTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun artworkGivesWayToHomeAfterAnimation() {
        composeRule.mainClock.autoAdvance = false
        val appName = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.app_name)
        composeRule.setContent {
            BVTheme {
                var showingArtwork by remember { mutableStateOf(true) }
                Box {
                    Text("首页")
                    if (showingArtwork) {
                        LaunchArtwork(onFinished = { showingArtwork = false })
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithText(appName).assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(400)
        composeRule.onNodeWithText(appName).assertDoesNotExist()
        composeRule.onNodeWithText("首页").assertIsDisplayed()
    }

    @Test
    fun artworkWaitsForContentBeforeFading() {
        composeRule.mainClock.autoAdvance = false
        val appName = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.app_name)
        var contentReady by mutableStateOf(false)

        composeRule.setContent {
            BVTheme {
                var showingArtwork by remember { mutableStateOf(true) }
                Box {
                    Text("首页")
                    if (showingArtwork) {
                        LaunchArtwork(
                            contentReady = contentReady,
                            onFinished = { showingArtwork = false },
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(900)
        composeRule.onNodeWithText(appName).assertIsDisplayed()

        contentReady = true
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.onNodeWithText(appName).assertDoesNotExist()
        composeRule.onNodeWithText("首页").assertIsDisplayed()
    }
}
