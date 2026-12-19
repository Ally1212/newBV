package dev.frost819.newbv.app.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * [VideoGridSkeleton] 的插桩测试。
 *
 * 骨架屏依赖无限动画与 aspectRatio 布局，组合出错时首屏加载会直接崩溃，
 * 这里确保它在真实 Compose 运行时下能正常组合并显示。
 */
@RunWith(AndroidJUnit4::class)
class VideoGridSkeletonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun composesAndIsDisplayed() {
        composeRule.setContent {
            dev.frost819.newbv.core.theme.BVTheme {
                VideoGridSkeleton(modifier = Modifier.testTag("skeleton"))
            }
        }

        composeRule.onNodeWithTag("skeleton").assertIsDisplayed()
    }
}
