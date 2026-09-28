package dev.sayed.uns.presentation.screens.library.model

sealed interface LibraryUiEffect {
    data object None : LibraryUiEffect
    data object NavigateToListDetail : LibraryUiEffect
}
