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
import dev.sayed.uns.designsystem.theme.Theme

@Composable
fun BlurredBackground(
    imageUrl: String,
    modifier: Modifier = Modifier,
    height: Dp = 376.dp
) {
    val backgroundColor =Theme.color.surfaces.surface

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
                    radius = 20.dp,
                    fallbackColor = Color.Black.copy(alpha = 0.45f)
                )
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color.Transparent,
                                backgroundColor,
                            )
                        )
                    )
                },
            contentScale = ContentScale.FillBounds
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

