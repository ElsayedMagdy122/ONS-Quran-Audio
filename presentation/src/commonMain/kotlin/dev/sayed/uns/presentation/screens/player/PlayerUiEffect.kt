package dev.sayed.uns.presentation.screens.player

sealed interface PlayerUiEffect {
    data class ShowError(val message: String) : PlayerUiEffect
    data class ShowSnackbar(val message: String) : PlayerUiEffect
    data object NavigateBack : PlayerUiEffect
    data object ExpandLyrics : PlayerUiEffect
    data object OpenSubscriptionPaywall : PlayerUiEffect
}