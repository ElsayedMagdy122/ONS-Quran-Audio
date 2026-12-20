package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun BackgroundVideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier
)
