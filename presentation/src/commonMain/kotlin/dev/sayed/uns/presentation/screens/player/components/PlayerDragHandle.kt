package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

@Composable
fun PlayerDragHandle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(top = 12.dp)
            .size(40.dp, 4.dp)
            .clip(CircleShape)
            .background(Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.4f))
    )
}

@Preview
@Composable
private fun PlayerDragHandlePreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerDragHandle()
    }
}
