package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationDbEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val triggerAtMillis: Long,
    val isEnabled: Boolean,
    val isDaily: Boolean = false,
    val type: String = "GENERAL",
    val targetId: String? = null,
    val deepLink: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)
