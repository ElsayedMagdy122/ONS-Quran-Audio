package dev.sayed.uns.presentation.screens.album_detail.model

sealed interface AlbumDetailUiEffect {
    data object NavigateBack : AlbumDetailUiEffect
    data class ShowMessage(val message: String) : AlbumDetailUiEffect
}
