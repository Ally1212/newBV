package dev.frost819.newbv.app.ui.screen.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.MaterialTheme
import dev.frost819.newbv.app.ui.component.rememberDoublePressExit
import dev.frost819.newbv.app.ui.component.rememberFocusSaver
import dev.frost819.newbv.app.ui.component.user.UserPanel
import dev.frost819.newbv.app.ui.navigation.LogViewerRoute
import dev.frost819.newbv.app.ui.navigation.MediaCodecRoute
import dev.frost819.newbv.app.ui.navigation.navigateToVideoById
import dev.frost819.newbv.app.ui.screen.home.HomeContent
import dev.frost819.newbv.app.ui.screen.settings.SettingsScreen
import dev.frost819.newbv.app.viewmodel.user.UserViewModel
import dev.frost819.newbv.data.datastore.LeftNaviItem
import dev.frost819.newbv.data.datastore.Prefs

/**
 * 主页面框架。
 *
 * 左侧栏自动切换，右侧显示选中的页面。账户管理位于个人页。
 * 双击返回退出：首次返回显示 Toast，3 秒内再次返回退出 App。
 *
 * @param navController 导航控制器（跳转设置/登录等页面）。
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    userViewModel: UserViewModel = hiltViewModel(),
    onContentReady: () -> Unit = {},
) {
    val userUiState by userViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showUserPanel by remember { mutableStateOf(false) }
    val showUgc by Prefs.showUgcInSidebarFlow.collectAsState()
    val showPgc by Prefs.showPgcInSidebarFlow.collectAsState()
    val navigationItems = remember(showUgc, showPgc) { visibleLeftNaviItems(showUgc, showPgc) }
    var requestedDrawerItem by rememberSaveable { mutableStateOf<LeftNaviItem?>(Prefs.homeLeftNavItem) }
    val selectedDrawerItem = requestedDrawerItem?.let { it.takeIf(navigationItems::contains) ?: LeftNaviItem.Home }
    val pageStateHolder = rememberSaveableStateHolder()
    var focusInitialized by rememberSaveable { mutableStateOf(false) }

    val homeFocusRequester = remember { FocusRequester() }
    val railFocusRequester = remember { FocusRequester() }
    val focusSaver = rememberFocusSaver()

    // 仅"返回 MainScreen"时恢复焦点；首次进入不恢复，
    // 否则启动阶段系统自动聚焦左侧栏头像产生的 key 会把焦点抢回头像。
    if (focusInitialized) {
        focusSaver.RestoreFocus()
    }

    val handleBack =
        rememberDoublePressExit(
            onExit = { (context as? android.app.Activity)?.finish() },
            message = "再按一次退出",
        )

    // 返回 true 表示已把焦点移入内容区入口；返回 false 时由左侧栏回退到
    // 焦点系统的默认右向搜索（内容区入口被懒列表回收时，见 issue #287）。
    val onFocusToContent: () -> Boolean = {
        runCatching { homeFocusRequester.requestFocus() }.getOrDefault(false)
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        if (selectedDrawerItem != LeftNaviItem.Home) onContentReady()
        if (!focusInitialized) {
            focusInitialized = true
            // 冷启动时 Compose 会默认聚焦首个可聚焦元素（左侧栏头像），
            // 该焦点会被 FocusSaver 记录，导致 RestoreFocus 随后把焦点抢回头像。
            // 首次进入时先清除这个被污染的 key，再强制聚焦内容区。
            focusSaver.clearFocusedKey()
            onFocusToContent()
        }
    }

    BackHandler {
        handleBack()
    }

    Row(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LeftNaviContent(
            avatar = userUiState.avatar.takeIf { userUiState.isLogin }.orEmpty(),
            selectedItem = selectedDrawerItem,
            items = navigationItems,
            onLeftNaviItemChanged = { requestedDrawerItem = it },
            onOpenSettings = { requestedDrawerItem = null },
            onFocusToContent = onFocusToContent,
            focusSaver = focusSaver,
            autoSelectOnFocus = focusInitialized,
            currentEntryFocusRequester = railFocusRequester,
        )
        Box(modifier = Modifier.weight(1f).fillMaxSize().clipToBounds()) {
            pageStateHolder.SaveableStateProvider(selectedDrawerItem?.name ?: "settings") {
                when (selectedDrawerItem) {
                    LeftNaviItem.Home ->
                        HomeContent(
                            navFocusRequester = homeFocusRequester,
                            navController = navController,
                            focusSaver = focusSaver,
                            onContentReady = onContentReady,
                        )
                    LeftNaviItem.Search -> {
                        val searchInputViewModel: dev.frost819.newbv.app.viewmodel.search.SearchInputViewModel =
                            androidx.hilt.navigation.compose
                                .hiltViewModel()
                        dev.frost819.newbv.app.ui.screen.search.SearchInputContent(
                            viewModel = searchInputViewModel,
                            focusRequester = homeFocusRequester,
                            focusSaver = focusSaver,
                            railFocusRequester = railFocusRequester,
                            onSearch = { keyword ->
                                // 输入是 BV 号 / AV 号 / 视频链接时直接打开详情页，
                                // 其余情况走普通搜索
                                if (!navController.navigateToVideoById(keyword)) {
                                    searchInputViewModel.commitSearch(keyword) {
                                        navController.navigate(
                                            dev.frost819.newbv.app.ui.navigation
                                                .SearchResultRoute(keyword = keyword),
                                        )
                                    }
                                }
                            },
                        )
                    }
                    LeftNaviItem.Personal ->
                        dev.frost819.newbv.app.ui.screen.personal.PersonalContent(
                            navFocusRequester = homeFocusRequester,
                            navController = navController,
                            focusSaver = focusSaver,
                            account = userUiState,
                            onOpenAccount = { showUserPanel = true },
                        )
                    LeftNaviItem.UGC ->
                        dev.frost819.newbv.app.ui.screen.ugc.UgcContent(
                            navFocusRequester = homeFocusRequester,
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    LeftNaviItem.PGC ->
                        dev.frost819.newbv.app.ui.screen.pgc.PgcContent(
                            navFocusRequester = homeFocusRequester,
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    LeftNaviItem.Live ->
                        dev.frost819.newbv.app.ui.screen.live.LiveContent(
                            navFocusRequester = homeFocusRequester,
                            navController = navController,
                            focusSaver = focusSaver,
                            loggedIn = userUiState.isLogin,
                        )
                    null ->
                        SettingsScreen(
                            onNavigateToMediaCodec = { navController.navigate(MediaCodecRoute) },
                            onNavigateToLogViewer = { navController.navigate(LogViewerRoute) },
                            onBack = { railFocusRequester.requestFocus() },
                            entryFocusRequester = homeFocusRequester,
                            screenFocusSaver = focusSaver,
                        )
                }
            }

            if (showUserPanel) {
                val userPanelFocusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) {
                    runCatching { userPanelFocusRequester.requestFocus() }
                }
                BackHandler { showUserPanel = false }
                Dialog(
                    onDismissRequest = { showUserPanel = false },
                    properties =
                        DialogProperties(
                            usePlatformDefaultWidth = false,
                            dismissOnBackPress = true,
                        ),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f)),
                    ) {
                        UserPanel(
                            modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .width(400.dp)
                                    .padding(12.dp),
                            focusRequester = userPanelFocusRequester,
                            onHide = { showUserPanel = false },
                            onGoUserSwitch = {
                                showUserPanel = false
                                navController.navigate(dev.frost819.newbv.app.ui.navigation.UserSwitchRoute)
                            },
                            onGoFollowList = {
                                showUserPanel = false
                                val uid = userUiState.uid
                                if (uid != 0L) {
                                    navController.navigate(
                                        dev.frost819.newbv.app.ui.navigation
                                            .FollowRoute(mid = uid),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 占位内容（UGC/PGC/Live 等未实现的页面）。
 */
@Composable
private fun PlaceholderContent(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        androidx.tv.material3.Text(
            text = "$title (待实现)",
            style = androidx.tv.material3.MaterialTheme.typography.displaySmall,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceholderContentPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        PlaceholderContent(title = "分区")
    }
}
