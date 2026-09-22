package dev.sayed.uns.presentation.screens.album_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiEffect
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiState
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AlbumDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val albumRepository: AlbumRepository,
    private val trackRepository: TrackRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<AlbumDetailUiState, AlbumDetailUiEffect>(AlbumDetailUiState()) {

    private var firstLoadedTrack: TrackUiState? = null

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
                            album = album.toUiState(),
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

    private fun createTracksPagingFlow(albumId: String): Flow<PagingData<TrackUiState>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                object : PagingSource<Int, TrackUiState>() {
                    override fun getRefreshKey(state: PagingState<Int, TrackUiState>): Int? = null

                    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TrackUiState> {
                        val page = params.key ?: 1
                        return try {
                            val tracks = trackRepository.getTracksByAlbum(
                                albumId = albumId,
                                page = page,
                                pageSize = params.loadSize
                            ).first()

                            val uiTracks = tracks.map { it.toUiState() }

                            if (page == 1 && uiTracks.isNotEmpty()) {
                                firstLoadedTrack = uiTracks.first()
                            }

                            LoadResult.Page(
                                data = uiTracks,
                                prevKey = if (page == 1) null else page - 1,
                                nextKey = if (tracks.isEmpty()) null else page + 1
                            )
                        } catch (t: Throwable) {
                            LoadResult.Error(t)
                        }
                    }
                }
            }
        ).flow.cachedIn(viewModelScope)
    }

    fun onTrackClick(track: TrackUiState) {
        audioPlayer.play(
            AudioSource.RemoteUrl(
                url = track.audioUrl,
                metadata = AudioMetadata(
                    title = track.title,
                    artist = track.artist,
                    albumId = track.albumId,
                    imageUrl = track.imageUrl,
                    surahId = track.surahNumber,
                    verseTimings = track.verseTimings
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
