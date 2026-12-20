package dev.frost819.newbv.app.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

@Composable
internal fun Modifier.focusMagnification(
    focused: Boolean,
    focusedScale: Float = 1.055f,
): Modifier {
    val scale =
        animateFloatAsState(
            targetValue = if (focused) focusedScale else 1f,
            animationSpec = tween(durationMillis = 110),
            label = "navigation-focus-scale",
        )
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
