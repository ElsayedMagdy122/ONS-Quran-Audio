package dev.sayed.uns.presentation.screens.home

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.PlaybackRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*

class HomeViewModel(
    private val albumRepository: AlbumRepository,
    private val trackRepository: TrackRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository,
    private val playbackRepository: PlaybackRepository,
    private val favoriteRepository: FavoriteRepository
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    init {
        loadHomeData()
        observeRecentlyPlayedTracks()
    }

    fun retry() {
        updateState { it.copy(
            error = null,
            isPlaylistsLoading = true,
            isTrendingRecitersLoading = true,
            isRecommendedAlbumsLoading = true,
            isTrendingTracksLoading = true
        ) }
        loadHomeData()
        observeRecentlyPlayedTracks()
    }

    private fun loadHomeData() {
        fetchTrendingReciters()
        fetchRecommendedAlbums()
        fetchSystemPlaylists()
    }

    private fun observeRecentlyPlayedTracks() {
        playbackRepository.getRecentlyPlayedTracks()
            .onEach { list ->
                updateState { it.copy(
                    trendingTracks = list.map { it.toUiState() },
                    isTrendingTracksLoading = false
                ) }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchTrendingReciters() {
        tryToCall(
            block = { reciterRepository.getTrendingReciters(page = 1, pageSize = 10).first() },
            onSuccess = { list ->
                updateState { it.copy(
                    trendingReciters = list.map { it.toUiState() },
                    isTrendingRecitersLoading = false
                ) }
            },
            onError = { error ->
                updateState { it.copy(
                    isTrendingRecitersLoading = false,
                    error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                ) }
            },
            onStart = { updateState { it.copy(isTrendingRecitersLoading = true) } }
        )
    }

    private fun fetchRecommendedAlbums() {
        tryToCall(
            block = { albumRepository.getRecommendedAlbums(page = 1, pageSize = 10).first() },
            onSuccess = { list ->
                updateState { it.copy(
                    recommendedAlbums = list.map { it.toUiState() },
                    isRecommendedAlbumsLoading = false
                ) }
            },
            onError = { error ->
                updateState { it.copy(
                    isRecommendedAlbumsLoading = false,
                    error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                ) }
            },
            onStart = { updateState { it.copy(isRecommendedAlbumsLoading = true) } }
        )
    }

    private fun fetchSystemPlaylists() {
        tryToCall(
            block = { playlistRepository.getRandomSystemPlaylists(limit = 10).first() },
            onSuccess = { list ->
                updateState { it.copy(
                    playlists = list.map { it.toUiState() },
                    isPlaylistsLoading = false
                ) }
            },
            onError = { error ->
                updateState { it.copy(
                    isPlaylistsLoading = false,
                    error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                ) }
            },
            onStart = {
                updateState { it.copy(isPlaylistsLoading = true) } }
        )
    }
}
