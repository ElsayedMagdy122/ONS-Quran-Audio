package dev.sayed.uns.presentation.screens.insights

sealed interface InsightsUiEffect {
    data object NavigateBack : InsightsUiEffect
    data class NavigateToReciterDetail(val reciterId: String) : InsightsUiEffect
    data object OpenSubscriptionPaywall : InsightsUiEffect
}
