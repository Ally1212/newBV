package dev.frost819.newbv.app.ui.component.livecard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.app.ui.screen.live.AreaMiniCard
import dev.frost819.newbv.biliapi.http.entity.live.LiveAreaParent
import dev.frost819.newbv.core.focus.TvFocus
import dev.frost819.newbv.core.theme.BVTheme
import dev.frost819.newbv.core.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证直播分区蓝底与直播封面的蓝色焦点边框。 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class LiveRoomCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun focusedAreaHasBlueFillNotJustAnOutline() {
        composeRule.setContent {
            BVTheme(themeMode = ThemeMode.Dark) {
                AreaMiniCard(area = LiveAreaParent(id = 1, name = "娱乐"), onClick = {})
            }
        }

        val card = composeRule.onNodeWithText("娱乐").requestFocus().assertIsFocused()
        val pixels = card.captureToImage().toPixelMap()
        assertThat(pixels[pixels.width / 8, pixels.height / 2].toArgb()).isEqualTo(TvFocus.Blue.toArgb())
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun focusedCoverHasBlueBorderInLightTheme() {
        composeRule.setContent {
            BVTheme(themeMode = ThemeMode.Light) {
                Box(Modifier.testTag("live-card").width(280.dp).padding(12.dp)) {
                    LiveRoomCard(
                        data =
                            LiveRoomCardData(
                                roomId = 1,
                                title = "测试直播",
                                uname = "测试主播",
                                uid = 1,
                                cover = "",
                                face = "",
                                areaV2Name = "测试分区",
                                areaV2ParentName = "测试父分区",
                                onlineString = "123",
                                watchedString = "123",
                            ),
                        onClick = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("测试分区").requestFocus().assertIsFocused()
        val pixels = composeRule.onNodeWithTag("live-card").captureToImage().toPixelMap()
        val bluePixels =
            (0 until pixels.height).sumOf { row ->
                (0 until pixels.width).count { column -> pixels[column, row].toArgb() == TvFocus.Blue.toArgb() }
            }
        assertThat(bluePixels).isAtLeast(pixels.width)
    }
}
