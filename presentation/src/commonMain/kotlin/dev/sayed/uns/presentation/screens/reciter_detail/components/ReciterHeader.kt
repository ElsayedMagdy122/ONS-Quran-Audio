package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.Theme

@Composable
fun ReciterHeader(
    reciterImageUrl: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 260.dp
) {
    val backgroundColor = Theme.color.surfaces.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        // Blurred Background Image with Gradient Fade
        Image(
            model = reciterImageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 24.dp)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                backgroundColor
                            )
                        )
                    )
                },
            contentScale = ContentScale.Crop
        )

        // Top Back Button using Design System AppBar
        AppBar(
            onBackClick = onBackClick,
            contentColor = Theme.color.surfaces.onSurface,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ReciterHeaderPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        ReciterHeader(
            reciterImageUrl = "",
            onBackClick = {}
        )
    }
}
