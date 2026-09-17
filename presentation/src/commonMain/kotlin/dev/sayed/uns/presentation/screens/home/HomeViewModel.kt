package dev.sayed.uns.presentation.screens.home

import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*

class HomeViewModel(
    private val albumRepository: AlbumRepository,
    private val trackRepository: TrackRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository,
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        fetchTrendingReciters()
        fetchRecommendedAlbums()
        fetchTrendingTracks()
        fetchSystemPlaylists()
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
            onError = { updateState { it.copy(isTrendingRecitersLoading = false) } },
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
            onError = { updateState { it.copy(isRecommendedAlbumsLoading = false) } },
            onStart = { updateState { it.copy(isRecommendedAlbumsLoading = true) } }
        )
    }

    private fun fetchTrendingTracks() {
        tryToCall(
            block = { trackRepository.getTrendingTracks(page = 1, pageSize = 10).first() },
            onSuccess = { list ->
                updateState { it.copy(
                    trendingTracks = list.map { it.toUiState() },
                    isTrendingTracksLoading = false
                ) }
            },
            onError = { updateState { it.copy(isTrendingTracksLoading = false) } },
            onStart = { updateState { it.copy(isTrendingTracksLoading = true) } }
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
            onError = {
                updateState { it.copy(isPlaylistsLoading = false) } },
            onStart = {
                updateState { it.copy(isPlaylistsLoading = true) } }
        )
    }
}
