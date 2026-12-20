package dev.sayed.uns.presentation.screens.notifications.model

enum class NotificationMessage {
    MARKED_ALL_READ,
    CLEARED_ALL,
    DELETED,
    DELETE_FAILED
}

sealed interface NotificationsUiEffect {
    data class ShowMessage(val message: NotificationMessage) : NotificationsUiEffect
    data object NavigateBack : NotificationsUiEffect
    data class NavigateToReciter(val reciterId: String) : NotificationsUiEffect
    data object NavigateToRadio : NotificationsUiEffect
    data class NavigateToUrl(val url: String) : NotificationsUiEffect
}
