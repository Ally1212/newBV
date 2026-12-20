package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Tab
import androidx.tv.material3.TabColors
import androidx.tv.material3.TabDefaults
import androidx.tv.material3.TabRow
import androidx.tv.material3.TabRowScope
import androidx.tv.material3.Text
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 顶部导航 Tab 栏。
 *
 * TV Material3 [TabRow] 封装，支持 D-Pad 焦点导航。
 * Tab 切换时触发 [onSelectedChanged]，点击同一 Tab 触发 [onClick]（用于刷新）。
 *
 * @param items Tab 项列表（已按首选项排序）。
 * @param selectedIndex 当前选中的 Tab 索引（由外部控制，用于导航返回后恢复）。
 * @param onSelectedChanged Tab 焦点切换回调。
 * @param onClick Tab 点击回调。
 */
@Composable
fun TopNav(
    modifier: Modifier = Modifier,
    items: List<TopNavItem>,
    selectedIndex: Int = 0,
    onSelectedChanged: (TopNavItem) -> Unit = {},
    onClick: (TopNavItem) -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }

    var selectedTabIndex by remember { mutableIntStateOf(selectedIndex) }

    LaunchedEffect(selectedIndex) {
        selectedTabIndex = selectedIndex
    }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(12.dp, 8.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        val colorScheme = MaterialTheme.colorScheme
        val selectionColors = navigationSelectionColors(colorScheme.surface)
        // 文字颜色与胶囊底色成对取值，保证亮暗主题都有足够对比度。
        val tabColors =
            TabDefaults.pillIndicatorTabColors(
                contentColor = colorScheme.onSurfaceVariant,
                inactiveContentColor = colorScheme.onSurfaceVariant,
                selectedContentColor = selectionColors.content,
                focusedContentColor = selectionColors.focusedContent,
                focusedSelectedContentColor = selectionColors.focusedContent,
                disabledContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                disabledInactiveContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                disabledSelectedContentColor = selectionColors.content.copy(alpha = 0.38f),
            )
        TabRow(
            modifier =
                Modifier
                    .focusRestorer(focusRequester),
            selectedTabIndex = selectedTabIndex,
            separator = { Spacer(modifier = Modifier.width(12.dp)) },
            indicator = { _, _ -> },
        ) {
            items.forEachIndexed { index, tab ->
                NavItemTab(
                    modifier = if (index == 0) Modifier.focusRequester(focusRequester) else Modifier,
                    topNavItem = tab,
                    selected = index == selectedTabIndex,
                    onFocus = {
                        selectedTabIndex = index
                        onSelectedChanged(tab)
                    },
                    onClick = { onClick(tab) },
                    colors = tabColors,
                    selectionColors = selectionColors,
                )
            }
        }
    }
}

internal data class NavigationSelectionColors(
    val focusedBackground: Color,
    val focusedContent: Color,
    val background: Color,
    val content: Color,
)

private val DarkTabSelection =
    NavigationSelectionColors(
        focusedBackground = Color(0xFFADC8F8),
        focusedContent = Color(0xFF13294B),
        background = Color(0xFF253550),
        content = Color(0xFFDCE8FC),
    )

private val LightTabSelection =
    NavigationSelectionColors(
        focusedBackground = Color(0xFF35588F),
        focusedContent = Color(0xFFF7FAFF),
        background = Color(0xFFE6EEFB),
        content = Color(0xFF233B62),
    )

internal fun navigationSelectionColors(surface: Color): NavigationSelectionColors =
    if (surface.luminance() < 0.5f) DarkTabSelection else LightTabSelection

@Composable
private fun TabRowScope.NavItemTab(
    modifier: Modifier = Modifier,
    topNavItem: TopNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    onFocus: () -> Unit,
    colors: TabColors,
    selectionColors: NavigationSelectionColors,
) {
    var focused by remember { mutableStateOf(false) }
    Tab(
        modifier =
            modifier
                .padding(horizontal = 8.dp)
                .onFocusChanged { focused = it.isFocused }
                .touchClickable(onClick = onClick),
        selected = selected,
        onFocus = onFocus,
        onClick = onClick,
        colors = colors,
    ) {
        // 用固定最小高度的 Box 居中文字：直接对 Text 设 height 会把字形顶对齐，
        // 字体行高与剩余空间不等时文字就偏上，不同字体/字号下表现不一致。
        Box(
            modifier =
                Modifier
                    .heightIn(min = 32.dp)
                    .focusMagnification(focused)
                    .background(
                        color =
                            when {
                                focused -> selectionColors.focusedBackground
                                selected -> selectionColors.background
                                else -> Color.Transparent
                            },
                        shape = CircleShape,
                    ).padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = topNavItem.displayName,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/**
 * 顶部导航项接口。
 */
interface TopNavItem {
    val displayName: String
}

private data class DummyTopNavItem(
    override val displayName: String,
) : TopNavItem

@Preview(showBackground = true)
@Composable
private fun TopNavPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        TopNav(
            items =
                listOf(
                    DummyTopNavItem("推荐"),
                    DummyTopNavItem("热门"),
                    DummyTopNavItem("动态"),
                ),
        )
    }
}
