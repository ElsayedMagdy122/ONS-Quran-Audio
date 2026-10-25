package dev.sayed.uns.entity

data class NotificationEntity(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val triggerAtMillis: Long,
    val isEnabled: Boolean = true,
    val isDaily: Boolean = false
)
