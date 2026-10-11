package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import androidx.compose.ui.util.lerp as lerpFloat
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

val ActiveCardWidth = 312.dp
val ActiveCardHeight = 200.dp
val InactiveCardWidth = 360.dp
val InactiveCardHeight = 230.dp
val InactiveCardOffsetY = 24.dp
val InactiveCardAlpha = 0.60f
val PlaylistCardCorner = 16.dp
val PlaylistCarouselHeight = InactiveCardOffsetY + InactiveCardHeight

@Composable
fun PlaylistCard(
    playlist: HomePlaylistUiState,
    fraction: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val shape = RoundedCornerShape(PlaylistCardCorner)

    Box(
        modifier = modifier
            .zIndex(fraction)
            .layout { measurable, _ ->
                val w = lerp(InactiveCardWidth, ActiveCardWidth, fraction).roundToPx()
                val h = lerp(InactiveCardHeight, ActiveCardHeight, fraction).roundToPx()
                val slotWidth = ActiveCardWidth.roundToPx()

                val placeable = measurable.measure(Constraints.fixed(w, h))
                layout(slotWidth, h) {
                    placeable.placeRelative((slotWidth - w) / 2, 0)
                }
            }
            .graphicsLayer {
                alpha = lerpFloat(InactiveCardAlpha, 1f, fraction)
                translationY = InactiveCardOffsetY.toPx() * (1f - fraction)
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Image(
            model = playlist.imageUrl.takeIf { it.isNotBlank() },
            contentDescription = playlist.title,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Theme.color.surfaces.surface),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.uns_app_icon),
            error = painterResource(Res.drawable.uns_app_icon),
            fallback = painterResource(Res.drawable.uns_app_icon)
        )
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
