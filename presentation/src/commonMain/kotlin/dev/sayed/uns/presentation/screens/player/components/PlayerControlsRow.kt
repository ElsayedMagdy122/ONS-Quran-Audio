package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.RepeatMode
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_next_24
import uns.presentation.generated.resources.ic_previous_24
import uns.presentation.generated.resources.ic_repeat_24
import uns.presentation.generated.resources.ic_shuffle_24

@Composable
fun PlayerControlsRow(
    status: AudioPlayerStatus,
    repeatMode: RepeatMode,
    shuffleEnabled: Boolean,
    onRepeatClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val repeatTint =
            if (repeatMode != RepeatMode.OFF) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer
        val shuffleTint =
            if (shuffleEnabled) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer

        val repeatIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_repeat_24),
                contentDescription = "Repeat",
                tint = repeatTint,
                modifier = Modifier.size(24.dp).clickable { onRepeatClick() }
            )
        }

        val previousIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_previous_24),
                contentDescription = "Previous",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(24.dp).clickable { onPreviousClick() }
            )
        }

        val playPauseButton = @Composable {
            PlayerPlayPauseButton(
                isPlaying = status == AudioPlayerStatus.PLAYING,
                onClick = onPlayPauseClick
            )
        }

        val nextIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_next_24),
                contentDescription = "Next",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(24.dp).clickable { onNextClick() }
            )
        }

        val shuffleIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_shuffle_24),
                contentDescription = "Shuffle",
                tint = shuffleTint,
                modifier = Modifier.size(24.dp).clickable { onShuffleClick() }
            )
        }

        if (isRtl) {
            shuffleIcon()
            nextIcon()
            playPauseButton()
            previousIcon()
            repeatIcon()
        } else {
            repeatIcon()
            previousIcon()
            playPauseButton()
            nextIcon()
            shuffleIcon()
        }
    }
}

@Preview
@Composable
private fun PlayerControlsRowPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerControlsRow(
            status = AudioPlayerStatus.PLAYING,
            repeatMode = RepeatMode.OFF,
            shuffleEnabled = false,
            onRepeatClick = {},
            onPreviousClick = {},
            onPlayPauseClick = {},
            onNextClick = {},
            onShuffleClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
