package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.sayed.uns.designsystem.color.LocalUNSColors
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState

val ActiveCardWidth = 312.dp
val ActiveCardHeight = 200.dp
val InactiveCardWidth = 360.dp
val InactiveCardHeight = 230.dp

@Composable
fun PlaylistCard(
    playlist: HomePlaylistUiState,
    fraction: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, _ ->
                    val width = lerp(InactiveCardWidth, ActiveCardWidth, fraction).roundToPx()
                    val height = lerp(InactiveCardHeight, ActiveCardHeight, fraction).roundToPx()

                    val placeable = measurable.measure(Constraints.fixed(width, height))
                    layout(width, height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .graphicsLayer {
                    alpha = androidx.compose.ui.util.lerp(0.60f, 1f, fraction)
                    translationY = 24.dp.toPx() * (1f - fraction)
                }
        ) {
            Image(
                model = playlist.imageUrl,
                contentDescription = playlist.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .dropShadow(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x26000000),
                        blur = 16.dp,
                        offsetY = 4.dp,
                        offsetX = 0.dp,
                        spread = 0.dp,
                        alpha = 1f
                    )
                    .background(LocalUNSColors.current.surfaces.surface),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Preview
@Composable
private fun PlaylistCardPreview() {
    UNSTheme {
        PlaylistCard(
            playlist = HomePlaylistUiState(
                id = "1",
                title = "قائمة التشغيل",
                description = "وصف القائمة",
                imageUrl = ""
            ),
            fraction = 1f
        )
    }
}
