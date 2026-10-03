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
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_go_backward_10_sec
import uns.presentation.generated.resources.ic_go_forward_10_sec
import uns.presentation.generated.resources.ic_next_24
import uns.presentation.generated.resources.ic_previous_24

@Composable
fun PlayerControlsRow(
    status: AudioPlayerStatus,
    onPreviousClick: () -> Unit,
    onBackward10Click: () -> Unit = {},
    onPlayPauseClick: () -> Unit,
    onForward10Click: () -> Unit = {},
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val previousIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_previous_24),
                contentDescription = "Previous",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(26.dp).clickable { onPreviousClick() }
            )
        }

        val backward10Icon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_go_backward_10_sec),
                contentDescription = "Rewind 10s",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(28.dp).clickable { onBackward10Click() }
            )
        }

        val playPauseButton = @Composable {
            PlayerPlayPauseButton(
                isPlaying = status == AudioPlayerStatus.PLAYING,
                onClick = onPlayPauseClick
            )
        }

        val forward10Icon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_go_forward_10_sec),
                contentDescription = "Forward 10s",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(28.dp).clickable { onForward10Click() }
            )
        }

        val nextIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_next_24),
                contentDescription = "Next",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.size(26.dp).clickable { onNextClick() }
            )
        }

        if (isRtl) {
            nextIcon()
            forward10Icon()
            playPauseButton()
            backward10Icon()
            previousIcon()
        } else {
            previousIcon()
            backward10Icon()
            playPauseButton()
            forward10Icon()
            nextIcon()
        }
    }
}

@Preview
@Composable
private fun PlayerControlsRowPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerControlsRow(
            status = AudioPlayerStatus.PLAYING,
            onPreviousClick = {},
            onBackward10Click = {},
            onPlayPauseClick = {},
            onForward10Click = {},
            onNextClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
