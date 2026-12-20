package dev.frost819.newbv.app.ui.component

import android.os.SystemClock
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 封装了 TV 焦点定轴逻辑的 [LazyVerticalGrid]。
 *
 * TV 端 D-Pad 导航时，聚焦的 item 会自动滚动到屏幕上方 [pivotFraction] 比例处，
 * 避免焦点被顶部/底部遮挡。默认 0.3f（屏幕上方 30%），符合 TV 端习惯。
 *
 * @param pivotFraction 焦点 item 在屏幕上的停留位置比例 (0.0 - 1.0)。传 null 时仅滚动到焦点可见。
 * @param focusViewportPadding 最小滚动模式下为焦点前后的候选项预留的空间。
 * @param shortFocusScroll 单按时使用短动画，连按方向键时直接滚到焦点行。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvLazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(0.dp),
    pivotFraction: Float? = 0.3f,
    focusViewportPadding: Dp = 0.dp,
    shortFocusScroll: Boolean = false,
    content: LazyGridScope.() -> Unit,
) {
    val focusViewportPaddingPx = with(LocalDensity.current) { focusViewportPadding.toPx() }
    val bringIntoViewSpec =
        remember(pivotFraction, focusViewportPaddingPx) {
            object : BringIntoViewSpec {
                override fun calculateScrollDistance(
                    offset: Float,
                    size: Float,
                    containerSize: Float,
                ): Float =
                    if (pivotFraction == null) {
                        val availablePadding = (containerSize - size).coerceAtLeast(0f) / 2
                        val padding = focusViewportPaddingPx.coerceAtMost(availablePadding)
                        super.calculateScrollDistance(offset - padding, size + padding * 2, containerSize)
                    } else {
                        offset - containerSize * pivotFraction
                    }
            }
        }

    CompositionLocalProvider(
        LocalBringIntoViewSpec provides if (shortFocusScroll) ParentHandlesFocusScroll else bringIntoViewSpec,
    ) {
        LazyVerticalGrid(
            columns = columns,
            modifier =
                if (shortFocusScroll) {
                    modifier.then(GridFocusScrollElement(state, bringIntoViewSpec))
                } else {
                    modifier
                },
            state = state,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            horizontalArrangement = horizontalArrangement,
            content = content,
        )
    }
}

/** 短动画由网格外层接管，避免内置滚动与自定义滚动同时改变位置。 */
@OptIn(ExperimentalFoundationApi::class)
private object ParentHandlesFocusScroll : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float = 0f
}

@OptIn(ExperimentalFoundationApi::class)
private data class GridFocusScrollElement(
    val state: LazyGridState,
    val spec: BringIntoViewSpec,
) : ModifierNodeElement<GridFocusScrollNode>() {
    override fun create() = GridFocusScrollNode(state, spec)

    override fun update(node: GridFocusScrollNode) {
        node.state = state
        node.spec = spec
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "gridFocusScroll"
    }
}

@OptIn(ExperimentalFoundationApi::class)
private class GridFocusScrollNode(
    var state: LazyGridState,
    var spec: BringIntoViewSpec,
) : Modifier.Node(),
    BringIntoViewModifierNode,
    KeyInputModifierNode {
    private var lastVerticalPressAt = -REPEAT_PRESS_WINDOW_MILLIS
    private var scrollWithoutAnimationUntil = 0L

    override fun onPreKeyEvent(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyDown && (event.key == Key.DirectionUp || event.key == Key.DirectionDown)) {
            val pressedAt = SystemClock.uptimeMillis()
            if (pressedAt - lastVerticalPressAt < REPEAT_PRESS_WINDOW_MILLIS || event.nativeKeyEvent.repeatCount > 0) {
                scrollWithoutAnimationUntil = pressedAt + REPEAT_PRESS_WINDOW_MILLIS
            }
            lastVerticalPressAt = pressedAt
        }
        return false
    }

    override fun onKeyEvent(event: KeyEvent): Boolean = false

    override suspend fun bringIntoView(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?,
    ) {
        val bounds = boundsInGrid(childCoordinates, boundsProvider) ?: return
        val viewportHeight = requireLayoutCoordinates().size.height.toFloat()
        val distance = spec.calculateScrollDistance(bounds.top, bounds.height, viewportHeight)
        val canScroll = if (distance > 0f) state.canScrollForward else distance < 0f && state.canScrollBackward
        if (canScroll) {
            if (SystemClock.uptimeMillis() < scrollWithoutAnimationUntil) {
                state.scrollBy(distance)
            } else {
                state.animateScrollBy(distance, FocusScrollAnimation)
            }
        }
        bringIntoView { boundsInGrid(childCoordinates, boundsProvider) }
    }

    private fun boundsInGrid(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?,
    ): Rect? {
        if (!isAttached || !childCoordinates.isAttached) return null
        val bounds = boundsProvider() ?: return null
        return bounds.translate(requireLayoutCoordinates().localPositionOf(childCoordinates, Offset.Zero))
    }
}

private const val REPEAT_PRESS_WINDOW_MILLIS = 350L
private val FocusScrollAnimation = tween<Float>(durationMillis = 96)
