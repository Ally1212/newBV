package dev.frost819.newbv.app.ui.screen.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusMagnification
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.navigationSelectionColors
import dev.frost819.newbv.core.focus.isDpadRight
import dev.frost819.newbv.core.focus.isKeyDown
import dev.frost819.newbv.data.datastore.LeftNaviItem

/** 左侧导航栏宽度。 */
private val NaviRailWidth = 118.dp

/** 单个导航项的可点击高度。 */
private val NaviEntryHeight = 60.dp

/** 焦点胶囊圆角。 */
private val NaviEntryShape = RoundedCornerShape(18.dp)

/** 导航项图标尺寸。 */
private val NaviIconSize = 24.dp

/**
 * 左侧导航项的展示顺序（从上到下）。
 *
 * 最后一项（[LeftNaviItem.Personal]）是账户入口；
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

internal fun visibleLeftNaviItems(
    showUgc: Boolean = false,
    showPgc: Boolean = false,
): List<LeftNaviItem> =
    LeftNaviDisplayOrder.filter { item ->
        when (item) {
            LeftNaviItem.UGC -> showUgc
            LeftNaviItem.PGC -> showPgc
            else -> true
        }
    }

/**
 * 左侧导航栏。
 *
 * 「个人」包含账户入口，设置排在主导航之后。
 *
 * 视觉约定（与卡片、顶部 Tab 保持一致）：
 * - **当前页面**：较淡的蓝色底与选中文字色。
 * - **焦点**：高对比蓝色底，图标与标签一起轻微放大。
 *
 * 图标和文字共用一个可聚焦入口。
 *
 * D-Pad 右键触发 [onFocusToContent] 将焦点移至内容区；若内容区入口当前不可聚焦
 * （如直播页滚动后入口 item 被懒列表回收），则回退到焦点系统的默认右向搜索，
 * 避免焦点卡在导航栏无法返回内容区（issue #287）。
 *
 * @param avatar 头像 URL。
 * @param selectedItem 当前选中的导航项。
 * @param items 当前可见的导航项，不含固定在末尾的设置。
 * @param onLeftNaviItemChanged 导航项切换回调。
 * @param onOpenSettings 打开设置回调。
 * @param onFocusToContent 聚焦内容区回调，返回是否成功。
 * @param focusSaver 焦点恢复器（由 MainScreen 共享传入）。
 */
@Composable
fun LeftNaviContent(
    modifier: Modifier = Modifier,
    avatar: String = "",
    selectedItem: LeftNaviItem?,
    onLeftNaviItemChanged: (LeftNaviItem) -> Unit,
    onOpenSettings: () -> Unit,
    onFocusToContent: () -> Boolean,
    focusSaver: FocusSaver,
    autoSelectOnFocus: Boolean = true,
    currentEntryFocusRequester: FocusRequester = remember { FocusRequester() },
    items: List<LeftNaviItem> = visibleLeftNaviItems(),
) {
    val focusManager = LocalFocusManager.current

    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .width(NaviRailWidth)
                .background(MaterialTheme.colorScheme.surface)
                .focusProperties {
                    onEnter = {
                        if (requestedFocusDirection == FocusDirection.Left) {
                            currentEntryFocusRequester.requestFocus()
                        }
                    }
                }.focusGroup()
                .padding(horizontal = 10.dp, vertical = 12.dp)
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
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEach { item ->
                key(item) {
                    val isCurrent = selectedItem == item
                    NaviEntry(
                        modifier = if (isCurrent) Modifier.focusRequester(currentEntryFocusRequester) else Modifier,
                        label = item.displayName,
                        isCurrent = isCurrent,
                        focusKey = "nav_${item.name}",
                        focusSaver = focusSaver,
                        onSelect = { onLeftNaviItemChanged(item) },
                        autoSelectOnFocus = autoSelectOnFocus,
                        leading = { tint ->
                            if (item == LeftNaviItem.Personal && avatar.isNotBlank()) {
                                AsyncImage(
                                    modifier = Modifier.size(NaviIconSize).clip(CircleShape),
                                    model = avatar,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                )
                            } else {
                                Icon(
                                    imageVector = item.displayIcon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(NaviIconSize),
                                )
                            }
                        },
                    )
                }
            }
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            )
            NaviEntry(
                modifier = if (selectedItem == null) Modifier.focusRequester(currentEntryFocusRequester) else Modifier,
                label = "设置",
                isCurrent = selectedItem == null,
                focusKey = "settings",
                focusSaver = focusSaver,
                onSelect = onOpenSettings,
                autoSelectOnFocus = autoSelectOnFocus,
                leading = { tint ->
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(NaviIconSize),
                    )
                },
            )
        }
    }
}

/**
 * 左侧导航栏的统一入口。
 *
 * 导航项、「个人」、设置共用本组件。
 *
 * @param isCurrent 是否为当前所在页面（头像与设置恒为 false）。
 * @param label 图标下方的入口名称。
 * @param focusKey 焦点恢复用的唯一 key。
 * @param focusSaver 焦点恢复器。
 * @param onSelect 焦点或触屏选择入口。
 * @param leading 图标区，参数为当前应使用的内容色。
 */
@Composable
private fun NaviEntry(
    label: String,
    isCurrent: Boolean,
    focusKey: String,
    focusSaver: FocusSaver,
    onSelect: () -> Unit,
    autoSelectOnFocus: Boolean,
    leading: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val selectionColors = navigationSelectionColors(colorScheme.surface)
    var hasFocus by remember { mutableStateOf(false) }

    val containerColor =
        when {
            hasFocus -> selectionColors.focusedBackground
            isCurrent -> selectionColors.background
            else -> Color.Transparent
        }
    val contentColor =
        when {
            hasFocus -> selectionColors.focusedContent
            isCurrent -> selectionColors.content
            else -> colorScheme.onSurfaceVariant
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = NaviEntryHeight)
                .focusSaverItem(focusSaver, focusKey)
                .onFocusChanged {
                    val gainedFocus = it.isFocused && !hasFocus
                    hasFocus = it.isFocused
                    if (gainedFocus && autoSelectOnFocus && !isCurrent) onSelect()
                }.semantics {
                    contentDescription = label
                    selected = isCurrent
                }.focusable()
                .clickable(interactionSource = null, indication = null, role = Role.Tab, onClick = onSelect)
                .focusMagnification(hasFocus)
                .background(containerColor, NaviEntryShape)
                .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        leading(contentColor)
        Text(
            text = label,
            modifier = Modifier.semantics { hideFromAccessibility() },
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
            avatar = "",
            selectedItem = LeftNaviItem.Home,
            onLeftNaviItemChanged = {},
            onOpenSettings = {},
            onFocusToContent = { true },
            focusSaver =
                dev.frost819.newbv.app.ui.component
                    .rememberFocusSaver(),
        )
    }
}
