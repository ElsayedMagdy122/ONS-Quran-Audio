package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerTrackUiState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun MiniPlayer(
    state: AudioPlayerUiState,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onPlayPause: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    defaultImage: DrawableResource = Res.drawable.uns_app_icon
) {
    val currentTrack = state.currentTrack ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.overlay)
            .border(
                width = 1.dp,
                color = if (Theme.isDark) Color.Transparent else Theme.color.surfaces.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                model = currentTrack.imageUrl.takeIf { it.isNotEmpty() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                error = painterResource(defaultImage),
                placeholder = painterResource(defaultImage),
                fallback = painterResource(defaultImage)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTrack.title,
                    style = Theme.textStyle.title.mediumMedium14,
                    color = if (state.status == AudioPlayerStatus.ERROR) Theme.color.system.error else Theme.color.surfaces.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (state.status == AudioPlayerStatus.ERROR) (state.errorMessage
                        ?: "Playback Error") else currentTrack.artist,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = if (state.status == AudioPlayerStatus.ERROR) Theme.color.system.error else Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(
                visible = state.durationMs > 0,
                enter = fadeIn(animationSpec = tween(durationMillis = 300)) + scaleIn(
                    initialScale = 0.8f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
                exit = fadeOut(animationSpec = tween(durationMillis = 200))
            ) {
                Icon(
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onFavoriteClick),
                    painter = painterResource(if (isFavorite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(
                        enabled = state.status != AudioPlayerStatus.BUFFERING,
                        onClick = onPlayPause
                    )
            ) {
                when (state.status) {
                    AudioPlayerStatus.BUFFERING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Theme.color.brand.primary,
                            strokeWidth = 2.dp
                        )
                    }

                    AudioPlayerStatus.ERROR -> {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            tint = Theme.color.system.error,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    else -> {
                        CircularProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.size(32.dp),
                            color = Theme.color.brand.primary,
                            strokeWidth = 2.dp,
                            trackColor = Theme.color.surfaces.outline.copy(alpha = 0.3f)
                        )
                        val painter =
                            if (state.status == AudioPlayerStatus.PLAYING) painterResource(Res.drawable.ic_pause_24) else painterResource(
                                Res.drawable.ic_play_24
                            )
                        Icon(
                            painter = painter,
                            contentDescription = "Play/Pause",
                            tint = Theme.color.surfaces.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MiniPlayerPreviews() {
    UNSTheme {
        Column(
            modifier = Modifier
                .background(Theme.color.surfaces.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val baseTrack = PlayerTrackUiState(
                id = "1",
                albumId = "1",
                surahNumber = 2,
                title = "Surah Al-Baqarah",
                artist = "Mishary Al-Afasy",
                imageUrl = "",
                audioUrl = "",
                durationText = "20:00",
                durationMs = 20000,
                verseTimings = emptyList()
            )

            Text("Playing State", style = Theme.textStyle.label.mediumMedium12)
            MiniPlayer(
                state = AudioPlayerUiState(
                    currentTrack = baseTrack,
                    status = AudioPlayerStatus.PLAYING,
                    progress = 0.4f
                ),
                isFavorite = false,
                onFavoriteClick = {},
                onPlayPause = {},
                onClick = {}
            )

            Text("Paused State", style = Theme.textStyle.label.mediumMedium12)
            MiniPlayer(
                state = AudioPlayerUiState(
                    currentTrack = baseTrack,
                    status = AudioPlayerStatus.PAUSED,
                    progress = 0.7f
                ),
                isFavorite = true,
                onFavoriteClick = {},
                onPlayPause = {},
                onClick = {}
            )

            Text("Buffering State", style = Theme.textStyle.label.mediumMedium12)
            MiniPlayer(
                state = AudioPlayerUiState(
                    currentTrack = baseTrack,
                    status = AudioPlayerStatus.BUFFERING,
                    progress = 0.2f
                ),
                isFavorite = false,
                onFavoriteClick = {},
                onPlayPause = {},
                onClick = {}
            )

            Text("Error State", style = Theme.textStyle.label.mediumMedium12)
            MiniPlayer(
                state = AudioPlayerUiState(
                    currentTrack = baseTrack,
                    status = AudioPlayerStatus.ERROR,
                    errorMessage = "Failed to load audio stream"
                ),
                isFavorite = false,
                onFavoriteClick = {},
                onPlayPause = {},
                onClick = {}
            )
        }
    }
}
