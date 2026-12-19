package dev.frost819.newbv.app.ui.screen.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.core.focus.isDpadRight
import dev.frost819.newbv.core.focus.isKeyDown
import dev.frost819.newbv.data.datastore.LeftNaviItem

/** 左侧导航栏宽度。纯图标栏，图标与焦点胶囊都居中。 */
private val NaviRailWidth = 72.dp

/** 单个导航项的可点击高度（焦点胶囊 40dp，上下各留 4dp）。 */
private val NaviEntryHeight = 48.dp

/** 焦点胶囊边长。 */
private val NaviEntrySize = 40.dp

/** 焦点胶囊圆角。 */
private val NaviEntryShape = RoundedCornerShape(14.dp)

/** 导航项图标尺寸。 */
private val NaviIconSize = 24.dp

/**
 * 左侧导航项的展示顺序（从上到下）。
 *
 * 最后一项（[LeftNaviItem.Personal]）独立放在底部，与上面的主导航用分隔线隔开；
 * 设置入口不在本列表内，固定在最底部。
 *
 * **不要**通过调整 [LeftNaviItem] 枚举声明顺序来改顺序：枚举用 `ordinal` 持久化
 * （见 [dev.frost819.newbv.data.datastore.Prefs.homeLeftNavItem]），重排会让已保存的
 * 启动页指向错误的页面。展示顺序与持久化顺序必须解耦。
 */
val LeftNaviDisplayOrder: List<LeftNaviItem> =
    listOf(
        LeftNaviItem.Home,
        LeftNaviItem.Search,
        LeftNaviItem.UGC,
        LeftNaviItem.PGC,
        LeftNaviItem.Live,
        LeftNaviItem.Personal,
    )

/**
 * 左侧导航栏。
 *
 * 纯图标竖栏：顶部为用户入口（头像 / 登录图标），中部为导航项，底部为
 * 「个人」与「设置」。三类入口共用 [NaviEntry]，选中与焦点反馈只有一套实现。
 *
 * 视觉约定（与卡片、顶部 Tab 保持一致，**不做缩放**，避免焦点移动时图标跳动）：
 * - **当前页面**：品牌强调色（[MaterialTheme.colorScheme.secondary]）图标 + 14% 胶囊底；
 * - **焦点**：反色亮底 [MaterialTheme.colorScheme.inverseSurface] + 反色内容色，
 *   与详情页按钮、登录页的 focusInvertedColors 同一套语言；
 * - 颜色过渡 120ms。
 *
 * 纯图标没有文字可读，因此每个入口都用图标 [androidx.compose.ui.semantics.contentDescription]
 * 承载名称，触屏/无障碍读屏仍能识别。
 *
 * D-Pad 右键触发 [onFocusToContent] 将焦点移至内容区；若内容区入口当前不可聚焦
 * （如直播页滚动后入口 item 被懒列表回收），则回退到焦点系统的默认右向搜索，
 * 避免焦点卡在导航栏无法返回内容区（issue #287）。
 *
 * @param isLogin 是否已登录。
 * @param avatar 头像 URL。
 * @param selectedItem 当前选中的导航项。
 * @param onLeftNaviItemChanged 导航项切换回调。
 * @param onOpenSettings 打开设置回调。
 * @param onShowUserPanel 显示用户面板回调。
 * @param onFocusToContent 聚焦内容区回调，返回是否成功。
 * @param onLogin 登录回调。
 * @param focusSaver 焦点恢复器（由 MainScreen 共享传入）。
 */
@Composable
fun LeftNaviContent(
    modifier: Modifier = Modifier,
    isLogin: Boolean = false,
    avatar: String = "",
    selectedItem: LeftNaviItem,
    onLeftNaviItemChanged: (LeftNaviItem) -> Unit,
    onOpenSettings: () -> Unit,
    onShowUserPanel: () -> Unit,
    onFocusToContent: () -> Boolean,
    onLogin: () -> Unit,
    focusSaver: FocusSaver,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .width(NaviRailWidth)
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 16.dp)
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.isDpadRight() && keyEvent.isKeyDown()) {
                        // 入口成功聚焦则消费事件；否则（入口被回收）回退到默认右向搜索，
                        // 让焦点进入内容区最近的可聚焦元素。
                        if (onFocusToContent() || focusManager.moveFocus(FocusDirection.Right)) {
                            return@onPreviewKeyEvent true
                        }
                    }
                    false
                },
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NaviEntry(
            isCurrent = false,
            focusKey = "user",
            focusSaver = focusSaver,
            onClick = {
                if (isLogin) {
                    onShowUserPanel()
                } else {
                    onLogin()
                }
            },
            leading = { tint ->
                if (isLogin) {
                    AsyncImage(
                        modifier = Modifier.size(26.dp).clip(CircleShape),
                        model = avatar,
                        contentDescription = "我的",
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "登录",
                        tint = tint,
                        modifier = Modifier.size(NaviIconSize),
                    )
                }
            },
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LeftNaviDisplayOrder.dropLast(1).forEach { item ->
                NaviEntry(
                    isCurrent = item == selectedItem,
                    focusKey = "nav_${item.name}",
                    focusSaver = focusSaver,
                    onClick = { onLeftNaviItemChanged(item) },
                    leading = { tint ->
                        Icon(
                            imageVector = item.displayIcon,
                            contentDescription = item.displayName,
                            tint = tint,
                            modifier = Modifier.size(NaviIconSize),
                        )
                    },
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        )

        val bottomItem = LeftNaviDisplayOrder.last()
        NaviEntry(
            isCurrent = selectedItem == bottomItem,
            focusKey = "nav_${bottomItem.name}",
            focusSaver = focusSaver,
            onClick = { onLeftNaviItemChanged(bottomItem) },
            leading = { tint ->
                Icon(
                    imageVector = bottomItem.displayIcon,
                    contentDescription = bottomItem.displayName,
                    tint = tint,
                    modifier = Modifier.size(NaviIconSize),
                )
            },
        )

        NaviEntry(
            isCurrent = false,
            focusKey = "settings",
            focusSaver = focusSaver,
            onClick = onOpenSettings,
            leading = { tint ->
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = tint,
                    modifier = Modifier.size(NaviIconSize),
                )
            },
        )
    }
}

/**
 * 左侧导航栏的统一入口（纯图标）。
 *
 * 头像、导航项、「个人」、设置共用本组件，保证选中与焦点反馈只有一套实现。
 *
 * @param isCurrent 是否为当前所在页面（头像与设置恒为 false）。
 * @param focusKey 焦点恢复用的唯一 key。
 * @param focusSaver 焦点恢复器。
 * @param onClick 点击回调（D-Pad 确认键与触屏点击都走这里）。
 * @param leading 图标区，参数为当前应使用的内容色（随选中/焦点动画变化）。
 */
@Composable
private fun NaviEntry(
    isCurrent: Boolean,
    focusKey: String,
    focusSaver: FocusSaver,
    onClick: () -> Unit,
    leading: @Composable (Color) -> Unit,
) {
    val accent = MaterialTheme.colorScheme.secondary
    val focusedContainer = MaterialTheme.colorScheme.inverseSurface
    val focusedContent = MaterialTheme.colorScheme.inverseOnSurface
    var hasFocus by remember { mutableStateOf(false) }

    val containerColor by
        animateColorAsState(
            targetValue =
                when {
                    hasFocus -> focusedContainer
                    isCurrent -> accent.copy(alpha = 0.14f)
                    else -> Color.Transparent
                },
            animationSpec = tween(durationMillis = 120, easing = LinearOutSlowInEasing),
            label = "navi-entry-container",
        )
    val contentColor by
        animateColorAsState(
            targetValue =
                when {
                    hasFocus -> focusedContent
                    isCurrent -> accent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            animationSpec = tween(durationMillis = 120, easing = LinearOutSlowInEasing),
            label = "navi-entry-content",
        )

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(NaviEntryHeight)
                .focusSaverItem(focusSaver, focusKey)
                .onFocusChanged { hasFocus = it.hasFocus }
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(NaviEntrySize)
                    .clip(NaviEntryShape)
                    .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            leading(contentColor)
        }
    }
}

/** 左侧导航项的图标与显示名称扩展。 */
val LeftNaviItem.displayIcon: ImageVector
    get() =
        when (this) {
            LeftNaviItem.Search -> Icons.Default.Search
            LeftNaviItem.Personal -> Icons.Default.Person
            LeftNaviItem.Home -> Icons.Default.Home
            LeftNaviItem.UGC -> Icons.Default.OndemandVideo
            LeftNaviItem.PGC -> Icons.Default.Movie
            LeftNaviItem.Live -> Icons.Default.LiveTv
        }

/** 左侧导航项的显示名称扩展（设置页与无障碍描述使用）。 */
val LeftNaviItem.displayName: String
    get() =
        when (this) {
            LeftNaviItem.Search -> "搜索"
            LeftNaviItem.Personal -> "个人"
            LeftNaviItem.Home -> "主页"
            LeftNaviItem.UGC -> "分区"
            LeftNaviItem.PGC -> "影视"
            LeftNaviItem.Live -> "直播"
        }

@Preview(showBackground = true, heightDp = 1080)
@Composable
private fun LeftNaviContentPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        LeftNaviContent(
            isLogin = true,
            avatar = "",
            selectedItem = LeftNaviItem.Home,
            onLeftNaviItemChanged = {},
            onOpenSettings = {},
            onShowUserPanel = {},
            onFocusToContent = { true },
            onLogin = {},
            focusSaver =
                dev.frost819.newbv.app.ui.component
                    .rememberFocusSaver(),
        )
    }
}
