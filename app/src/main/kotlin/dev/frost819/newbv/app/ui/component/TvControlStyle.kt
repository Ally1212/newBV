@file:OptIn(androidx.tv.material3.ExperimentalTvMaterial3Api::class)

package dev.frost819.newbv.app.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.IconButtonDefaults
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.SuggestionChipDefaults
import dev.frost819.newbv.core.focus.TvFocus
import dev.frost819.newbv.core.focus.focusInvertedColors

internal object TvControlScale {
    val Button = ButtonDefaults.scale(focusedScale = TvFocus.SCALE)
    val Card = CardDefaults.scale(focusedScale = TvFocus.SCALE)
    val Chip = SuggestionChipDefaults.scale(focusedScale = TvFocus.SCALE)
    val FilterChip = FilterChipDefaults.scale(focusedScale = TvFocus.SCALE)
    val List = ListItemDefaults.scale(focusedScale = TvFocus.SCALE)
    val Surface = ClickableSurfaceDefaults.scale(focusedScale = TvFocus.SCALE)
}

@Composable
internal fun tvSelectionColors(
    selected: Boolean,
    background: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) = navigationSelectionColors(MaterialTheme.colorScheme.surface).let { palette ->
    focusInvertedColors(
        containerColor = if (selected) palette.background else background,
        contentColor = if (selected) palette.content else content,
    )
}

@Composable
internal fun tvButtonColors() =
    ButtonDefaults.colors(focusedContainerColor = TvFocus.Blue, focusedContentColor = TvFocus.OnBlue)

@Composable
internal fun tvIconButtonColors() =
    IconButtonDefaults.colors(focusedContainerColor = TvFocus.Blue, focusedContentColor = TvFocus.OnBlue)

@Composable
internal fun tvOutlinedButtonColors() =
    OutlinedButtonDefaults.colors(focusedContainerColor = TvFocus.Blue, focusedContentColor = TvFocus.OnBlue)

@Composable
internal fun tvChipColors() =
    SuggestionChipDefaults.colors(
        focusedContainerColor = TvFocus.Blue,
        focusedContentColor = TvFocus.OnBlue,
        pressedContainerColor = TvFocus.Blue,
        pressedContentColor = TvFocus.OnBlue,
    )

@Composable
internal fun tvFilterChipColors() =
    navigationSelectionColors(MaterialTheme.colorScheme.surface).let { selection ->
        FilterChipDefaults.colors(
            selectedContainerColor = selection.background,
            selectedContentColor = selection.content,
            focusedContainerColor = TvFocus.Blue,
            focusedContentColor = TvFocus.OnBlue,
            focusedSelectedContainerColor = TvFocus.Blue,
            focusedSelectedContentColor = TvFocus.OnBlue,
            pressedContainerColor = TvFocus.Blue,
            pressedContentColor = TvFocus.OnBlue,
            pressedSelectedContainerColor = TvFocus.Blue,
            pressedSelectedContentColor = TvFocus.OnBlue,
        )
    }
