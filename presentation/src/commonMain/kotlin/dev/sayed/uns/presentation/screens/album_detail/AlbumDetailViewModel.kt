package dev.sayed.uns.presentation.screens.album_detail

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
import dev.sayed.uns.presentation.screens.album_detail.mapper.toAlbumDetailAlbumUiState
import dev.sayed.uns.presentation.screens.album_detail.mapper.toAlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiEffect
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiState
import dev.sayed.uns.presentation.utils.paging.createPagingFlow
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class AlbumDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val albumRepository: AlbumRepository,
    private val trackRepository: TrackRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<AlbumDetailUiState, AlbumDetailUiEffect>(AlbumDetailUiState()) {

    private var firstLoadedTrack: AlbumDetailTrackUiState? = null

    init {
        val route: Route.AlbumDetail? = try {
            savedStateHandle.toRoute<Route.AlbumDetail>()
        } catch (e: Exception) {
            null
        }
        val albumId = route?.albumId ?: savedStateHandle.get<String>("albumId") ?: ""
        if (albumId.isNotEmpty()) {
            loadAlbumData(albumId)
        }

        observeAudioPlayerState()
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

    fun loadAlbumData(albumId: String) {
        updateState {
            it.copy(
                albumId = albumId,
                isLoading = true,
                errorMessage = null,
                tracksPagingFlow = createTracksPagingFlow(albumId)
            )
        }
        fetchAlbumDetails(albumId)
    }

    private fun fetchAlbumDetails(albumId: String) {
        tryToCall(
            block = { albumRepository.getAlbumDetails(albumId).first() },
            onSuccess = { album ->
                if (album != null) {
                    updateState { state ->
                        state.copy(
                            album = album.toAlbumDetailAlbumUiState(),
                            surahsCount = album.surahsCount,
                            isLoading = false
                        )
                    }
                } else {
                    updateState { it.copy(isLoading = false, errorMessage = "لم يتم العثور على الألبوم") }
                }
            },
            onError = { error ->
                updateState { it.copy(isLoading = false, errorMessage = error.message ?: "حدث خطأ ما") }
            }
        )
    }

    private fun createTracksPagingFlow(albumId: String): Flow<PagingData<AlbumDetailTrackUiState>> {
        return createPagingFlow(
            pageSize = 20,
            fetchData = { page, size -> trackRepository.getTracksByAlbum(albumId, page, size).first() },
            mapToUiState = { track -> track.toAlbumDetailTrackUiState() },
            onPageLoaded = { page, tracks ->
                if (page == 1 && tracks.isNotEmpty()) {
                    firstLoadedTrack = tracks.first().toAlbumDetailTrackUiState()
                }
            }
        )
    }

    fun onTrackClick(track: AlbumDetailTrackUiState) {
        viewModelScope.launch {
            try {
                val albumTracks = trackRepository.getTracksByAlbum(track.albumId, 1, 100).first()
                val sources = albumTracks.map { t ->
                    AudioSource.RemoteUrl(
                        url = t.audioUrl,
                        metadata = AudioMetadata(
                            id = t.id,
                            title = t.title,
                            artist = t.album?.reciter?.name ?: track.artist,
                            albumId = t.albumId,
                            albumName = t.album?.titleArabic ?: track.albumName,
                            imageUrl = t.album?.coverImageUrl ?: track.imageUrl,
                            surahId = t.surahNumber
                        )
                    )
                }
                val startIndex = sources.indexOfFirst { it.metadata.id == track.id }.coerceAtLeast(0)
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
        firstLoadedTrack?.let { onTrackClick(it) }
    }

    fun onShuffleClick() {
        firstLoadedTrack?.let { onTrackClick(it) }
    }

    fun onBackClick() {
        sendEffect(AlbumDetailUiEffect.NavigateBack)
    }
}
