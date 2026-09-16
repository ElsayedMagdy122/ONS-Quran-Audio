package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_play
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MiniPlayer(
    state: AudioPlayerUiState,
    onPlayPause: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTrack = state.currentTrack ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.overlay)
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
                model = currentTrack.imageUrl.takeIf { it.isNotEmpty() } ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                contentDescription = null,
                contentScale = ContentScale.Fit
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
                    text = if (state.status == AudioPlayerStatus.ERROR) (state.errorMessage ?: "Playback Error") else currentTrack.artist,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = if (state.status == AudioPlayerStatus.ERROR) Theme.color.system.error else Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            var isFavourite by remember(currentTrack.id) { mutableStateOf(false) }
            Icon(
                modifier = Modifier
                    .size(20.dp)
                    .clickable { isFavourite = !isFavourite },
                painter = painterResource(if (isFavourite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                contentDescription = "Favorite",
                tint = if (isFavourite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurfaceVariant
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(enabled = state.status != AudioPlayerStatus.BUFFERING, onClick = onPlayPause)
            ) {
                when (state.status) {
                    AudioPlayerStatus.BUFFERING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Theme.color.brand.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    AudioPlayerStatus.ERROR -> {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            tint = Theme.color.system.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    else -> {
                        CircularProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.size(40.dp),
                            color = Theme.color.brand.primary,
                            strokeWidth = 2.dp,
                            trackColor = Theme.color.surfaces.outline.copy(alpha = 0.3f)
                        )
                        val painter = if (state.status == AudioPlayerStatus.PLAYING) rememberVectorPainter(Icons.Default.Pause) else painterResource(Res.drawable.ic_play)
                        Icon(
                            painter = painter,
                            contentDescription = "Play/Pause",
                            tint = Theme.color.surfaces.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MiniPlayerPreview() {
    UNSTheme {
        MiniPlayer(
            state = AudioPlayerUiState(
                currentTrack = TrackUiState(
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
                ),
                status = AudioPlayerStatus.PLAYING,
                currentPositionMs = 5000,
                durationMs = 20000,
                progress = 0.25f
            ),
            onPlayPause = {},
            onClick = {}
        )
    }
}
