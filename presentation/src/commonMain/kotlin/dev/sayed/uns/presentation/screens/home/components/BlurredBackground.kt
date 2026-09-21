package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

@Composable
fun BlurredBackground(
    imageUrl: String,
    modifier: Modifier = Modifier,
    height: Dp = 376.dp
) {
    val backgroundColor = Theme.color.surfaces.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Image(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 20.dp)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Transparent,
                                backgroundColor,
                            )
                        )
                    )
                },
            contentScale = ContentScale.Crop
        )
    }
}

@Preview
@Composable
private fun BlurredBackgroundPreview() {
    UNSTheme {
        BlurredBackground(imageUrl = "")
    }
}
