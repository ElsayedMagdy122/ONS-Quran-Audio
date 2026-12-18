package dev.sayed.uns.presentation.screens.home

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.NotificationRepository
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
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    init {
        loadHomeData()
        observeUser()
        observeUnreadNotifications()
    }

    private fun observeUnreadNotifications() {
        notificationRepository.getUnreadCount()
            .onEach { count ->
                updateState { it.copy(unreadNotificationsCount = count) }
            }
            .launchIn(viewModelScope)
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
                isRecommendedRecitersLoading = true,
                isRecommendedAlbumsLoading = true,
                isMostPlayedAlbumsLoading = true,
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
        fetchRecommendedReciters()
        fetchMujawwadReciters()
        fetchRecommendedAlbums()
        fetchMostPlayedAlbums()
        fetchMurattalAlbums()
        fetchMujawwadAlbums()
        fetchSystemPlaylists()
    }

    private fun fetchMostPlayedAlbums() {
        tryToCall(
            block = { albumRepository.getRecommendedAlbums(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                updateState {
                    it.copy(
                        mostPlayedAlbums = list.map { item -> item.toUiState() },
                        isMostPlayedAlbumsLoading = false
                    )
                }
            },
            onError = { _ ->
                updateState {
                    it.copy(
                        isMostPlayedAlbumsLoading = false
                    )
                }
            },
            onStart = { updateState { it.copy(isMostPlayedAlbumsLoading = true) } }
        )
    }

    private fun fetchMujawwadReciters() {
        println("UNS_DEBUG: HomeViewModel - fetching mujawwad reciters...")
        tryToCall(
            block = { reciterRepository.getMujawwadReciters(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - mujawwad reciters success, count: ${list.size}")
                updateState {
                    it.copy(
                        mujawwadReciters = list.map { it.toUiState() },
                        isMujawwadRecitersLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - mujawwad reciters error: ${error.message}")
                error.printStackTrace()
                updateState {
                    it.copy(
                        isMujawwadRecitersLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isMujawwadRecitersLoading = true) } }
        )
    }

    private fun fetchMurattalAlbums() {
        println("UNS_DEBUG: HomeViewModel - fetching murattal albums...")
        tryToCall(
            block = { albumRepository.getMurattalAlbums(limit = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - murattal albums success, count: ${list.size}")
                updateState {
                    it.copy(
                        murattalAlbums = list.map { it.toUiState() },
                        isMurattalLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - murattal albums error: ${error.message}")
                error.printStackTrace()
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
        println("UNS_DEBUG: HomeViewModel - fetching mujawwad albums...")
        tryToCall(
            block = { albumRepository.getMujawwadAlbums(limit = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - mujawwad albums success, count: ${list.size}")
                updateState {
                    it.copy(
                        mujawwadAlbums = list.map { it.toUiState() },
                        isMujawwadLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - mujawwad albums error: ${error.message}")
                error.printStackTrace()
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

    private fun fetchRecommendedReciters() {
        println("UNS_DEBUG: HomeViewModel - fetching recommended reciters...")
        tryToCall(
            block = { reciterRepository.getRecommendedReciters(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - recommended reciters success, count: ${list.size}")
                updateState {
                    it.copy(
                        recommendedReciters = list.map { it.toUiState() },
                        isRecommendedRecitersLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - recommended reciters error: ${error.message}")
                error.printStackTrace()
                updateState {
                    it.copy(
                        isRecommendedRecitersLoading = false,
                        error = error.message ?: "حدث خطأ في الاتصال بالشبكة"
                    )
                }
            },
            onStart = { updateState { it.copy(isRecommendedRecitersLoading = true) } }
        )
    }

    private fun fetchRecommendedAlbums() {
        println("UNS_DEBUG: HomeViewModel - fetching recommended albums...")
        tryToCall(
            block = { albumRepository.getRecommendedAlbums(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - recommended albums success, count: ${list.size}")
                updateState {
                    it.copy(
                        recommendedAlbums = list.map { it.toUiState() },
                        isRecommendedAlbumsLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - recommended albums error: ${error.message}")
                error.printStackTrace()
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
        println("UNS_DEBUG: HomeViewModel - fetching system playlists...")
        tryToCall(
            block = { playlistRepository.getRandomSystemPlaylists(limit = 20).first() },
            onSuccess = { list ->
                println("UNS_DEBUG: HomeViewModel - system playlists success, count: ${list.size}")
                updateState {
                    it.copy(
                        playlists = list.map { it.toUiState() },
                        isPlaylistsLoading = false
                    )
                }
            },
            onError = { error ->
                println("UNS_DEBUG: HomeViewModel - system playlists error: ${error.message}")
                error.printStackTrace()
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
