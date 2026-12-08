package dev.sayed.uns.presentation.screens.notifications.model

import dev.sayed.uns.entity.NotificationEntity

enum class NotificationFilter {
    ALL,
    UNREAD
}

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationEntity> = emptyList(),
    val filteredNotifications: List<NotificationEntity> = emptyList(),
    val filter: NotificationFilter = NotificationFilter.ALL,
    val unreadCount: Int = 0,
    val errorMessage: String? = null
)
