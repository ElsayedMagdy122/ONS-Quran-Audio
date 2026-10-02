package dev.sayed.uns.presentation.screens.section_detail

sealed interface SectionDetailUiEffect {
    data object NavigateBack : SectionDetailUiEffect
    data class NavigateToAlbum(val albumId: String) : SectionDetailUiEffect
    data class NavigateToReciter(val reciterId: String) : SectionDetailUiEffect
    data class NavigateToPlaylist(val playlistId: String) : SectionDetailUiEffect
}
