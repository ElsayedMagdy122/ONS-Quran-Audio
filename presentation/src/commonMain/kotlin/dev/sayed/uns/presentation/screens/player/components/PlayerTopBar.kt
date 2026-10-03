package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.SleepTimerOption
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow_left_24
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_sleep_timer_24
import uns.presentation.generated.resources.ic_speed

@Composable
fun PlayerTopBar(
    title: String,
    swipeFraction: Float,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    sleepTimerRemainingText: String? = null,
    onSleepTimerClick: () -> Unit = {},
    playbackSpeed: Float = 1.0f,
    onSpeedClick: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(isFavorite) {
        scale.snapTo(0.75f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val isTimerActive = sleepTimerOption != SleepTimerOption.OFF
    val timerContentColor =
        if (isTimerActive) Theme.color.brand.primary else Theme.color.surfaces.onSurface
    val timerLabel = sleepTimerRemainingText ?: if (isTimerActive) {
        if (sleepTimerOption == SleepTimerOption.END_OF_SURAH) "نهاية" else "${sleepTimerOption.minutes}m"
    } else null

    val isSpeedActive = playbackSpeed != 1.0f
    val speedContentColor =
        if (isSpeedActive) Theme.color.brand.primary else Theme.color.surfaces.onSurface

    AppBar(
        modifier = modifier,
        onBackClick = onBackClick,
        backIcon = Res.drawable.ic_arrow_left_24,
        titleContent = {
            Text(
                text = title,
                style = Theme.textStyle.title.largeBold16,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.graphicsLayer(
                    alpha = (swipeFraction * 2f - 1f).coerceIn(0f, 1f),
                    translationY = (1f - swipeFraction) * 20f
                )
            )
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Playback Speed Button
                Row(
                    modifier = Modifier
                        .clickable { onSpeedClick() }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_speed),
                        contentDescription = "Playback Speed",
                        tint = speedContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${playbackSpeed}x",
                        style = Theme.textStyle.label.mediumMedium12,
                        color = speedContentColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Sleep Timer Button (clean icon)
                Row(
                    modifier = Modifier
                        .clickable { onSleepTimerClick() }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_sleep_timer_24),
                        contentDescription = "Sleep Timer",
                        tint = timerContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    if (timerLabel != null) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = timerLabel,
                            style = Theme.textStyle.label.mediumMedium12,
                            color = timerContentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Favorite Heart Icon
                Icon(
                    painter = painterResource(
                        if (isFavorite) Res.drawable.ic_heart_selected
                        else Res.drawable.ic_heart_not_selected
                    ),
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                        .clickable { onFavoriteClick() }
                )
            }
        }
    )
}

@Preview
@Composable
private fun PlayerTopBarPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTopBar(
            title = "سورة الفاتحة",
            swipeFraction = 1f,
            isFavorite = true,
            onFavoriteClick = {},
            sleepTimerOption = SleepTimerOption.MIN_30,
            playbackSpeed = 1.25f,
            onBackClick = {}
        )
    }
}
