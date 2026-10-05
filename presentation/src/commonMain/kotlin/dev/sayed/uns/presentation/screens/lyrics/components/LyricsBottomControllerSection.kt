package dev.sayed.uns.presentation.screens.lyrics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.player.components.PlayerControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerProgressBar
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun LyricsBottomControllerSection(
    metadata: dev.sayed.uns.player.AudioMetadata?,
    playerStatus: AudioPlayerStatus,
    currentPositionMs: Long,
    durationMs: Long,
    progress: Float,
    isFavorite: Boolean,
    shuffleEnabled: Boolean = false,
    onShuffleClick: () -> Unit = {},
    repeatMode: dev.sayed.uns.player.RepeatMode = dev.sayed.uns.player.RepeatMode.OFF,
    onRepeatClick: () -> Unit = {},
    onFavoriteClick: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Theme.color.surfaces.surfaceContainer,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            if (metadata != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        model = metadata.imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        placeholder = painterResource(Res.drawable.uns_app_icon),
                        fallback = painterResource(Res.drawable.uns_app_icon),
                        error = painterResource(Res.drawable.uns_app_icon)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metadata.title,
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = metadata.artist,
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        painter = painterResource(if (isFavorite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onFavoriteClick() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PlayerProgressBar(
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                progress = progress,
                onProgressChange = onProgressChange,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PlayerControlsRow(
                status = playerStatus,
                shuffleEnabled = shuffleEnabled,
                onShuffleClick = onShuffleClick,
                repeatMode = repeatMode,
                onRepeatClick = onRepeatClick,
                onPreviousClick = onPreviousClick,
                onPlayPauseClick = onPlayPauseClick,
                onNextClick = onNextClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun LyricsBottomControllerSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        LyricsBottomControllerSection(
            metadata = null,
            playerStatus = AudioPlayerStatus.PLAYING,
            currentPositionMs = 15000L,
            durationMs = 60000L,
            progress = 0.25f,
            isFavorite = false,
            onFavoriteClick = {},
            onProgressChange = {},
            onPreviousClick = {},
            onPlayPauseClick = {},
            onNextClick = {}
        )
    }
}
