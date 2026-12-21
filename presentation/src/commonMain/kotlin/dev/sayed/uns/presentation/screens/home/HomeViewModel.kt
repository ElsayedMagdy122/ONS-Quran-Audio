package dev.sayed.uns.presentation.screens.home

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.DownloadRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.NotificationRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HomeViewModel(
    private val albumRepository: AlbumRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val historyRepository: HistoryRepository,
    private val downloadRepository: DownloadRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    init {
        loadHomeData()
        observeUser()
        observeUnreadNotifications()
        observeHistory()
        observePlayerState()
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

    private fun observeHistory() {
        historyRepository.getHistoryTracks()
            .onEach { tracks ->
                val recent = tracks
                    .distinctBy { it.id }
                    .take(MAX_RECENT_TRACKS)
                    .map { it.toUiState() }
                updateState { it.copy(recentTracks = recent) }
            }
            .launchIn(viewModelScope)
    }

    private fun observePlayerState() {
        audioPlayer.playerState
            .onEach { playerState ->
                val currentId = playerState.currentSource?.metadata?.id
                val isPlaying = playerState.status == AudioPlayerStatus.PLAYING
                updateState {
                    it.copy(
                        currentPlayingTrackId = currentId,
                        isAudioPlaying = isPlaying
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onRecentTrackClick(trackId: String) {
        viewModelScope.launch {
            val tracks = screenState.value.recentTracks
            val selectedIndex = tracks.indexOfFirst { it.id == trackId }
            if (selectedIndex == -1) return@launch

            val sources = tracks.map { item ->
                val metadata = AudioMetadata(
                    id = item.id,
                    title = item.title,
                    artist = item.artist,
                    albumName = item.albumName ?: "",
                    imageUrl = item.imageUrl,
                    surahId = item.surahNumber
                )
                val localPath = try {
                    downloadRepository.getValidLocalAudioPath(item.id)
                } catch (_: Exception) {
                    null
                }
                if (localPath != null) {
                    AudioSource.LocalFile(path = localPath, metadata = metadata)
                } else {
                    AudioSource.RemoteUrl(url = item.audioUrl, metadata = metadata)
                }
            }
            audioPlayer.play(sources, selectedIndex)
        }
    }

    fun retry() {
        updateState {
            it.copy(
                error = null,
                isPlaylistsLoading = true,
                isRecommendedRecitersLoading = true,
                isRecommendedAlbumsLoading = true,
                isMurattalLoading = true,
                isMujawwadLoading = true
            )
        }
        loadHomeData()
    }

    fun refresh() {
        viewModelScope.launch {
            updateState {
                it.copy(
                    isRefreshing = true,
                    error = null,
                    isPlaylistsLoading = true,
                    isRecommendedRecitersLoading = true,
                    isRecommendedAlbumsLoading = true,
                    isMurattalLoading = true,
                    isMujawwadLoading = true
                )
            }
            try {
                fetchAllSections()
            } finally {
                updateState {
                    it.copy(
                        isRefreshing = false,
                        isPlaylistsLoading = false,
                        isRecommendedRecitersLoading = false,
                        isRecommendedAlbumsLoading = false,
                        isMurattalLoading = false,
                        isMujawwadLoading = false
                    )
                }
            }
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            fetchAllSections()
        }
    }

    private suspend fun fetchAllSections() {
        coroutineScope {
            awaitAll(
                async { loadRecommendedReciters() },
                async { loadRecommendedAlbums() },
                async { loadMurattalAlbums() },
                async { loadMujawwadAlbums() },
                async { loadSystemPlaylists() }
            )
        }
    }

    private suspend fun loadRecommendedReciters() {
        try {
            val list = reciterRepository.getRecommendedReciters(page = 1, pageSize = SECTION_PAGE_SIZE)
                .first()
                .distinctBy { it.id }
            updateState {
                it.copy(
                    recommendedReciters = list.map { reciter -> reciter.toUiState() },
                    isRecommendedRecitersLoading = false
                )
            }
        } catch (error: Throwable) {
            updateState {
                it.copy(
                    isRecommendedRecitersLoading = false,
                    error = error.message.orEmpty()
                )
            }
        }
    }

    private suspend fun loadRecommendedAlbums() {
        try {
            val list = albumRepository.getRecommendedAlbums(page = 1, pageSize = SECTION_PAGE_SIZE)
                .first()
                .distinctBy { it.id }
            updateState {
                it.copy(
                    recommendedAlbums = list.map { album -> album.toUiState() },
                    isRecommendedAlbumsLoading = false
                )
            }
        } catch (error: Throwable) {
            updateState {
                it.copy(
                    isRecommendedAlbumsLoading = false,
                    error = error.message.orEmpty()
                )
            }
        }
    }

    private suspend fun loadMurattalAlbums() {
        try {
            val list = albumRepository.getMurattalAlbums(limit = SECTION_PAGE_SIZE)
                .first()
                .distinctBy { it.id }
            updateState {
                it.copy(
                    murattalAlbums = list.map { album -> album.toUiState() },
                    isMurattalLoading = false
                )
            }
        } catch (error: Throwable) {
            updateState {
                it.copy(
                    isMurattalLoading = false,
                    error = error.message.orEmpty()
                )
            }
        }
    }

    private suspend fun loadMujawwadAlbums() {
        try {
            val list = albumRepository.getMujawwadAlbums(limit = SECTION_PAGE_SIZE)
                .first()
                .distinctBy { it.id }
            updateState {
                it.copy(
                    mujawwadAlbums = list.map { album -> album.toUiState() },
                    isMujawwadLoading = false
                )
            }
        } catch (error: Throwable) {
            updateState {
                it.copy(
                    isMujawwadLoading = false,
                    error = error.message.orEmpty()
                )
            }
        }
    }

    private suspend fun loadSystemPlaylists() {
        try {
            val list = playlistRepository.getRandomSystemPlaylists(limit = SECTION_PAGE_SIZE)
                .first()
                .distinctBy { it.id }
            updateState {
                it.copy(
                    playlists = list.map { playlist -> playlist.toUiState() },
                    isPlaylistsLoading = false
                )
            }
        } catch (error: Throwable) {
            updateState {
                it.copy(
                    isPlaylistsLoading = false,
                    error = error.message.orEmpty()
                )
            }
        }
    }

    private companion object {
        const val SECTION_PAGE_SIZE = 20
        const val MAX_RECENT_TRACKS = 10
    }
}
