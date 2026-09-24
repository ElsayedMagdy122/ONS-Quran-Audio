package dev.sayed.uns.presentation.screens.playlist_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeTrackUiState
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

data class PlaylistDetailUiState(
    val isLoading: Boolean = true,
    val playlist: HomePlaylistUiState? = null,
    val tracks: List<HomeTrackUiState> = emptyList(),
    val currentAudioUrl: String? = null,
    val isAudioPlaying: Boolean = false,
    val errorMessage: String? = null
)

sealed interface PlaylistDetailUiEffect {
    data object NavigateBack : PlaylistDetailUiEffect
}

class PlaylistDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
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

    private fun loadPlaylistData(playlistId: String) {
        tryToCall(
            block = { playlistRepository.getRandomSystemPlaylists(limit = 50).first() },
            onSuccess = { playlists ->
                val playlist = playlists.find { it.id == playlistId } ?: playlists.firstOrNull()
                if (playlist != null) {
                    val trackUiStates = playlist.items.map { item ->
                        item.track.toUiState()
                    }
                    updateState {
                        it.copy(
                            isLoading = false,
                            playlist = playlist.toUiState(),
                            tracks = trackUiStates
                        )
                    }
                } else {
                    updateState { it.copy(isLoading = false, errorMessage = "لم يتم العثور على القائمة") }
                }
            },
            onError = { error ->
                updateState { it.copy(isLoading = false, errorMessage = error.message ?: "حدث خطأ ما") }
            }
        )
    }

    fun onTrackClick(track: HomeTrackUiState) {
        val tracks = screenState.value.tracks
        val startIndex = tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val sources = tracks.map { t ->
            AudioSource.RemoteUrl(
                url = t.audioUrl,
                metadata = AudioMetadata(
                    id = t.id,
                    title = t.title,
                    artist = t.artist,
                    albumId = t.albumId,
                    albumName = t.albumName,
                    imageUrl = t.imageUrl,
                    surahId = t.surahNumber
                )
            )
        }
        if (sources.isNotEmpty()) {
            audioPlayer.play(sources, startIndex)
        } else {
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
    }

    fun onPlayAllClick() {
        screenState.value.tracks.firstOrNull()?.let { onTrackClick(it) }
    }

    fun onShuffleClick() {
        screenState.value.tracks.randomOrNull()?.let { onTrackClick(it) }
    }

    fun onBackClick() {
        sendEffect(PlaylistDetailUiEffect.NavigateBack)
    }
}
