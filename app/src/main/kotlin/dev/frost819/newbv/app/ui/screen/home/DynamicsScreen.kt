package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.app.ui.component.TvLazyVerticalGrid
import dev.frost819.newbv.app.ui.component.VIDEO_GRID_COLUMNS
import dev.frost819.newbv.app.ui.component.VideoGridSkeleton
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.videocard.SmallVideoCard
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.navigation.UserSpaceRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.common.CollectWatchLaterEffects
import dev.frost819.newbv.app.viewmodel.common.WatchLaterViewModel
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * 动态视频列表页。
 *
 * 需要登录，未登录时显示"请先登录"提示。
 * 4 列网格 + 无限滚动。
 *
 * 首屏无数据且未出错时显示 [VideoGridSkeleton]，数据到达后网格淡入。
 *
 * @param gridState 网格滚动状态（由 HomeContent 持有，切 Tab 后仍保留位置）。
 */
@Composable
fun DynamicsScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    navController: NavController,
    focusSaver: FocusSaver,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val state by viewModel.uiState.collectAsState()

    if (!state.isLogin) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "请先登录",
                style = androidx.tv.material3.MaterialTheme.typography.displaySmall,
                color = androidx.tv.material3.MaterialTheme.colorScheme.onSurface,
            )
        }
        return
    }

    val watchLaterViewModel: WatchLaterViewModel = hiltViewModel()

    CollectWatchLaterEffects(watchLaterViewModel)

    LaunchedEffect(gridState) {
        snapshotFlow {
            gridState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index
        }.distinctUntilChanged()
            .filter { index ->
                index != null && index >= state.dynamicItems.size - 20
            }.collect {
                viewModel.loadDynamic()
            }
    }

    // 骨架屏期间网格不参与组合，原先靠「footer item 进入可见区域」触发的首次
    // 加载不再生效，这里显式补一次；已加载过则直接跳过，避免切回时多拉一页。
    LaunchedEffect(Unit) {
        if (state.dynamicItems.isEmpty() && !state.dynamicLoading && !state.dynamicError) {
            viewModel.loadDynamic()
        }
    }

    // 首屏加载用骨架屏替代整屏「加载中…」，出错时仍交给网格内的 footer 显示重试。
    if (state.dynamicItems.isEmpty() && !state.dynamicError) {
        VideoGridSkeleton(
            modifier = modifier,
            columns = VIDEO_GRID_COLUMNS,
            contentPadding = PaddingValues(24.dp),
        )
        return
    }

    TvLazyVerticalGrid(
        modifier = modifier,
        state = gridState,
        columns = GridCells.Fixed(VIDEO_GRID_COLUMNS),
        contentPadding = PaddingValues(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(
            items = state.dynamicItems,
            key = { index, _ -> index },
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
                modifier = Modifier.focusSaverItem(focusSaver, "dynamics_$index"),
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
                onAddWatchLater = { watchLaterViewModel.addToView(aid = item.aid) },
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            ListFooterTip(
                isLoading = state.dynamicLoading,
                isError = state.dynamicError,
                hasMore = state.dynamicHasMore,
                itemsIsEmpty = state.dynamicItems.isEmpty(),
                onRetry = { viewModel.loadDynamic() },
            )
        }
    }
}
