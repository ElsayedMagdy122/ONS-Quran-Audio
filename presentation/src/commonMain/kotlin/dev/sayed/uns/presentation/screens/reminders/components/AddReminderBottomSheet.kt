package dev.sayed.uns.presentation.screens.reminders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.RecurrencePattern
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_notifications

@Composable
fun AddReminderBottomSheet(
    isVisible: Boolean,
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    hour: Int,
    minute: Int,
    onTimeClick: () -> Unit,
    selectedRecurrence: RecurrencePattern,
    onRecurrenceSelect: (RecurrencePattern) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isEditMode: Boolean = false
) {
    val hour12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val amPm = if (hour >= 12) "مساءً" else "صباحاً"
    val formattedTime = "${hour12.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')} $amPm"

    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEditMode) "تعديل التنبيه" else "إضافة تنبيه جديد",
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "اسم التذكير",
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )
                InputField(
                    value = title,
                    onValueChange = onTitleChange,
                    placeholder = "أذكار الصباح",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "نص التنبيه",
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )
                InputField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = "لا تنس أذكار الصباح والتحصين",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .clickable { onTimeClick() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_notifications),
                            contentDescription = null,
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "وقت التنبيه",
                        style = Theme.textStyle.title.mediumMedium14,
                        color = Theme.color.surfaces.onSurface
                    )
                }

                Text(
                    text = formattedTime,
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.brand.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "التكرار",
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val recurrenceOptions = listOf(
                        RecurrencePattern.DAILY to "يومي",
                        RecurrencePattern.WEEKLY to "أسبوعي",
                        RecurrencePattern.ONCE to "مرة واحدة"
                    )

                    recurrenceOptions.forEach { (pattern, label) ->
                        FilterChip(
                            text = label,
                            isSelected = selectedRecurrence == pattern,
                            onClick = { onRecurrenceSelect(pattern) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                text = "حفظ",
                onClick = onSaveClick,
                isEnabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = Theme.textStyle.body.mediumMedium12,
            color = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
        )
    }
}
