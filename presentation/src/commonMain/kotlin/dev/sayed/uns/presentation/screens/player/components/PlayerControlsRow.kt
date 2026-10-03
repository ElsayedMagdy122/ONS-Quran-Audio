package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
import uns.presentation.generated.resources.ic_go_backward_10_sec
import uns.presentation.generated.resources.ic_go_forward_10_sec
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
    onBackward10Click: () -> Unit = {},
    onPlayPauseClick: () -> Unit,
    onForward10Click: () -> Unit = {},
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    val repeatScale = remember { Animatable(1f) }
    LaunchedEffect(repeatMode) {
        repeatScale.snapTo(0.75f)
        repeatScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    val shuffleScale = remember { Animatable(1f) }
    LaunchedEffect(shuffleEnabled) {
        shuffleScale.snapTo(0.75f)
        shuffleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val repeatTargetColor =
            if (repeatMode != RepeatMode.OFF) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer
        val shuffleTargetColor =
            if (shuffleEnabled) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer

        val repeatTint by animateColorAsState(targetValue = repeatTargetColor, animationSpec = tween(300), label = "repeat_tint")
        val shuffleTint by animateColorAsState(targetValue = shuffleTargetColor, animationSpec = tween(300), label = "shuffle_tint")

        val repeatIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_repeat_24),
                contentDescription = "Repeat",
                tint = repeatTint,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = repeatScale.value
                        scaleY = repeatScale.value
                    }
                    .clickable { onRepeatClick() }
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
                modifier = Modifier.size(24.dp).clickable { onNextClick() }
            )
        }

        val shuffleIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_shuffle_24),
                contentDescription = "Shuffle",
                tint = shuffleTint,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = shuffleScale.value
                        scaleY = shuffleScale.value
                    }
                    .clickable { onShuffleClick() }
            )
        }

        if (isRtl) {
            shuffleIcon()
            nextIcon()
            forward10Icon()
            playPauseButton()
            backward10Icon()
            previousIcon()
            repeatIcon()
        } else {
            repeatIcon()
            previousIcon()
            backward10Icon()
            playPauseButton()
            forward10Icon()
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
            onBackward10Click = {},
            onPlayPauseClick = {},
            onForward10Click = {},
            onNextClick = {},
            onShuffleClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
