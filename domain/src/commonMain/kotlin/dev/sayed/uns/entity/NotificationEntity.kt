package dev.sayed.uns.entity

enum class NotificationType {
    GENERAL,
    NEW_RECITER,
    NEW_RADIO,
    APP_UPDATE
}

data class NotificationEntity(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val triggerAtMillis: Long = 0L,
    val isEnabled: Boolean = true,
    val isDaily: Boolean = false,
    val type: NotificationType = NotificationType.GENERAL,
    val targetId: String? = null,
    val deepLink: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)
