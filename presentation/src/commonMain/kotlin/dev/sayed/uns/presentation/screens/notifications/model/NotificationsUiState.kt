package dev.sayed.uns.presentation.screens.notifications.model

import dev.sayed.uns.entity.NotificationEntity

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationEntity> = emptyList(),
    val showAddBottomSheet: Boolean = false,
    val showBatteryHelpBottomSheet: Boolean = false,
    val showTimePickerWheel: Boolean = false,
    val titleInput: String = "",
    val descriptionInput: String = "",
    val selectedHour12: Int = 12,
    val selectedMinute: Int = 0,
    val isPm: Boolean = false,
    val isDaily: Boolean = false,
    val errorMessage: String? = null
)
