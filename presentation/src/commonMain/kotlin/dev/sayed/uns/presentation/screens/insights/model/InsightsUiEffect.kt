package dev.sayed.uns.presentation.screens.insights.model

sealed interface InsightsUiEffect {
    data object NavigateBack : InsightsUiEffect
    data class ShowSnackbar(val message: String) : InsightsUiEffect
}
