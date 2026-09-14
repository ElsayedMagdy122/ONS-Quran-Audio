package dev.sayed.uns.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioPlayerStatus

@Composable
fun MiniPlayer(
    state: AudioPlayerState,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSource = state.currentSource ?: return
    val metadata = currentSource.metadata

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .clickable { /* Open Full Player */ }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Thumbnail
            Image(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                model = metadata.imageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = metadata.title,
                    style = Theme.textStyle.title.mediumMedium14,
                    color = if (state.status == AudioPlayerStatus.ERROR) Theme.color.system.error else Theme.color.surfaces.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (state.status == AudioPlayerStatus.ERROR) (state.errorMessage ?: "Playback Error") else metadata.artist,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = if (state.status == AudioPlayerStatus.ERROR) Theme.color.system.error else Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Favorite Icon
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = Theme.color.surfaces.onSurface,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Play/Pause / Loading / Error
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
                        val progress = if (state.durationMs > 0) state.currentPositionMs.toFloat() / state.durationMs else 0f
                        
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(40.dp),
                            color = Theme.color.brand.primary,
                            strokeWidth = 2.dp,
                            trackColor = Theme.color.surfaces.outline.copy(alpha = 0.3f)
                        )

                        Icon(
                            imageVector = if (state.status == AudioPlayerStatus.PLAYING) Icons.Default.Pause else Icons.Default.PlayArrow,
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
