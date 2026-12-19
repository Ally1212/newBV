package dev.frost819.newbv.app.ui.component

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset

/**
 * 整幅「推屏」过渡的默认时长（毫秒）。
 *
 * 与 [dev.frost819.newbv.core.theme] 动效约定一致：焦点/颜色 120ms、子 Tab 切换 200ms 级、
 * 主页整页切换 200ms 级、内容切换不用「交叉淡化」而用位移。
 */
private const val HORIZONTAL_PUSH_DURATION_MS = 220

/** 纵向推屏默认时长（毫秒）。 */
private const val VERTICAL_PUSH_DURATION_MS = 200

/**
 * 横向整幅推屏过渡（[androidx.compose.animation.AnimatedContent] 的 transitionSpec 用）。
 *
 * **为什么不用交叉淡化**：`fadeIn + fadeOut` 期间新旧两层同时半透明，叠在深色背景上
 * 会漏出底色。逐帧实测同一区域亮度会掉到稳定值的 83%，并拖到 0.5–1.0s 才稳定，
 * 看起来「发灰、发糊」。推屏让两层都保持不透明、同步平移，由容器 `clipToBounds()`
 * 裁切，全程不漏背景、不重影；调用方需给 AnimatedContent 的父容器加 clipToBounds。
 *
 * @param forward 是否向后翻页（true：新内容从右侧进入、旧内容向左离开）。
 * @param durationMillis 时长，默认 220ms。
 */
fun <S> AnimatedContentTransitionScope<S>.horizontalPush(
    forward: Boolean,
    durationMillis: Int = HORIZONTAL_PUSH_DURATION_MS,
): ContentTransform {
    val spec = tween<IntOffset>(durationMillis = durationMillis, easing = LinearOutSlowInEasing)
    return slideInHorizontally(animationSpec = spec) { if (forward) it else -it } togetherWith
        slideOutHorizontally(animationSpec = spec) { if (forward) -it else it }
}

/**
 * 纵向整幅推屏过渡，语义与 [horizontalPush] 相同（见该函数的「为什么不用交叉淡化」）。
 *
 * @param forward 是否向后翻页（true：新内容从下方进入、旧内容向上离开）。
 * @param durationMillis 时长，默认 200ms。
 */
fun <S> AnimatedContentTransitionScope<S>.verticalPush(
    forward: Boolean,
    durationMillis: Int = VERTICAL_PUSH_DURATION_MS,
): ContentTransform {
    val spec = tween<IntOffset>(durationMillis = durationMillis, easing = LinearOutSlowInEasing)
    return slideInVertically(animationSpec = spec) { if (forward) it else -it } togetherWith
        slideOutVertically(animationSpec = spec) { if (forward) -it else it }
}
