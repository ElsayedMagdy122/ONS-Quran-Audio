package dev.sayed.uns.presentation.screens.notifications.model

sealed interface NotificationsUiEffect {
    data class ShowSnackbar(val message: String) : NotificationsUiEffect
    data object NavigateBack : NotificationsUiEffect
    data class NavigateToReciter(val reciterId: String) : NotificationsUiEffect
    data object NavigateToRadio : NotificationsUiEffect
    data class NavigateToUrl(val url: String) : NotificationsUiEffect
}
