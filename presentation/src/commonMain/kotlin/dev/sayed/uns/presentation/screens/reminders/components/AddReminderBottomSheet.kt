package dev.sayed.uns.presentation.screens.reminders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.RecurrencePattern
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.reminders_add_title
import uns.presentation.generated.resources.reminders_body_label
import uns.presentation.generated.resources.reminders_body_placeholder
import uns.presentation.generated.resources.reminders_edit_title
import uns.presentation.generated.resources.reminders_name_label
import uns.presentation.generated.resources.reminders_name_placeholder
import uns.presentation.generated.resources.reminders_repeat_daily
import uns.presentation.generated.resources.reminders_repeat_label
import uns.presentation.generated.resources.reminders_repeat_once
import uns.presentation.generated.resources.reminders_repeat_weekly
import uns.presentation.generated.resources.reminders_time_label
import uns.presentation.generated.resources.save
import uns.presentation.generated.resources.time_am
import uns.presentation.generated.resources.time_pm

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
    val amPm = if (hour >= 12) {
        stringResource(Res.string.time_pm)
    } else {
        stringResource(Res.string.time_am)
    }
    val formattedTime = "${hour12.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')} $amPm"
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEditMode) {
                    stringResource(Res.string.reminders_edit_title)
                } else {
                    stringResource(Res.string.reminders_add_title)
                },
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.reminders_name_label),
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )
                InputField(
                    value = title,
                    onValueChange = onTitleChange,
                    placeholder = stringResource(Res.string.reminders_name_placeholder),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.reminders_body_label),
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )
                InputField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = stringResource(Res.string.reminders_body_placeholder),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurfaceAt3,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onTimeClick)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.color.brand.primary.copy(alpha = 0.14f)),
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
                        text = stringResource(Res.string.reminders_time_label),
                        style = Theme.textStyle.title.mediumMedium14,
                        color = Theme.color.surfaces.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formattedTime,
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.brand.primary
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow),
                        contentDescription = null,
                        tint = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                if (isRtl) scaleX = -1f
                            }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.reminders_repeat_label),
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val recurrenceOptions = listOf(
                        RecurrencePattern.DAILY to stringResource(Res.string.reminders_repeat_daily),
                        RecurrencePattern.WEEKLY to stringResource(Res.string.reminders_repeat_weekly),
                        RecurrencePattern.ONCE to stringResource(Res.string.reminders_repeat_once)
                    )

                    recurrenceOptions.forEach { (pattern, label) ->
                        RecurrenceChip(
                            text = label,
                            isSelected = selectedRecurrence == pattern,
                            onClick = { onRecurrenceSelect(pattern) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                text = stringResource(Res.string.save),
                onClick = onSaveClick,
                isEnabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RecurrenceChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        Theme.color.brand.primary
    } else {
        Theme.color.surfaces.surfaceContainer
    }
    val borderColor = if (isSelected) {
        Theme.color.brand.primary
    } else {
        Theme.color.surfaces.onSurfaceAt3
    }
    val textColor = if (isSelected) {
        Theme.color.brand.onPrimary
    } else {
        Theme.color.surfaces.onSurface
    }

    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = if (isSelected) {
                Theme.textStyle.title.mediumMedium14
            } else {
                Theme.textStyle.body.mediumMedium12
            },
            color = textColor
        )
    }
}
