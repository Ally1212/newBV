package dev.frost819.newbv.app.ui.screen.personal

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.frost819.newbv.app.data.AccountUiState
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.PersonalTabItem
import dev.frost819.newbv.app.ui.component.SignInPrompt
import dev.frost819.newbv.app.ui.component.StateActionButton
import dev.frost819.newbv.app.ui.component.TopNav
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.horizontalPush
import dev.frost819.newbv.app.ui.navigation.LoginRoute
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
 * @param account 当前账户状态。
 */
@Composable
fun PersonalContent(
    navFocusRequester: FocusRequester,
    navController: NavController,
    focusSaver: FocusSaver,
    account: AccountUiState,
    onOpenAccount: () -> Unit,
) {
    if (!account.isLogin) {
        SignInPrompt(
            title = "登录 B 站账号",
            description = "在电视上继续观看，浏览收藏和追番。",
            modifier = Modifier.fillMaxSize(),
            buttonModifier = Modifier.focusRequester(navFocusRequester).focusSaverItem(focusSaver, "personal_sign_in"),
            onSignIn = { navController.navigate(LoginRoute) },
        )
        return
    }
    val viewModel: PersonalViewModel = hiltViewModel(key = "personal_${account.uid}")
    val firstTab = remember { Prefs.firstPersonalTopNavItem }
    var selectedTab by rememberSaveable { mutableStateOf(firstTab) }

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
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = account.username.ifBlank { "我的账号" },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    StateActionButton(
                        label = "账号管理",
                        icon = Icons.Default.AccountCircle,
                        onClick = onOpenAccount,
                        modifier = Modifier.focusSaverItem(focusSaver, "personal_account"),
                    )
                }
                TopNav(
                    modifier = Modifier.focusRequester(navFocusRequester),
                    items = reorderedItems,
                    selectedIndex = reorderedItems.indexOf(PersonalTabItem(selectedTab)),
                    onSelectedChanged = { nav ->
                        selectedTab = (nav as PersonalTabItem).item
                    },
                    onClick = { nav ->
                        val tab = (nav as PersonalTabItem).item
                        viewModel.refresh(tab)
                    },
                )
            }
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
