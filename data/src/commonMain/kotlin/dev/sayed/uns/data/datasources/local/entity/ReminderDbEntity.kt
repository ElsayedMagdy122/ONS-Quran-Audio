package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderDbEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val hour: Int,
    val minute: Int,
    val recurrence: String = "DAILY",
    val isEnabled: Boolean = true,
    val reminderType: String? = null
)
