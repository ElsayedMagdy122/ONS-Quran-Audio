package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.SleepTimerOption
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_sleep_timer_24
import uns.presentation.generated.resources.ic_sleep_timer_not_selected
import uns.presentation.generated.resources.ic_speed

@Composable
fun PlayerTrackInfo(
    title: String,
    artist: String,
    playbackSpeed: Float,
    onSpeedClick: () -> Unit,
    sleepTimerOption: SleepTimerOption,
    sleepTimerRemainingText: String?,
    onSleepTimerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTimerActive = sleepTimerOption != SleepTimerOption.OFF
    val timerContentColor =
        if (isTimerActive) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant
    val timerLabel = sleepTimerRemainingText ?: if (isTimerActive) {
        if (sleepTimerOption == SleepTimerOption.END_OF_SURAH) "نهاية" else "${sleepTimerOption.minutes}m"
    } else null

    val isSpeedActive = playbackSpeed != 1.0f
    val speedContentColor =
        if (isSpeedActive) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Sleep Timer Button
        Row(
            modifier = Modifier
                .clickable { onSleepTimerClick() }
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val timerIcon = if (isTimerActive) Res.drawable.ic_sleep_timer_24 else Res.drawable.ic_sleep_timer_not_selected
            AnimatedContent(
                targetState = timerIcon,
                transitionSpec = {
                    (scaleIn(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)))
                        .togetherWith(
                            scaleOut(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                        )
                }
            ) { targetIcon ->
                Icon(
                    painter = painterResource(targetIcon),
                    contentDescription = "Sleep Timer",
                    tint = timerContentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (timerLabel != null) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = timerLabel,
                    style = Theme.textStyle.label.mediumMedium12,
                    color = timerContentColor
                )
            }
        }

        // Center: Title & Artist
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = artist,
                style = Theme.textStyle.body.smallRegular16,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        // Right: Speed Button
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
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "${playbackSpeed}x",
                style = Theme.textStyle.label.mediumMedium12,
                color = speedContentColor
            )
        }
    }
}

@Preview
@Composable
private fun PlayerTrackInfoPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTrackInfo(
            title = "سورة الفاتحة",
            artist = "الشيخ محمود الحصري",
            playbackSpeed = 1.0f,
            onSpeedClick = {},
            sleepTimerOption = SleepTimerOption.OFF,
            sleepTimerRemainingText = null,
            onSleepTimerClick = {}
        )
    }
}
