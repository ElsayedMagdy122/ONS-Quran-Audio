package dev.sayed.uns.entity

import dev.sayed.uns.model.RecurrencePattern
import dev.sayed.uns.model.ReminderType

data class ReminderConfig(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val hour: Int,
    val minute: Int,
    val recurrence: RecurrencePattern = RecurrencePattern.DAILY,
    val isEnabled: Boolean = true,
    val type: ReminderType? = null
)
