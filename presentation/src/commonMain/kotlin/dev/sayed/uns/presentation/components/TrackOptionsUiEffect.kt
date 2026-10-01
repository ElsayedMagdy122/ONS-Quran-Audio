package dev.sayed.uns.presentation.components

sealed interface TrackOptionsUiEffect {
    data class ShowSnackbar(val message: String) : TrackOptionsUiEffect
}
