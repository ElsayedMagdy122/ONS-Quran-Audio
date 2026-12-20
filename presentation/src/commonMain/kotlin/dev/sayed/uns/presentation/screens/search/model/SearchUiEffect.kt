package dev.sayed.uns.presentation.screens.search.model

sealed interface SearchUiEffect {
    data object HideKeyboard : SearchUiEffect
    data class NavigateToTrack(val trackId: String) : SearchUiEffect
    data class NavigateToAlbum(val albumId: String) : SearchUiEffect
    data class NavigateToReciter(val reciterId: String) : SearchUiEffect
}
