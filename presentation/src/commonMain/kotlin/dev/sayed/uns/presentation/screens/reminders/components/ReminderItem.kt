package dev.sayed.uns.presentation.screens.reminders.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_calender
import uns.presentation.generated.resources.ic_notifications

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
    val amPm = if (config.hour >= 12) "مساءً" else "صباحاً"
    val formattedTime = "${hour12.toString().padStart(2, '0')}:${config.minute.toString().padStart(2, '0')} $amPm"

    val icon = getReminderIcon(config)
    val title = getReminderTitle(config)
    val recurrenceLabel = getRecurrenceText(config.recurrence)

    val descriptionText = config.description.ifBlank {
        when (config.type) {
            ReminderType.MORNING_AZKAR -> "لا تنس أذكار الصباح والتحصين"
            ReminderType.EVENING_AZKAR -> "لا تنس أذكار المساء لحفظك ونور صدرك"
            ReminderType.DAILY_WORD -> "حان وقت وردك القرآني اليومي"
            ReminderType.FRIDAY_SUNNAN -> "سنن الجمعة وقراءة سورة الكهف والصلاة على النبي"
            null -> ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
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
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = Theme.color.brand.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = title,
                    color = Theme.color.surfaces.onSurface,
                    style = Theme.textStyle.title.mediumMedium14,
                    fontWeight = FontWeight.Bold,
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
                    uncheckedTrackColor = Theme.color.surfaces.surfaceVariant
                )
            )
        }

        if (descriptionText.isNotBlank()) {
            Text(
                text = descriptionText,
                color = Theme.color.surfaces.onSurfaceVariant,
                style = Theme.textStyle.body.mediumMedium12,
                modifier = Modifier.padding(top = 6.dp, start = 46.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .padding(top = 8.dp, start = 46.dp)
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
                    tint = Theme.color.surfaces.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = formattedTime,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    style = Theme.textStyle.label.smallRegular12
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
