package dev.sayed.uns.presentation.screens.playlist_detail.model

sealed interface PlaylistDetailUiEffect {
    data object NavigateBack : PlaylistDetailUiEffect
}
