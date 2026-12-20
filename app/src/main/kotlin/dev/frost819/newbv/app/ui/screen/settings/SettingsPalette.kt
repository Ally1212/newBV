package dev.frost819.newbv.app.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import dev.frost819.newbv.app.ui.component.navigationSelectionColors
import androidx.compose.material3.MaterialTheme as TouchMaterialTheme

@Composable
internal fun SettingsPalette(content: @Composable () -> Unit) {
    val tv = MaterialTheme.colorScheme
    val touch = TouchMaterialTheme.colorScheme
    val palette = navigationSelectionColors(tv.surface)
    MaterialTheme(
        colorScheme =
            tv.copy(
                primary = palette.focusedBackground,
                onPrimary = palette.focusedContent,
                primaryContainer = palette.background,
                onPrimaryContainer = palette.content,
                secondary = palette.focusedBackground,
                onSecondary = palette.focusedContent,
                secondaryContainer = palette.background,
                onSecondaryContainer = palette.content,
                border = palette.focusedBackground,
            ),
    ) {
        TouchMaterialTheme(
            colorScheme =
                touch.copy(
                    primary = palette.focusedBackground,
                    onPrimary = palette.focusedContent,
                    primaryContainer = palette.background,
                    onPrimaryContainer = palette.content,
                    secondary = palette.focusedBackground,
                    onSecondary = palette.focusedContent,
                    secondaryContainer = palette.background,
                    onSecondaryContainer = palette.content,
                    outline = palette.focusedBackground,
                ),
            content = content,
        )
    }
}
