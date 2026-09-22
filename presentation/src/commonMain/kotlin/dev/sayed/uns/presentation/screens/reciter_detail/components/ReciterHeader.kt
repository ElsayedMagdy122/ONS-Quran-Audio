package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_back_arrow

@Composable
fun ReciterHeader(
    reciterImageUrl: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 335.dp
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

        // Top Back Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_back_arrow),
                contentDescription = "Back",
                tint = Theme.color.surfaces.onSurface,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(
                        onClick = onBackClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    )
            )
        }

        // Crisp Center Avatar
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Image(
                model = reciterImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = Theme.color.surfaces.onSurface.copy(alpha = 0.15f),
                        shape = CircleShape
                    )
            )
        }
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
