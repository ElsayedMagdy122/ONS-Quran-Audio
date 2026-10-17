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
import dev.sayed.uns.repository.DownloadRepository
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
    private val audioPlayer: AudioPlayer,
    private val downloadRepository: DownloadRepository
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
        observeDownloads()
    }

    private fun observeDownloads() {
        downloadRepository.getDownloadedTracks()
            .onEach { downloadsList ->
                val map = downloadsList.associateBy { it.trackId }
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
                    val initialCount = album.surahsCount
                    updateState { state ->
                        state.copy(
                            album = album.toAlbumDetailAlbumUiState(),
                            surahsCount = initialCount,
                            isLoading = false
                        )
                    }
                    if (initialCount <= 0) {
                        viewModelScope.launch {
                            try {
                                val tracks = trackRepository.getTracksByAlbum(albumId, 1, 114).first()
                                if (tracks.isNotEmpty()) {
                                    updateState { it.copy(surahsCount = tracks.size) }
                                }
                            } catch (e: Exception) {
                                // Ignore
                            }
                        }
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
                val albumTracks = trackRepository.getTracksByAlbum(track.albumId, 1, 114).first()
                val sources = albumTracks.map { t ->
                    val localPath = downloadRepository.getValidLocalAudioPath(t.id)
                    val metadata = AudioMetadata(
                        id = t.id,
                        title = t.title,
                        artist = t.album?.reciter?.name ?: track.artist,
                        albumId = t.albumId,
                        albumName = t.album?.title ?: track.albumName,
                        imageUrl = t.album?.coverImageUrl ?: track.imageUrl,
                        surahId = t.surahNumber
                    )
                    if (localPath != null) {
                        AudioSource.LocalFile(path = localPath, metadata = metadata)
                    } else {
                        AudioSource.RemoteUrl(url = t.audioUrl, metadata = metadata)
                    }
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

    private suspend fun playSingle(track: AlbumDetailTrackUiState) {
        val localPath = downloadRepository.getValidLocalAudioPath(track.id)
        val metadata = AudioMetadata(
            id = track.id,
            title = track.title,
            artist = track.artist,
            albumId = track.albumId,
            albumName = track.albumName,
            imageUrl = track.imageUrl,
            surahId = track.surahNumber
        )
        val source = if (localPath != null) {
            AudioSource.LocalFile(path = localPath, metadata = metadata)
        } else {
            AudioSource.RemoteUrl(url = track.audioUrl, metadata = metadata)
        }
        audioPlayer.play(source)
    }

    fun onPlayAllClick() {
        firstLoadedTrack?.let { onTrackClick(it) }
    }

    fun onShuffleClick() {
        viewModelScope.launch {
            try {
                val albumTracks = trackRepository.getTracksByAlbum(screenState.value.albumId, 1, 114).first()
                val sources = albumTracks.map { t ->
                    val localPath = downloadRepository.getValidLocalAudioPath(t.id)
                    val metadata = AudioMetadata(
                        id = t.id,
                        title = t.title,
                        artist = t.album?.reciter?.name ?: "قارئ غير معروف",
                        albumId = t.albumId,
                        albumName = t.album?.title,
                        imageUrl = t.album?.coverImageUrl ?: "",
                        surahId = t.surahNumber
                    )
                    if (localPath != null) {
                        AudioSource.LocalFile(path = localPath, metadata = metadata)
                    } else {
                        AudioSource.RemoteUrl(url = t.audioUrl, metadata = metadata)
                    }
                }.shuffled()
                if (sources.isNotEmpty()) {
                    audioPlayer.play(sources, 0)
                } else {
                    firstLoadedTrack?.let { playSingle(it) }
                }
            } catch (e: Exception) {
                firstLoadedTrack?.let { playSingle(it) }
            }
        }
    }

    fun onBackClick() {
        sendEffect(AlbumDetailUiEffect.NavigateBack)
    }

    fun onDownloadTrackClick(track: AlbumDetailTrackUiState) {
        viewModelScope.launch {
            try {
                val currentDownloaded = screenState.value.downloadedTracksMap[track.id]
                when (currentDownloaded?.status) {
                    dev.sayed.uns.entity.DownloadStatus.DOWNLOADING -> {
                        downloadRepository.pauseDownload(track.id)
                        sendEffect(AlbumDetailUiEffect.ShowMessage("تم إيقاف التحميل مؤقتاً"))
                        return@launch
                    }
                    dev.sayed.uns.entity.DownloadStatus.PAUSED -> {
                        downloadRepository.resumeDownload(track.id)
                        sendEffect(AlbumDetailUiEffect.ShowMessage("جاري استئناف التحميل"))
                        return@launch
                    }
                    dev.sayed.uns.entity.DownloadStatus.COMPLETED -> {
                        sendEffect(AlbumDetailUiEffect.ShowMessage("التلاوة محملة بالفعل"))
                        return@launch
                    }
                    else -> {
                        val surahTrack = dev.sayed.uns.entity.SurahTrack(
                            id = track.id,
                            albumId = track.albumId,
                            surahNumber = track.surahNumber,
                            title = track.title,
                            audioUrl = track.audioUrl,
                            durationMs = track.durationMs,
                            hasVerseTiming = false,
                            verseTimings = null
                        )
                        downloadRepository.downloadTrack(surahTrack)
                        sendEffect(AlbumDetailUiEffect.ShowMessage("بدأ التحميل"))
                    }
                }
            } catch (e: dev.sayed.uns.exception.DownloadException.AlreadyDownloadedException) {
                sendEffect(AlbumDetailUiEffect.ShowMessage("التلاوة محملة بالفعل"))
            } catch (e: dev.sayed.uns.exception.DownloadException.InsufficientStorageException) {
                sendEffect(AlbumDetailUiEffect.ShowMessage("المساحة غير كافية"))
            } catch (e: Exception) {
                sendEffect(AlbumDetailUiEffect.ShowMessage(e.message ?: "فشل بدء التحميل"))
            }
        }
    }

    fun onDownloadAlbumClick() {
        viewModelScope.launch {
            try {
                if (!downloadRepository.canDownloadPlaylist()) {
                    sendEffect(AlbumDetailUiEffect.ShowMessage("تحميل الألبوم كاملاً متاح للمشتركين"))
                    return@launch
                }
                val albumId = screenState.value.albumId
                val tracks = trackRepository.getTracksByAlbum(albumId, 1, 114).first()
                val surahTracks = tracks.map { t ->
                    dev.sayed.uns.entity.SurahTrack(
                        id = t.id,
                        albumId = t.albumId,
                        surahNumber = t.surahNumber,
                        title = t.title,
                        audioUrl = t.audioUrl,
                        durationMs = t.durationMs,
                        hasVerseTiming = false,
                        verseTimings = null,
                        album = t.album
                    )
                }
                downloadRepository.downloadPlaylist(surahTracks)
                sendEffect(AlbumDetailUiEffect.ShowMessage("بدأ تحميل سور الألبوم"))
            } catch (e: dev.sayed.uns.exception.DownloadException.InsufficientStorageException) {
                sendEffect(AlbumDetailUiEffect.ShowMessage("المساحة غير كافية لتحميل الألبوم"))
            } catch (e: Exception) {
                sendEffect(AlbumDetailUiEffect.ShowMessage(e.message ?: "فشل تحميل الألبوم"))
            }
        }
    }
}
