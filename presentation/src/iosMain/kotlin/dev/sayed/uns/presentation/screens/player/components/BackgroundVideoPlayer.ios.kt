package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sayed.uns.designsystem.components.Image
import androidx.compose.ui.layout.ContentScale

@Composable
actual fun BackgroundVideoPlayer(
    videoUrl: String,
    modifier: Modifier
) {
    Image(
        model = videoUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
