package dev.sayed.uns.presentation.screens.playlist_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.album_detail.mapper.toAlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailAlbumUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.playlist_detail.model.PlaylistDetailUiEffect
import dev.sayed.uns.presentation.screens.playlist_detail.model.PlaylistDetailUiState
import dev.sayed.uns.presentation.utils.paging.createPagingFlow
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class PlaylistDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val downloadRepository: DownloadRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<PlaylistDetailUiState, PlaylistDetailUiEffect>(PlaylistDetailUiState()) {

    init {
        val route: Route.PlaylistDetail? = try {
            savedStateHandle.toRoute<Route.PlaylistDetail>()
        } catch (e: Exception) {
            null
        }
        val playlistId = route?.playlistId ?: savedStateHandle.get<String>("playlistId") ?: ""
        if (playlistId.isNotEmpty()) {
            loadPlaylistData(playlistId)
        }
        observeAudioPlayerState()
        observeDownloadedTracks()
    }

    private fun observeDownloadedTracks() {
        downloadRepository.getDownloadedTracks()
            .onEach { list ->
                val map = list.associateBy { it.trackId }
                updateState { it.copy(downloadedTracksMap = map) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeAudioPlayerState() {
        audioPlayer.playerState
            .onEach { playerState ->
                val currentUrl = when (val source = playerState.currentSource) {
                    is AudioSource.RemoteUrl -> source.url
                    is AudioSource.LocalFile -> source.path
                    is AudioSource.LocalResource -> source.name
                    null -> null
                }
                val isPlaying = playerState.status == AudioPlayerStatus.PLAYING
                updateState {
                    it.copy(
                        currentAudioUrl = currentUrl,
                        isAudioPlaying = isPlaying
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun loadPlaylistData(playlistId: String) {
        updateState {
            it.copy(
                playlistId = playlistId,
                isLoading = true,
                errorMessage = null,
                tracksPagingFlow = createTracksPagingFlow(playlistId)
            )
        }
        fetchPlaylistDetails(playlistId)
    }

    fun refresh() {
        val playlistId = screenState.value.playlistId
        if (playlistId.isNotEmpty()) {
            viewModelScope.launch {
                updateState { it.copy(isRefreshing = true, errorMessage = null) }
                try {
                    fetchPlaylistDetails(playlistId)
                    updateState { it.copy(tracksPagingFlow = createTracksPagingFlow(playlistId)) }
                } finally {
                    updateState { it.copy(isRefreshing = false) }
                }
            }
        }
    }

    private fun fetchPlaylistDetails(playlistId: String) {
        tryToCall(
            block = { playlistRepository.getPlaylistDetails(playlistId).first() },
            onSuccess = { playlist ->
                if (playlist != null) {
                    val albumUiState = AlbumDetailAlbumUiState(
                        id = playlist.id,
                        title = playlist.title,
                        imageUrl = playlist.coverImageUrl ?: "",
                        reciterName = playlist.description ?: "قائمة مميزة",
                        riwayaName = "",
                        recitationType = ""
                    )
                    updateState { state ->
                        state.copy(
                            playlist = albumUiState,
                            surahsCount = playlist.items.size,
                            isLoading = false
                        )
                    }
                } else {
                    updateState {
                        it.copy(
                            isLoading = false,
                            errorMessage = "لم يتم العثور على القائمة"
                        )
                    }
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "حدث خطأ ما"
                    )
                }
            }
        )
    }

    private fun createTracksPagingFlow(playlistId: String): Flow<PagingData<AlbumDetailTrackUiState>> {
        return createPagingFlow(
            pageSize = 20,
            fetchData = { page, size ->
                playlistRepository.getTracksByPlaylist(
                    playlistId,
                    page,
                    size
                ).first()
            },
            mapToUiState = { track -> track.toAlbumDetailTrackUiState() },
            onPageLoaded = { page, tracks ->
                if (page == 1 && tracks.isNotEmpty()) {
                    updateState {
                        it.copy(
                            firstLoadedTrack = tracks.first().toAlbumDetailTrackUiState()
                        )
                    }
                }
            }
        )
    }

    fun onTrackClick(track: AlbumDetailTrackUiState) {
        viewModelScope.launch {
            try {
                val playlistTracks =
                    playlistRepository.getTracksByPlaylist(screenState.value.playlistId, 1, 100)
                        .first()
                val sources = playlistTracks.map { t ->
                    AudioSource.RemoteUrl(
                        url = t.audioUrl,
                        metadata = AudioMetadata(
                            id = t.id,
                            title = t.title,
                            artist = t.album?.reciter?.name ?: track.artist,
                            albumId = t.albumId,
                            albumName = t.album?.title ?: track.albumName,
                            imageUrl = t.album?.coverImageUrl ?: track.imageUrl,
                            surahId = t.surahNumber
                        )
                    )
                }
                val startIndex =
                    sources.indexOfFirst { it.metadata.id == track.id }.coerceAtLeast(0)
                if (sources.isNotEmpty()) {
                    audioPlayer.play(sources, startIndex)
                } else {
                    playSingle(track)
                }
            } catch (e: Exception) {
                playSingle(track)
            }
        }
    }

    private fun playSingle(track: AlbumDetailTrackUiState) {
        audioPlayer.play(
            AudioSource.RemoteUrl(
                url = track.audioUrl,
                metadata = AudioMetadata(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    albumId = track.albumId,
                    albumName = track.albumName,
                    imageUrl = track.imageUrl,
                    surahId = track.surahNumber
                )
            )
        )
    }

    fun onPlayAllClick() {
        screenState.value.firstLoadedTrack?.let { onTrackClick(it) }
    }

    fun onShuffleClick() {
        viewModelScope.launch {
            try {
                val playlistTracks = playlistRepository.getTracksByPlaylist(screenState.value.playlistId, 1, 100).first()
                val sources = playlistTracks.map { t ->
                    AudioSource.RemoteUrl(
                        url = t.audioUrl,
                        metadata = AudioMetadata(
                            id = t.id,
                            title = t.title,
                            artist = t.album?.reciter?.name ?: "قائمة مميزة",
                            albumId = t.albumId,
                            albumName = t.album?.title,
                            imageUrl = t.album?.coverImageUrl ?: "",
                            surahId = t.surahNumber
                        )
                    )
                }.shuffled()
                if (sources.isNotEmpty()) {
                    audioPlayer.play(sources, 0)
                } else {
                    screenState.value.firstLoadedTrack?.let { playSingle(it) }
                }
            } catch (e: Exception) {
                screenState.value.firstLoadedTrack?.let { playSingle(it) }
            }
        }
    }

    fun onBackClick() {
        sendEffect(PlaylistDetailUiEffect.NavigateBack)
    }
}
