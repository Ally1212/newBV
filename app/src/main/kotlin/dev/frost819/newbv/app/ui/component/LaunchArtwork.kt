package dev.frost819.newbv.app.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.frost819.newbv.R

private const val LAUNCH_ENTRANCE_MILLIS = 340
private const val LAUNCH_FADE_MILLIS = 160
private const val LAUNCH_START_SCALE = 0.56f

/**
 * 系统启动画面消失后，首页继续加载时显示的开场动画。
 *
 * @param modifier 开场画面的尺寸和位置。
 * @param onContentMounted 首页导航可以开始组合时回调。
 * @param onFinished 开场淡出结束后移除覆盖层。
 */
@Composable
internal fun LaunchArtwork(
    modifier: Modifier = Modifier,
    contentReady: Boolean = true,
    onContentMounted: () -> Unit = {},
    onFinished: () -> Unit,
) {
    val background = colorResource(R.color.launch_screen_background)
    val entrance = remember { Animatable(0f) }
    val visibility = remember { Animatable(1f) }
    var entranceComplete by remember { mutableStateOf(false) }
    var finishStarted by remember { mutableStateOf(false) }
    val finish by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        repeat(2) { withFrameNanos {} }
        onContentMounted()
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = LAUNCH_ENTRANCE_MILLIS, easing = FastOutSlowInEasing),
        )
        entranceComplete = true
    }
    LaunchedEffect(entranceComplete, contentReady) {
        if (!entranceComplete || !contentReady || finishStarted) return@LaunchedEffect
        finishStarted = true
        repeat(2) { withFrameNanos {} }
        visibility.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = LAUNCH_FADE_MILLIS, easing = FastOutSlowInEasing),
        )
        finish()
    }

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .background(background)
                .drawWithCache {
                    val light =
                        Brush.radialGradient(
                            0f to Color(0xFF225285),
                            0.56f to Color(0xFF132D4C),
                            1f to background,
                            center = Offset(size.width / 2f, size.height * 0.43f),
                            radius = size.height * 0.74f,
                        )
                    onDrawBehind { drawRect(light) }
                },
        contentAlignment = Alignment.Center,
    ) {
        val mascotSize = minOf(maxHeight * 0.48f, maxWidth * 0.65f)
        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.launch_mascot),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier
                        .size(mascotSize)
                        .graphicsLayer {
                            val rise = FastOutSlowInEasing.transform(entrance.value)
                            alpha = visibility.value
                            scaleX = LAUNCH_START_SCALE + (1f - LAUNCH_START_SCALE) * rise
                            scaleY = scaleX
                            translationY = 8.dp.toPx() * (1f - rise)
                        },
            )
            Text(
                text = stringResource(R.string.app_name),
                color = Color(0xFFEDF4FF),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.75.sp,
                modifier =
                    Modifier.graphicsLayer {
                        val reveal = FastOutSlowInEasing.transform(((entrance.value - 0.28f) / 0.72f).coerceIn(0f, 1f))
                        alpha = visibility.value * reveal
                        translationY = mascotSize.toPx() * 0.58f + 8.dp.toPx() * (1f - reveal)
                    },
            )
        }
    }
}
