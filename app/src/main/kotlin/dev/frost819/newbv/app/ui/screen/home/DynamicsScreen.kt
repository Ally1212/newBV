package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.app.ui.component.SignInPrompt
import dev.frost819.newbv.app.ui.component.TvLazyVerticalGrid
import dev.frost819.newbv.app.ui.component.VIDEO_GRID_COLUMNS
import dev.frost819.newbv.app.ui.component.VideoGridSkeleton
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.videocard.SmallVideoCard
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.component.videocard.smallVideoCardFocusViewportPadding
import dev.frost819.newbv.app.ui.navigation.LoginRoute
import dev.frost819.newbv.app.ui.navigation.UserSpaceRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.ui.navigation.withSignedInAccount
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.common.CollectWatchLaterEffects
import dev.frost819.newbv.app.viewmodel.common.WatchLaterViewModel
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel

/**
 * 动态视频列表页。
 *
 * 需要登录，未登录时显示"请先登录"提示。
 * 三列网格，接近底部时加载下一页。
 *
 * 首屏无数据且未出错时显示 [VideoGridSkeleton]，数据到达后网格淡入。
 *
 * @param gridState 网格滚动状态（由 HomeContent 持有，切 Tab 后仍保留位置）。
 * @param active 只有当前栏目响应分页和操作反馈。
 */
@Composable
fun DynamicsScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    navController: NavController,
    focusSaver: FocusSaver,
    gridState: LazyGridState = rememberLazyGridState(),
    active: Boolean = true,
) {
    val state by viewModel.uiState.collectAsState()

    if (!state.isLogin) {
        SignInPrompt(
            title = "登录后查看动态",
            description = "关注的 UP 主发布新视频后，会显示在这里。",
            modifier = modifier.fillMaxSize(),
            buttonModifier = Modifier.focusSaverItem(focusSaver, "dynamics_sign_in"),
            onSignIn = { navController.navigate(LoginRoute) },
        )
        return
    }
    val focusNavigation =
        rememberHomeFeedFocusNavigation(gridState, focusSaver, "dynamics_", state.dynamicItems.size, active)

    val watchLaterViewModel: WatchLaterViewModel = hiltViewModel()

    if (active) CollectWatchLaterEffects(watchLaterViewModel)

    LoadMoreNearHomeFeedEnd(
        gridState = gridState,
        itemCount = state.dynamicItems.size,
        enabled = active && state.dynamicHasMore && !state.dynamicLoading && !state.dynamicError,
    ) {
        viewModel.loadDynamic()
    }

    // 骨架屏期间网格不参与组合，原先靠「footer item 进入可见区域」触发的首次
    // 加载不再生效，这里显式补一次；已加载过则直接跳过，避免切回时多拉一页。
    LaunchedEffect(Unit) {
        if (state.dynamicItems.isEmpty() && !state.dynamicLoading && !state.dynamicError) {
            viewModel.loadDynamic()
        }
    }

    // 首屏加载用骨架屏替代整屏「加载中…」，出错时仍交给网格内的 footer 显示重试。
    if (state.dynamicItems.isEmpty() && !state.dynamicError && state.dynamicHasMore) {
        VideoGridSkeleton(
            modifier = modifier,
            columns = VIDEO_GRID_COLUMNS,
            contentPadding = PaddingValues(24.dp),
        )
        return
    }

    TvLazyVerticalGrid(
        modifier = modifier.then(focusNavigation.modifier),
        state = gridState,
        columns = GridCells.Fixed(VIDEO_GRID_COLUMNS),
        contentPadding = PaddingValues(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        pivotFraction = null,
        focusViewportPadding = smallVideoCardFocusViewportPadding(),
        shortFocusScroll = true,
    ) {
        itemsIndexed(
            items = state.dynamicItems,
            key = { _, item -> item.aid },
            contentType = { _, _ -> "video" },
        ) { index, item ->
            val cardData =
                remember(item) {
                    VideoCardData(
                        avid = item.aid,
                        bvid = item.bvid ?: "",
                        cid = item.cid,
                        epid = item.epid,
                        title = item.title,
                        cover = item.cover,
                        playString = item.play.takeIf { it != -1 }.toWanString(),
                        danmakuString = item.danmaku.takeIf { it != -1 }.toWanString(),
                        timeString = (item.duration * 1000L).formatHourMinSec(),
                        upName = item.author,
                        upMid = item.authorMid,
                        pubTime = item.pubTime,
                    )
                }
            SmallVideoCard(
                modifier =
                    Modifier
                        .focusSaverItem(focusSaver, "dynamics_$index")
                        .then(focusNavigation.itemModifier(index)),
                data = cardData,
                onClick = {
                    navController.navigateFromVideoCard(cardData)
                },
                onGoToDetailPage = {
                    navController.navigateFromVideoCard(cardData, forceDetail = true)
                },
                onGoToUpPage = {
                    navController.navigate(UserSpaceRoute(mid = item.authorMid, name = item.author))
                },
                onAddWatchLater = {
                    navController.withSignedInAccount {
                        watchLaterViewModel.addToView(
                            aid = item.aid,
                        )
                    }
                },
            )
        }

        item(contentType = "footer", span = { GridItemSpan(maxLineSpan) }) {
            ListFooterTip(
                isLoading = state.dynamicLoading,
                isError = state.dynamicError,
                hasMore = state.dynamicHasMore,
                itemsIsEmpty = state.dynamicItems.isEmpty(),
                emptyTitle = "关注的 UP 主暂无视频动态",
                onRetry = { viewModel.loadDynamic() },
            )
        }
    }
}
