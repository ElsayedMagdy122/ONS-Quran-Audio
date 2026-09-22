package dev.sayed.uns.presentation.screens.home.model

data class HomeUiState(
    // Sections
    val trendingReciters: List<HomeReciterUiState> = emptyList(),
    val recommendedAlbums: List<HomeAlbumUiState> = emptyList(),
    val trendingTracks: List<HomeTrackUiState> = emptyList(),
    val playlists: List<HomePlaylistUiState> = emptyList(),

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
