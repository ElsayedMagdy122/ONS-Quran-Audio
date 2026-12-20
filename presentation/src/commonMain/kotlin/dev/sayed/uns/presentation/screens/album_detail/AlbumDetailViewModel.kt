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
import dev.sayed.uns.exception.DownloadException
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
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
    private var currentReciterId: String? = null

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
                val currentAlbumId = screenState.value.albumId
                val albumDownloads = downloadsList.filter { it.albumId == currentAlbumId }
                val activeAlbumDownloadsCount = albumDownloads.count {
                    it.status == dev.sayed.uns.entity.DownloadStatus.DOWNLOADING ||
                            it.status == dev.sayed.uns.entity.DownloadStatus.QUEUED
                }

                val currentIsAlbumDownloading = screenState.value.isAlbumDownloading
                val updatedIsAlbumDownloading = when {
                    activeAlbumDownloadsCount == 0 -> false
                    activeAlbumDownloadsCount > 1 -> true
                    else -> currentIsAlbumDownloading
                }

                updateState { it.copy(downloadedTracksMap = map, isAlbumDownloading = updatedIsAlbumDownloading) }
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

    fun refresh() {
        val albumId = screenState.value.albumId
        if (albumId.isNotEmpty()) {
            viewModelScope.launch {
                updateState { it.copy(isRefreshing = true, errorMessage = null) }
                try {
                    fetchAlbumDetails(albumId)
                    updateState { it.copy(tracksPagingFlow = createTracksPagingFlow(albumId)) }
                } finally {
                    updateState { it.copy(isRefreshing = false) }
                }
            }
        }
    }

    private fun fetchAlbumDetails(albumId: String) {
        tryToCall(
            block = { albumRepository.getAlbumDetails(albumId).first() },
            onSuccess = { album ->
                if (album != null) {
                    currentReciterId = album.reciter?.id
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
                        reciterId = currentReciterId ?: t.album?.reciter?.id,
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
            reciterId = currentReciterId,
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
                        reciterId = currentReciterId ?: t.album?.reciter?.id,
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

    fun toggleBioExpansion() {
        // Toggle bio if available in state
    }

    fun onDownloadTrackClick(track: AlbumDetailTrackUiState) {
        viewModelScope.launch {
            try {
                val downloadedTrack = screenState.value.downloadedTracksMap[track.id]
                if (downloadedTrack?.status == dev.sayed.uns.entity.DownloadStatus.DOWNLOADING ||
                    downloadedTrack?.status == dev.sayed.uns.entity.DownloadStatus.QUEUED
                ) {
                    downloadRepository.cancelDownload(track.id)
                } else if (downloadedTrack?.status == dev.sayed.uns.entity.DownloadStatus.COMPLETED) {
                    downloadRepository.deleteDownload(track.id)
                } else {
                    val albumUi = screenState.value.album
                    val reciterName = albumUi?.reciterName?.takeIf { it.isNotBlank() } ?: track.artist
                    val surahTrack = dev.sayed.uns.entity.SurahTrack(
                        id = track.id,
                        albumId = track.albumId,
                        surahNumber = track.surahNumber,
                        title = track.title,
                        audioUrl = track.audioUrl,
                        durationMs = track.durationMs,
                        hasVerseTiming = false,
                        verseTimings = emptyList(),
                        album = dev.sayed.uns.entity.RecitationAlbum(
                            id = track.albumId,
                            reciterId = "",
                            riwaya = dev.sayed.uns.entity.Riwaya("", ""),
                            title = albumUi?.title ?: track.albumName ?: "مرتل",
                            coverImageUrl = albumUi?.imageUrl ?: "",
                            surahsCount = 114,
                            type = albumUi?.recitationType ?: "",
                            externalId = null,
                            reciter = dev.sayed.uns.entity.Reciter(
                                id = "",
                                name = reciterName,
                                photoUrl = albumUi?.imageUrl ?: "",
                                bio = null,
                                country = null
                            )
                        )
                    )
                    val result = downloadRepository.downloadTrack(surahTrack)
                    result.onFailure { error ->
                        when (error) {
                            is DownloadException.FreeLimitReachedException -> {
                                sendEffect(
                                    AlbumDetailUiEffect.OpenSubscriptionPaywall(
                                        SubscriptionPaywallReason.DOWNLOAD_LIMIT
                                    )
                                )
                            }
                            is DownloadException.PlaylistDownloadNotAllowedException -> {
                                sendEffect(
                                    AlbumDetailUiEffect.OpenSubscriptionPaywall(
                                        SubscriptionPaywallReason.ALBUM_DOWNLOAD
                                    )
                                )
                            }
                            else -> {
                                sendEffect(
                                    AlbumDetailUiEffect.ShowMessage(
                                        error.message ?: "Download failed"
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    fun onDownloadAlbumClick() {
        viewModelScope.launch {
            try {
                val isDownloading = screenState.value.isAlbumDownloading
                if (!isDownloading && !downloadRepository.canDownloadPlaylist()) {
                    sendEffect(
                        AlbumDetailUiEffect.OpenSubscriptionPaywall(
                            SubscriptionPaywallReason.ALBUM_DOWNLOAD
                        )
                    )
                    return@launch
                }
                val albumUi = screenState.value.album
                val reciterName = albumUi?.reciterName ?: ""
                val albumTracks = trackRepository.getTracksByAlbum(screenState.value.albumId, 1, 114).first()
                if (isDownloading) {
                    updateState { it.copy(isAlbumDownloading = false) }
                    downloadRepository.cancelAllDownloads()
                } else {
                    updateState { it.copy(isAlbumDownloading = true) }
                    val tracksWithAlbum = albumTracks.map { track ->
                        if (track.album?.reciter?.name.isNullOrBlank() && albumUi != null) {
                            track.copy(
                                album = dev.sayed.uns.entity.RecitationAlbum(
                                    id = track.albumId,
                                    reciterId = "",
                                    riwaya = dev.sayed.uns.entity.Riwaya("", ""),
                                    title = albumUi.title,
                                    coverImageUrl = albumUi.imageUrl,
                                    surahsCount = 114,
                                    type = albumUi.recitationType,
                                    externalId = null,
                                    reciter = dev.sayed.uns.entity.Reciter(
                                        id = "",
                                        name = reciterName,
                                        photoUrl = albumUi.imageUrl,
                                        bio = null,
                                        country = null
                                    )
                                )
                            )
                        } else track
                    }
                    val result = downloadRepository.downloadPlaylist(tracksWithAlbum)
                    result.onFailure { error ->
                        updateState { it.copy(isAlbumDownloading = false) }
                        if (error is DownloadException.PlaylistDownloadNotAllowedException) {
                            sendEffect(
                                AlbumDetailUiEffect.OpenSubscriptionPaywall(
                                    SubscriptionPaywallReason.ALBUM_DOWNLOAD
                                )
                            )
                        } else {
                            sendEffect(
                                AlbumDetailUiEffect.ShowMessage(error.message ?: "Download failed")
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                updateState { it.copy(isAlbumDownloading = false) }
            }
        }
    }

    fun onDeleteTrackDownloadClick(trackId: String) {
        viewModelScope.launch {
            try {
                downloadRepository.deleteDownload(trackId)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun onBackClick() {
        sendEffect(AlbumDetailUiEffect.NavigateBack)
    }
}
