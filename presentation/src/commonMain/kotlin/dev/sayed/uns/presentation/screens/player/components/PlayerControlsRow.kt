package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24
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
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false
) {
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

    val defaultTint = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface
    val repeatTargetColor = if (repeatMode != RepeatMode.OFF) Theme.color.brand.primary else defaultTint
    val shuffleTargetColor = if (shuffleEnabled) Theme.color.brand.primary else defaultTint

    val repeatTint by animateColorAsState(targetValue = repeatTargetColor, animationSpec = tween(300), label = "repeat_tint")
    val shuffleTint by animateColorAsState(targetValue = shuffleTargetColor, animationSpec = tween(300), label = "shuffle_tint")

    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button (24dp)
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

            // Previous Track Button (24dp)
            Icon(
                painter = painterResource(Res.drawable.ic_previous_24),
                contentDescription = "Previous",
                tint = defaultTint,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onPreviousClick() }
            )

            // Large Brand Gradient Play/Pause Button (56dp container)
            val isPlaying = status == AudioPlayerStatus.PLAYING
            val isLoading = status == AudioPlayerStatus.BUFFERING

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(Theme.color.gradients.primary))
                    .clickable { onPlayPauseClick() },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Theme.color.brand.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(if (isPlaying) Res.drawable.ic_pause_24 else Res.drawable.ic_play_24),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Next Track Button (24dp)
            Icon(
                painter = painterResource(Res.drawable.ic_next_24),
                contentDescription = "Next",
                tint = defaultTint,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onNextClick() }
            )

            // Repeat Button (24dp)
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
