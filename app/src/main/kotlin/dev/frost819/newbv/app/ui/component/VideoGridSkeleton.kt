package dev.frost819.newbv.app.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme

/** 高光扫过一轮的时长（毫秒）。比卡片淡入略快，避免"慢吞吞地扫"。 */
private const val SHIMMER_DURATION_MS = 1100

/** 相邻占位块之间的相位差，让高光沿网格斜向流动而不是整片同时闪。 */
private const val SHIMMER_PHASE_STEP = 0.07f

/**
 * 视频网格骨架屏。
 *
 * 首屏加载时以与 [dev.frost819.newbv.app.ui.component.videocard.SmallVideoCard]
 * 相同的网格结构（封面 16:9 + 标题两行 + UP 主行）占位，替代居中的「加载中…」。
 * 相比旋转进度条，骨架屏提前把版式告诉用户，数据到达后不会出现整屏跳变。
 *
 * 占位块的底色取主题的 `surfaceVariant`，高光是 `onSurface` 的低透明度渐变，
 * 深浅主题下都能保持可见但不刺眼；相邻块带相位差，扫光沿网格斜向流动。
 *
 * @param modifier 修饰符。
 * @param columns 列数，需与真实网格一致（视频网格为 [VIDEO_GRID_COLUMNS] 列）。
 * @param rows 占位行数，默认 3 行；第三行会被容器裁切，接近真实列表的观感。
 * @param contentPadding 网格内边距，需与真实网格一致。
 * @param horizontalSpacing 列间距。
 * @param verticalSpacing 行间距。
 */
@Composable
fun VideoGridSkeleton(
    modifier: Modifier = Modifier,
    columns: Int = VIDEO_GRID_COLUMNS,
    rows: Int = 3,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    horizontalSpacing: Dp = 24.dp,
    verticalSpacing: Dp = 12.dp,
) {
    // 整屏共用一个无限动画：每个占位块各自建一个 transition 会在低性能
    // 电视盒子上放大每帧的动画开销。
    val transition = rememberInfiniteTransition(label = "video-grid-skeleton")
    val shimmerProgress =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation =
                        tween(durationMillis = SHIMMER_DURATION_MS, easing = LinearEasing),
                ),
            label = "video-grid-skeleton-shimmer",
        )
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().testTag(videoSkeletonRowTag(row)),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            ) {
                repeat(columns) { column ->
                    SkeletonVideoCard(
                        modifier = Modifier.weight(1f).testTag(videoSkeletonCellTag(row, column)),
                        highlight = highlight,
                        shimmerProgress = shimmerProgress,
                        phase = (row * columns + column) * SHIMMER_PHASE_STEP,
                    )
                }
            }
        }
    }
}

internal fun videoSkeletonRowTag(row: Int): String = "video-grid-skeleton-row-$row"

internal fun videoSkeletonCellTag(
    row: Int,
    column: Int,
): String = "video-grid-skeleton-cell-$row-$column"

/**
 * 单个视频卡片的骨架占位。
 *
 * 结构与真实卡片对齐：16:9 封面 + 标题两行 + UP 主/时间行，保证骨架与内容高度接近。
 */
@Composable
private fun SkeletonVideoCard(
    modifier: Modifier = Modifier,
    highlight: Color,
    shimmerProgress: State<Float>,
    phase: Float,
) {
    val base = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = modifier) {
        SkeletonBlock(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f),
            shape = MaterialTheme.shapes.large,
            base = base,
            highlight = highlight,
            shimmerProgress = shimmerProgress,
            phase = phase,
        )
        Spacer(modifier = Modifier.height(10.dp))
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth(0.92f).height(14.dp),
            shape = MaterialTheme.shapes.small,
            base = base,
            highlight = highlight,
            shimmerProgress = shimmerProgress,
            phase = phase,
        )
        Spacer(modifier = Modifier.height(6.dp))
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth(0.55f).height(14.dp),
            shape = MaterialTheme.shapes.small,
            base = base,
            highlight = highlight,
            shimmerProgress = shimmerProgress,
            phase = phase,
        )
        Spacer(modifier = Modifier.height(10.dp))
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth(0.32f).height(12.dp),
            shape = MaterialTheme.shapes.small,
            base = base,
            highlight = highlight,
            shimmerProgress = shimmerProgress,
            phase = phase,
        )
    }
}

/** 单个骨架块：纯色底 + 扫过的高光。 */
@Composable
private fun SkeletonBlock(
    modifier: Modifier,
    shape: Shape,
    base: Color,
    highlight: Color,
    shimmerProgress: State<Float>,
    phase: Float,
) {
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(base)
                .shimmer(highlight = highlight, progress = shimmerProgress, phase = phase),
    )
}

/**
 * 在自身范围内绘制一条横向扫过的高光。
 *
 * 渐变按尺寸缓存，进度在绘制阶段读取，每帧只移动光带，不重新创建渐变；
 * [phase] 用于让相邻块错开相位。
 */
private fun Modifier.shimmer(
    highlight: Color,
    progress: State<Float>,
    phase: Float,
): Modifier =
    drawWithCache {
        val band = size.width * 0.75f
        val bandSize = Size(band, size.height)
        val brush =
            Brush.linearGradient(
                colors = listOf(Color.Transparent, highlight, Color.Transparent),
                start = Offset.Zero,
                end = Offset(band, 0f),
            )
        onDrawBehind {
            val current = (progress.value + phase) % 1f
            translate(left = -band + current * (size.width + band)) {
                drawRect(brush, size = bandSize)
            }
        }
    }

@Preview(showBackground = true)
@Composable
private fun VideoGridSkeletonPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        VideoGridSkeleton()
    }
}
