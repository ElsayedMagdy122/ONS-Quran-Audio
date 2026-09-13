package dev.sayed.uns.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.home.model.AlbumUiState
import dev.sayed.uns.presentation.home.model.previewAlbums

@Composable
fun AlbumCard(
    album: AlbumUiState,
    isActive: Boolean,
    onPlayClick: () -> Unit,
    pageOffsetProvider: () -> Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, _ ->
                    val fraction = 1f - pageOffsetProvider().coerceIn(0f, 1f)
                    val width = lerp(InactiveCardWidth, ActiveCardWidth, fraction).roundToPx()
                    val height = lerp(InactiveCardHeight, ActiveCardHeight, fraction).roundToPx()

                    val placeable = measurable.measure(Constraints.fixed(width, height))
                    layout(width, height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .graphicsLayer {
                    val fraction = 1f - pageOffsetProvider().coerceIn(0f, 1f)
                    alpha = androidx.compose.ui.util.lerp(0.7f, 1f, fraction)
                }
        ) {
            Image(
                model = album.imageUrl,
                contentDescription = album.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .dropShadow(
                        shape = CircleShape,
                        color = Color(0x14FFFFFF),
                        blur = 12.dp,
                        spread = 0.dp,
                        alpha = 1f,
                        offsetX = 0.dp,
                        offsetY = 1.dp
                    )
                    .background(LocalUNSColors.current.surfaces.surface),
                contentScale = ContentScale.Crop
            )

            if (isActive) {
                PlayButton(
                    onPlayClick = onPlayClick,
                    modifier = Modifier
                        .align(Alignment.Center),
                )
            }
        }
    }
}

@Preview
@Composable
private fun AlbumCardPreview() {
    UNSTheme {
        AlbumCard(
            album = previewAlbums[0],
            isActive = true,
            onPlayClick = {},
            pageOffsetProvider = { 0f }
        )
    }
}

@Preview
@Composable
private fun AlbumCardInactivePreview() {
    UNSTheme {
        AlbumCard(
            album = previewAlbums[0],
            isActive = false,
            onPlayClick = {},
            pageOffsetProvider = { 1f }
        )
    }
}
