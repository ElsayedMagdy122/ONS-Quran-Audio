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
import uns.presentation.generated.resources.ic_next_24
import uns.presentation.generated.resources.ic_previous_24
import uns.presentation.generated.resources.ic_repeat_24
import uns.presentation.generated.resources.ic_shuffle_24

@Composable
fun PlayerControlsRow(
    status: AudioPlayerStatus,
    shuffleEnabled: Boolean,
    onShuffleClick: () -> Unit,
    repeatMode: RepeatMode,
    onRepeatClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    val repeatScale = remember { Animatable(1f) }
    LaunchedEffect(repeatMode) {
        repeatScale.snapTo(0.75f)
        repeatScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val shuffleScale = remember { Animatable(1f) }
    LaunchedEffect(shuffleEnabled) {
        shuffleScale.snapTo(0.75f)
        shuffleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val repeatTargetColor =
        if (repeatMode != RepeatMode.OFF) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant
    val shuffleTargetColor =
        if (shuffleEnabled) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant

    val repeatTint by animateColorAsState(
        targetValue = repeatTargetColor,
        animationSpec = tween(300),
        label = "repeat_tint"
    )
    val shuffleTint by animateColorAsState(
        targetValue = shuffleTargetColor,
        animationSpec = tween(300),
        label = "shuffle_tint"
    )

    Row(
        modifier = modifier.graphicsLayer {
            if (isRtl) {
                rotationY = 180f
            }
        },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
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

        val previousIcon = @Composable {
            Icon(
                painter = painterResource(Res.drawable.ic_previous_24),
                contentDescription = "Previous",
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onPreviousClick() }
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
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onNextClick() }
            )
        }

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

        shuffleIcon()
        previousIcon()
        playPauseButton()
        nextIcon()
        repeatIcon()
    }
}

@Preview
@Composable
private fun PlayerControlsRowPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerControlsRow(
            status = AudioPlayerStatus.PLAYING,
            shuffleEnabled = true,
            onShuffleClick = {},
            repeatMode = RepeatMode.ALL,
            onRepeatClick = {},
            onPreviousClick = {},
            onPlayPauseClick = {},
            onNextClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
