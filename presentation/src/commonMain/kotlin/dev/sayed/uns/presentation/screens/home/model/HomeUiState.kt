package dev.sayed.uns.presentation.screens.home.model

data class HomeUiState(
    val reciters: List<ReciterUiState> = emptyList(),
    val playlists: List<PlaylistUiState> = emptyList(),
    val albums: List<AlbumUiState> = emptyList(),
    val tracks: List<TrackUiState> = emptyList(),
    val isRecitersLoading: Boolean = true,
    val isPlaylistsLoading: Boolean = true,
    val isAlbumsLoading: Boolean = true,
    val isTracksLoading: Boolean = true,
    val error: String? = null
)

sealed interface HomeUiEffect {
    data class ShowError(val message: String) : HomeUiEffect
}
