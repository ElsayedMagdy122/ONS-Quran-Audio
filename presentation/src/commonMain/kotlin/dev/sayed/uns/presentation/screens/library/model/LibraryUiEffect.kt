package dev.sayed.uns.presentation.screens.library.model

sealed interface LibraryUiEffect {
    data object None : LibraryUiEffect
    data class NavigateToDetail(val title: String) : LibraryUiEffect
    data object OpenSubscriptionPaywall : LibraryUiEffect
}
