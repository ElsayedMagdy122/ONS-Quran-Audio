package dev.sayed.uns.presentation.screens.home.model

data class HomeUiState(
    // Sections
    val recommendedReciters: List<HomeReciterUiState> = emptyList(),
    val mujawwadReciters: List<HomeReciterUiState> = emptyList(),
    val recommendedAlbums: List<HomeAlbumUiState> = emptyList(),
    val mostPlayedAlbums: List<HomeAlbumUiState> = emptyList(),
    val murattalAlbums: List<HomeAlbumUiState> = emptyList(),
    val mujawwadAlbums: List<HomeAlbumUiState> = emptyList(),
    val playlists: List<HomePlaylistUiState> = emptyList(),

    // Loading states per section
    val isRecommendedRecitersLoading: Boolean = true,
    val isMujawwadRecitersLoading: Boolean = true,
    val isRecommendedAlbumsLoading: Boolean = true,
    val isMostPlayedAlbumsLoading: Boolean = true,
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
