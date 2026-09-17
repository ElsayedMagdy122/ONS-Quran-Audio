package dev.sayed.uns.presentation.screens.home.model

data class HomeUiState(
    // Sections
    val trendingReciters: List<ReciterUiState> = emptyList(),
    val recommendedAlbums: List<AlbumUiState> = emptyList(),
    val trendingTracks: List<TrackUiState> = emptyList(),
    val playlists: List<PlaylistUiState> = emptyList(),

    // Loading states per section
    val isTrendingRecitersLoading: Boolean = true,
    val isRecommendedAlbumsLoading: Boolean = true,
    val isTrendingTracksLoading: Boolean = true,
    val isPlaylistsLoading: Boolean = true,

    val error: String? = null
)

sealed interface HomeUiEffect {
    data class ShowError(val message: String) : HomeUiEffect
}
