package dev.sayed.uns.presentation.screens.reminders.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.model.ReminderType
import dev.sayed.uns.presentation.screens.reminders.getRecurrenceText
import dev.sayed.uns.presentation.screens.reminders.getReminderIcon
import dev.sayed.uns.presentation.screens.reminders.getReminderTitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_calender
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.reminder_desc_daily_word
import uns.presentation.generated.resources.reminder_desc_evening_azkar
import uns.presentation.generated.resources.reminder_desc_friday_sunnan
import uns.presentation.generated.resources.reminder_desc_morning_azkar
import uns.presentation.generated.resources.time_am
import uns.presentation.generated.resources.time_pm

@Composable
fun ReminderItem(
    config: ReminderConfig,
    onToggle: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hour12 = when {
        config.hour == 0 -> 12
        config.hour > 12 -> config.hour - 12
        else -> config.hour
    }
    val amPm = if (config.hour >= 12) {
        stringResource(Res.string.time_pm)
    } else {
        stringResource(Res.string.time_am)
    }
    val formattedTime = "${hour12.toString().padStart(2, '0')}:${config.minute.toString().padStart(2, '0')} $amPm"

    val icon = getReminderIcon(config)
    val title = getReminderTitle(config)
    val recurrenceLabel = getRecurrenceText(config.recurrence)

    val descriptionText = config.description.ifBlank {
        when (config.type) {
            ReminderType.MORNING_AZKAR -> stringResource(Res.string.reminder_desc_morning_azkar)
            ReminderType.EVENING_AZKAR -> stringResource(Res.string.reminder_desc_evening_azkar)
            ReminderType.DAILY_WORD -> stringResource(Res.string.reminder_desc_daily_word)
            ReminderType.FRIDAY_SUNNAN -> stringResource(Res.string.reminder_desc_friday_sunnan)
            null -> ""
        }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (config.isEnabled) 1f else 0.55f,
        animationSpec = tween(durationMillis = 200),
        label = "reminder_content_alpha"
    )
    val borderColor = if (config.isEnabled) {
        Theme.color.brand.primary.copy(alpha = 0.22f)
    } else {
        Theme.color.surfaces.onSurfaceAt3
    }
    val timeColor = if (config.isEnabled) {
        Theme.color.brand.primary
    } else {
        Theme.color.surfaces.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
            .clickable(onClick = onEditClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .alpha(contentAlpha)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (config.isEnabled) {
                                Theme.color.brand.primary.copy(alpha = 0.14f)
                            } else {
                                Theme.color.surfaces.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = if (config.isEnabled) {
                            Theme.color.brand.primary
                        } else {
                            Theme.color.surfaces.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = title,
                    color = Theme.color.surfaces.onSurface,
                    style = Theme.textStyle.title.largeBold14,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Switch(
                checked = config.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Theme.color.brand.onPrimary,
                    checkedTrackColor = Theme.color.brand.primary,
                    uncheckedThumbColor = Theme.color.surfaces.onSurfaceVariant,
                    uncheckedTrackColor = Theme.color.surfaces.surfaceVariant,
                    uncheckedBorderColor = Theme.color.surfaces.onSurfaceAt3
                )
            )
        }

        if (descriptionText.isNotBlank()) {
            Text(
                text = descriptionText,
                color = Theme.color.surfaces.onSurfaceVariant,
                style = Theme.textStyle.body.mediumMedium12,
                modifier = Modifier
                    .alpha(contentAlpha)
                    .padding(top = 6.dp, start = 48.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .alpha(contentAlpha)
                .padding(top = 10.dp, start = 48.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_notifications),
                    contentDescription = null,
                    tint = timeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = formattedTime,
                    color = timeColor,
                    style = Theme.textStyle.label.mediumMedium12
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_calender),
                    contentDescription = null,
                    tint = Theme.color.surfaces.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = recurrenceLabel,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    style = Theme.textStyle.label.smallRegular12
                )
            }
        }
    }
}
