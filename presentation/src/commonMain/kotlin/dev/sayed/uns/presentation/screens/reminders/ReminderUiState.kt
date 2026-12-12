package dev.sayed.uns.presentation.screens.reminders

import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.model.RecurrencePattern

data class ReminderUiState(
    val reminders: List<ReminderConfig> = emptyList(),
    val isLoading: Boolean = false,
    val isBottomSheetOpen: Boolean = false,
    val editingReminderId: Long? = null,
    val reminderTitle: String = "",
    val reminderDescription: String = "",
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val reminderRecurrence: RecurrencePattern = RecurrencePattern.DAILY,
    val isTimePickerOpen: Boolean = false
)
