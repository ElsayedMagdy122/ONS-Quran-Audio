package dev.sayed.uns.presentation.screens.lyrics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.modifiers.smartBlur
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

@Composable
fun LyricsBackgroundSection(
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .smartBlur(80.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Theme.color.surfaces.surface.copy(alpha = 0.6f),
                            Theme.color.surfaces.surface.copy(alpha = 0.9f),
                            Theme.color.surfaces.surface
                        )
                    )
                )
        )
    }
}

@Preview
@Composable
private fun LyricsBackgroundSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        LyricsBackgroundSection(imageUrl = null)
    }
}
