package dev.sayed.uns.presentation.screens.home.model

data class HomeUiState(
    // Sections
    val recentTracks: List<HomeTrackUiState> = emptyList(),
    val recommendedReciters: List<HomeReciterUiState> = emptyList(),
    val recommendedAlbums: List<HomeAlbumUiState> = emptyList(),
    val murattalAlbums: List<HomeAlbumUiState> = emptyList(),
    val mujawwadAlbums: List<HomeAlbumUiState> = emptyList(),
    val playlists: List<HomePlaylistUiState> = emptyList(),

    // Playback state for Continue Listening
    val currentPlayingTrackId: String? = null,
    val isAudioPlaying: Boolean = false,

    // Loading states per section
    val isRecommendedRecitersLoading: Boolean = true,
    val isRecommendedAlbumsLoading: Boolean = true,
    val isMurattalLoading: Boolean = true,
    val isMujawwadLoading: Boolean = true,
    val isPlaylistsLoading: Boolean = true,
    val isRefreshing: Boolean = false,

    // User state
    val isUserLoggedIn: Boolean = false,
    val userName: String? = null,
    val userProfileImage: String? = null,
    val unreadNotificationsCount: Int = 0,

    val error: String? = null
)

sealed interface HomeUiEffect {
    data class ShowError(val message: String) : HomeUiEffect
}
