package dev.sayed.uns.presentation.screens.notifications.model

sealed interface NotificationsUiEffect {
    data class ShowSnackbar(val message: String) : NotificationsUiEffect
    data object NavigateBack : NotificationsUiEffect
}
