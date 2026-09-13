package dev.sayed.uns.presentation.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.designsystem.color.LocalUNSColors
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.modifiers.adaptiveBlur

@Composable
fun BlurredBackground(
    imageUrl: String,
    modifier: Modifier = Modifier,
    height: Dp = 376.dp
) {
    val backgroundColor = LocalUNSColors.current.surfaces.surface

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
                .adaptiveBlur(
                    radius = 15.dp,
                    fallbackColor = Color.Black.copy(alpha = 0.64f)
                )
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.3f),
                                backgroundColor.copy(alpha = 0.8f),
                                backgroundColor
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
        BlurredBackground(imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg")
    }
}

