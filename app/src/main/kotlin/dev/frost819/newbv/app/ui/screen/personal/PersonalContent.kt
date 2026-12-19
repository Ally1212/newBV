package dev.frost819.newbv.app.ui.screen.personal

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.PersonalTabItem
import dev.frost819.newbv.app.ui.component.TopNav
import dev.frost819.newbv.app.ui.component.horizontalPush
import dev.frost819.newbv.app.viewmodel.personal.PersonalViewModel
import dev.frost819.newbv.data.datastore.PersonalTopNavItem
import dev.frost819.newbv.data.datastore.Prefs
import androidx.compose.material3.Scaffold as Material3Scaffold

/**
 * 个人页内容（TopNav + 4 个子 Tab）。
 *
 * 顶部 Tab 按首选项排序，Tab 切换使用 [AnimatedContent] 做横向整幅推屏
 * （与首页子 Tab 同一套 [horizontalPush]，不再用会漏出背景色的交叉淡化）。
 * 菜单键刷新当前 Tab 数据。
 *
 * 四个子 Tab 的网格滚动状态在本层持有，切 Tab 回来不会跳回顶部。
 *
 * @param navFocusRequester 顶部 Tab 的焦点请求器（由 MainScreen 传入）。
 * @param navController 导航控制器（跳转详情页等）。
 * @param focusSaver 焦点恢复器（由 MainScreen 共享传入）。
 * @param viewModel 个人页 ViewModel。
 */
@Composable
fun PersonalContent(
    navFocusRequester: FocusRequester,
    navController: NavController,
    focusSaver: FocusSaver,
    viewModel: PersonalViewModel = hiltViewModel(),
) {
    val firstTab = remember { Prefs.firstPersonalTopNavItem }
    var selectedTab by rememberSaveable { mutableStateOf(firstTab) }
    var focusOnContent by remember { mutableStateOf(false) }

    // 上提到这里：AnimatedContent 切换会销毁子树，留在子页里的滚动状态会随之丢失。
    val toViewGridState = rememberLazyGridState()
    val historyGridState = rememberLazyGridState()
    val favoriteGridState = rememberLazyGridState()
    val followingGridState = rememberLazyGridState()

    val reorderedItems =
        remember {
            val allItems = PersonalTopNavItem.entries
            val startIndex = allItems.indexOf(firstTab)
            if (startIndex == -1) {
                allItems.map { PersonalTabItem(it) }
            } else {
                (allItems.drop(startIndex) + allItems.take(startIndex)).map { PersonalTabItem(it) }
            }
        }

    Material3Scaffold(
        topBar = {
            TopNav(
                modifier = Modifier.focusRequester(navFocusRequester),
                items = reorderedItems,
                selectedIndex = reorderedItems.indexOf(PersonalTabItem(selectedTab)),
                isLargePadding = !focusOnContent,
                onSelectedChanged = { nav ->
                    selectedTab = (nav as PersonalTabItem).item
                },
                onClick = { nav ->
                    val tab = (nav as PersonalTabItem).item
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
                    .onFocusChanged { focusOnContent = it.hasFocus }
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Menu && event.type == KeyEventType.KeyUp) {
                            viewModel.refresh(selectedTab)
                            navFocusRequester.requestFocus()
                            return@onPreviewKeyEvent true
                        }
                        false
                    },
        ) {
            AnimatedContent(
                targetState = selectedTab,
                label = "personal-animated-content",
                transitionSpec = {
                    val forward =
                        reorderedItems.indexOf(PersonalTabItem(targetState)) >
                            reorderedItems.indexOf(PersonalTabItem(initialState))
                    horizontalPush(forward = forward)
                },
            ) { screen ->
                when (screen) {
                    PersonalTopNavItem.ToView ->
                        ToViewScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = toViewGridState,
                        )
                    PersonalTopNavItem.History ->
                        HistoryScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = historyGridState,
                        )
                    PersonalTopNavItem.Favorite ->
                        FavoriteScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = favoriteGridState,
                        )
                    PersonalTopNavItem.FollowingSeason ->
                        FollowingSeasonScreen(
                            viewModel = viewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            gridState = followingGridState,
                        )
                }
            }
        }
    }
}
