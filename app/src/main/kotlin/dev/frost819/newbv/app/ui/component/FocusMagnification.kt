package dev.frost819.newbv.app.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import dev.frost819.newbv.core.focus.TvFocus

@Composable
internal fun Modifier.focusMagnification(focused: Boolean): Modifier {
    val scale =
        animateFloatAsState(
            targetValue = if (focused) TvFocus.SCALE else 1f,
            animationSpec = tween(durationMillis = 110),
            label = "navigation-focus-scale",
        )
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

internal data class NavigationSelectionColors(
    val background: Color,
    val content: Color,
) {
    val focusedBackground: Color get() = TvFocus.Blue
    val focusedContent: Color get() = TvFocus.OnBlue
}

private val DarkSelection = NavigationSelectionColors(Color(0xFF253550), Color(0xFFDCE8FC))
private val LightSelection = NavigationSelectionColors(Color(0xFFE6EEFB), Color(0xFF233B62))

internal fun navigationSelectionColors(surface: Color): NavigationSelectionColors =
    if (surface.luminance() < 0.5f) DarkSelection else LightSelection
