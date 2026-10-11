package dev.sayed.uns.presentation.screens.home

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HomeViewModel(
    private val albumRepository: AlbumRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository,
    private val userRepository: UserRepository
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    init {
        loadHomeData()
        observeUser()
    }

    private fun observeUser() {
        userRepository.currentUserFlow
            .onEach { user ->
                updateState { state ->
                    state.copy(
                        isUserLoggedIn = user != null,
                        userName = user?.name,
                        userProfileImage = user?.profilePictureUrl
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun retry() {
        updateState {
            it.copy(
                error = null,
                isPlaylistsLoading = true,
                isTrendingRecitersLoading = true,
                isRecommendedAlbumsLoading = true,
                isMurattalLoading = true,
                isMujawwadLoading = true
            )
        }
        loadHomeData()
    }

    fun refresh() {
        viewModelScope.launch {
            updateState { it.copy(isRefreshing = true, error = null) }
            delay(500)
            loadHomeData()
            delay(1000)
            updateState { it.copy(isRefreshing = false) }
        }
    }

    private fun loadHomeData() {
        fetchTrendingReciters()
        fetchRecommendedAlbums()
        fetchMurattalAlbums()
        fetchMujawwadAlbums()
        fetchSystemPlaylists()
    }

    private fun fetchMurattalAlbums() {
        tryToCall(
            block = { albumRepository.getMurattalAlbums(limit = 10).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        murattalAlbums = list.map { it.toUiState() },
                        isMurattalLoading = false
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isMurattalLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isMurattalLoading = true) } }
        )
    }

    private fun fetchMujawwadAlbums() {
        tryToCall(
            block = { albumRepository.getMujawwadAlbums(limit = 10).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        mujawwadAlbums = list.map { it.toUiState() },
                        isMujawwadLoading = false
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isMujawwadLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isMujawwadLoading = true) } }
        )
    }

    private fun fetchTrendingReciters() {
        tryToCall(
            block = { reciterRepository.getTrendingReciters(page = 1, pageSize = 10).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        trendingReciters = list.map { it.toUiState() },
                        isTrendingRecitersLoading = false
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isTrendingRecitersLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isTrendingRecitersLoading = true) } }
        )
    }

    private fun fetchRecommendedAlbums() {
        tryToCall(
            block = { albumRepository.getRecommendedAlbums(page = 1, pageSize = 10).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        recommendedAlbums = list.map { it.toUiState() },
                        isRecommendedAlbumsLoading = false
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isRecommendedAlbumsLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isRecommendedAlbumsLoading = true) } }
        )
    }

    private fun fetchSystemPlaylists() {
        tryToCall(
            block = { playlistRepository.getRandomSystemPlaylists(limit = 10).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        playlists = list.map { it.toUiState() },
                        isPlaylistsLoading = false
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isPlaylistsLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = {
                updateState { it.copy(isPlaylistsLoading = true) }
            }
        )
    }
}
