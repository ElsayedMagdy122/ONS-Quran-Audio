package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.player.model.SleepTimerOption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_sleep_timer_24
import uns.presentation.generated.resources.ic_speed
import uns.presentation.generated.resources.lyrics
import uns.presentation.generated.resources.playback_speed
import uns.presentation.generated.resources.sleep_timer
import uns.presentation.generated.resources.timer_off

@Composable
fun PlayerSecondaryControlsRow(
    playbackSpeed: Float,
    sleepTimerOption: SleepTimerOption,
    sleepTimerRemainingText: String?,
    onSpeedClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
    onLyricsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isSpeedActive = playbackSpeed != 1.0f
        val speedBgColor = if (isSpeedActive) Theme.color.brand.primary.copy(alpha = 0.15f) else Theme.color.surfaces.surfaceContainer
        val speedContentColor = if (isSpeedActive) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(speedBgColor)
                .clickable { onSpeedClick() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_speed),
                contentDescription = stringResource(Res.string.playback_speed),
                tint = speedContentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${playbackSpeed}x",
                style = Theme.textStyle.label.mediumMedium12,
                color = speedContentColor
            )
        }

        val isTimerActive = sleepTimerOption != SleepTimerOption.OFF
        val timerBgColor = if (isTimerActive) Theme.color.brand.primary.copy(alpha = 0.15f) else Theme.color.surfaces.surfaceContainer
        val timerContentColor = if (isTimerActive) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer
        val timerLabel = sleepTimerRemainingText ?: if (isTimerActive) {
            if (sleepTimerOption == SleepTimerOption.END_OF_SURAH) "نهاية السورة" else "${sleepTimerOption.minutes}m"
        } else stringResource(Res.string.timer_off)

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(timerBgColor)
                .clickable { onSleepTimerClick() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_sleep_timer_24),
                contentDescription = stringResource(Res.string.sleep_timer),
                tint = timerContentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = timerLabel,
                style = Theme.textStyle.label.mediumMedium12,
                color = timerContentColor
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Theme.color.surfaces.surfaceContainer)
                .clickable { onLyricsClick() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.lyrics),
                style = Theme.textStyle.label.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceContainer
            )
        }
    }
}
