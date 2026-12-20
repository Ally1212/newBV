package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.HomeTabItem
import dev.frost819.newbv.app.ui.component.TopNav
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.app.viewmodel.home.hasInitialContent
import dev.frost819.newbv.core.interaction.InputMethod
import dev.frost819.newbv.core.interaction.currentInputMethod
import dev.frost819.newbv.data.datastore.HomeTopNavItem
import dev.frost819.newbv.data.datastore.Prefs
import kotlinx.coroutines.flow.first
import androidx.compose.material3.Scaffold as Material3Scaffold

/**
 * 首页内容（TopNav + 3 个子 Tab）。
 *
 * 顶部 Tab 按首选项排序，每次只渲染当前栏目的网格。
 * 菜单键刷新当前 Tab 数据。
 *
 * @param navFocusRequester 顶部 Tab 的焦点请求器（由 MainScreen 传入）。
 * @param navController 导航控制器（跳转详情页等）。
 * @param focusSaver 焦点恢复器（由 MainScreen 共享传入）。
 * @param onContentReady 当前栏首批内容、空状态或错误提示可显示时通知启动页。
 */
@Composable
fun HomeContent(
    navFocusRequester: FocusRequester,
    navController: NavController,
    focusSaver: FocusSaver,
    viewModel: HomeViewModel = hiltViewModel(),
    onContentReady: () -> Unit = {},
) {
    val firstTab = remember { Prefs.firstHomeTopNavItem }
    var selectedTab by rememberSaveable { mutableStateOf(firstTab) }
    var previousTab by remember { mutableStateOf(selectedTab) }
    val prefetchEnabled = currentInputMethod() == InputMethod.DPad

    LaunchedEffect(viewModel, selectedTab) {
        val tab = selectedTab
        viewModel.loadIfNeeded(tab)
        viewModel.uiState.first { it.hasInitialContent(tab) }
        withFrameNanos { }
        onContentReady()
    }

    // 三个子 Tab 的网格滚动状态上提到这里：切换时会销毁子树，
    // 留在子页里的 rememberLazyGridState 会随之丢失，回来时列表跳回顶部。
    val recommendGridState = rememberHomeFeedGridState(selectedTab == HomeTopNavItem.Recommend, prefetchEnabled)
    val popularGridState = rememberHomeFeedGridState(selectedTab == HomeTopNavItem.Popular, prefetchEnabled)
    val dynamicsGridState = rememberHomeFeedGridState(selectedTab == HomeTopNavItem.Dynamics, prefetchEnabled)

    val reorderedItems =
        remember {
            val allItems = HomeTopNavItem.entries
            val startIndex = allItems.indexOf(firstTab)
            if (startIndex == -1) {
                allItems.map { HomeTabItem(it) }
            } else {
                (allItems.drop(startIndex) + allItems.take(startIndex)).map { HomeTabItem(it) }
            }
        }

    Material3Scaffold(
        topBar = {
            TopNav(
                modifier = Modifier.focusRequester(navFocusRequester),
                items = reorderedItems,
                selectedIndex = reorderedItems.indexOf(HomeTabItem(selectedTab)),
                onSelectedChanged = { nav ->
                    val tab = (nav as HomeTabItem).item
                    if (selectedTab != tab) {
                        previousTab = selectedTab
                        selectedTab = tab
                    }
                },
                onClick = { nav ->
                    val tab = (nav as HomeTabItem).item
                    viewModel.refresh(tab)
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .padding(innerPadding)
                    .clipToBounds()
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Menu && event.type == KeyEventType.KeyUp) {
                            viewModel.refresh(selectedTab)
                            navFocusRequester.requestFocus()
                            return@onPreviewKeyEvent true
                        }
                        false
                    },
        ) {
            HomeTabPages(selectedTab, previousTab) { tab, active ->
                when (tab) {
                    HomeTopNavItem.Recommend ->
                        RecommendScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = recommendGridState,
                            active = active,
                        )
                    HomeTopNavItem.Popular ->
                        PopularScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = popularGridState,
                            active = active,
                        )
                    HomeTopNavItem.Dynamics ->
                        DynamicsScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = dynamicsGridState,
                            active = active,
                        )
                }
            }
        }
    }
}

/** 只测量和放置当前网格。保留上次访问的网格，切回时复用可见卡片。 */
@Composable
internal fun HomeTabPages(
    selected: HomeTopNavItem,
    previous: HomeTopNavItem,
    content: @Composable (HomeTopNavItem, Boolean) -> Unit,
) {
    Layout(
        content = {
            listOf(selected, previous).distinct().forEach { tab ->
                key(tab) {
                    Box { content(tab, tab == selected) }
                }
            }
        },
    ) { pages, constraints ->
        val current = pages.first().measure(constraints)
        layout(current.width, current.height) { current.placeRelative(0, 0) }
    }
}
