package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.VIDEO_GRID_COLUMNS
import kotlinx.coroutines.channels.Channel

/** 按卡片序号串行移焦，连按期间保留目标列，不对尚在滚动的屏幕坐标再次寻焦。 */
internal class HomeFeedFocusNavigation(
    private val state: LazyGridState,
    private val focusSaver: FocusSaver,
    private val keyPrefix: String,
) {
    var itemCount: Int = 0
    private var focusedIndex: Int? = null
    private var pendingIndex: Int? = null
    private val requests = Channel<Int>(Channel.CONFLATED)

    val modifier: Modifier =
        Modifier.onKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
            val direction =
                when (event.key) {
                    Key.DirectionDown -> 1
                    Key.DirectionUp -> -1
                    else -> return@onKeyEvent false
                }
            val current = pendingIndex ?: focusedIndex ?: return@onKeyEvent false
            val target = current + direction * VIDEO_GRID_COLUMNS
            if (target !in 0 until itemCount) return@onKeyEvent pendingIndex != null
            pendingIndex = target
            requests.trySend(target).isSuccess
        }

    fun itemModifier(index: Int): Modifier =
        Modifier.onFocusChanged { focus ->
            if (focus.isFocused) {
                focusedIndex = index
            } else if (focusedIndex == index) {
                focusedIndex = null
            }
        }

    suspend fun processRequests() {
        try {
            for (index in requests) {
                if (index in 0 until itemCount) {
                    if (state.layoutInfo.visibleItemsInfo.none { it.index == index }) {
                        val layout = state.layoutInfo
                        val rowHeight =
                            layout.visibleItemsInfo
                                .firstOrNull { it.row >= 0 }
                                ?.size
                                ?.height ?: 0
                        val rowOffset =
                            ((layout.viewportSize.height - rowHeight) / 2 - layout.beforeContentPadding)
                                .coerceAtLeast(0)
                        state.scrollToItem(index, scrollOffset = -rowOffset)
                        withFrameNanos { }
                    }
                    focusSaver.focusRequesterFor("$keyPrefix$index").requestFocus()
                }
                if (pendingIndex == index) pendingIndex = null
            }
        } finally {
            pendingIndex = null
            focusedIndex = null
            var queued = requests.tryReceive()
            while (queued.isSuccess) {
                queued = requests.tryReceive()
            }
        }
    }
}

/** 当前栏目独享移焦队列；隐藏或离开页面时取消未完成的滚动和移焦。 */
@Composable
internal fun rememberHomeFeedFocusNavigation(
    state: LazyGridState,
    focusSaver: FocusSaver,
    keyPrefix: String,
    itemCount: Int,
    active: Boolean,
): HomeFeedFocusNavigation {
    val navigation = remember(state, focusSaver, keyPrefix) { HomeFeedFocusNavigation(state, focusSaver, keyPrefix) }
    SideEffect { navigation.itemCount = itemCount }
    LaunchedEffect(navigation, active) {
        if (active) navigation.processRequests()
    }
    return navigation
}
