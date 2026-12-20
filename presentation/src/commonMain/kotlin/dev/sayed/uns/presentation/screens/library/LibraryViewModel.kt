package dev.sayed.uns.presentation.screens.library

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.library.model.LibraryItemUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryListUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryUiEffect
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import dev.sayed.uns.repository.DownloadRepository
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.SubscriptionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

interface LibraryInteractionListener {
    fun onListsViewAllClick()
    fun onPlaylistClick(playlistId: String, playlistTitle: String)
    fun onFavoritesViewAllClick()
    fun onHistoryViewAllClick()
    fun onDownloadsViewAllClick()
    fun onAddListClick()
    fun onDismissCreateListBottomSheet()
    fun onListValueChange(name: String)
    fun onSubmitCreateListClick()
    fun onTrackClick(trackId: String)
    fun onDeleteDownload(trackId: String)
    fun onDeleteConfirm()
    fun onDeleteDismiss()
}

class LibraryViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val historyRepository: HistoryRepository,
    private val playlistRepository: PlaylistRepository,
    private val downloadRepository: DownloadRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<LibraryUiState, LibraryUiEffect>(LibraryUiState()), LibraryInteractionListener {

    init {
        observeFavorites()
        observeHistory()
        observeDownloads()
        observeCustomPlaylists()
        observePlayerState()
    }

    private fun observePlayerState() {
        audioPlayer.playerState
            .onEach { playerState ->
                val currentId = playerState.currentSource?.metadata?.id
                val isPlaying = playerState.status == AudioPlayerStatus.PLAYING
                updateState {
                    it.copy(
                        currentPlayingTrackId = currentId,
                        isPlaying = isPlaying
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeFavorites() {
        favoriteRepository.getFavoriteTracks()
            .onEach { tracks ->
                val uiItems = tracks.map { track ->
                    LibraryItemUiState(
                        id = track.id,
                        title = track.title,
                        subtitle = track.album?.reciter?.name ?: "",
                        durationOrInfo = formatDuration(track.durationMs),
                        surahNumber = track.surahNumber,
                        audioUrl = track.audioUrl,
                        albumId = track.albumId,
                        imageUrl = track.album?.coverImageUrl ?: track.album?.reciter?.photoUrl
                    )
                }
                updateState { it.copy(favorites = uiItems) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeHistory() {
        historyRepository.getHistoryTracks()
            .onEach { tracks ->
                val uiItems = tracks.map { track ->
                    LibraryItemUiState(
                        id = track.id,
                        title = track.title,
                        subtitle = track.album?.reciter?.name ?: "",
                        durationOrInfo = formatDuration(track.durationMs),
                        surahNumber = track.surahNumber,
                        audioUrl = track.audioUrl,
                        albumId = track.albumId,
                        imageUrl = track.album?.coverImageUrl ?: track.album?.reciter?.photoUrl
                    )
                }
                updateState { it.copy(history = uiItems) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeDownloads() {
        downloadRepository.getDownloadedTracks()
            .onEach { tracks ->
                val uiItems = tracks.map { track ->
                    LibraryItemUiState(
                        id = track.trackId,
                        title = track.title,
                        subtitle = track.reciterName,
                        durationOrInfo = track.albumName ?: "مرتل",
                        surahNumber = track.surahNumber,
                        audioUrl = track.audioUrl,
                        albumId = track.albumId,
                        imageUrl = track.imageUrl
                    )
                }
                updateState { it.copy(downloads = uiItems) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeCustomPlaylists() {
        playlistRepository.getCustomPlaylists()
            .onEach { playlists ->
                val lists = playlists.map { playlist ->
                    LibraryListUiState(
                        id = playlist.id,
                        title = playlist.title,
                        itemCount = playlist.items.size,
                        imageUrl = playlist.coverImageUrl
                    )
                }
                updateState { it.copy(lists = lists) }
            }
            .launchIn(viewModelScope)
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "${minutes}:${seconds.toString().padStart(2, '0')}"
    }

    override fun onListsViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("Watchlist"))
    }

    override fun onPlaylistClick(playlistId: String, playlistTitle: String) {
        sendEffect(LibraryUiEffect.NavigateToDetail("Custom:$playlistId:$playlistTitle"))
    }

    override fun onFavoritesViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("Favorites"))
    }

    override fun onHistoryViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("History"))
    }

    override fun onDownloadsViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("Downloads"))
    }

    override fun onDeleteDownload(trackId: String) {
        updateState { it.copy(showDeleteConfirmDialog = true, trackIdPendingDelete = trackId) }
    }

    override fun onDeleteConfirm() {
        val trackId = screenState.value.trackIdPendingDelete ?: return
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
        viewModelScope.launch {
            try {
                downloadRepository.deleteDownload(trackId)
            } catch (_: Exception) {
            }
        }
    }

    override fun onDeleteDismiss() {
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
    }

    override fun onAddListClick() {
        val isSubscribed = subscriptionRepository.isSubscribed.value
        val currentListsCount = screenState.value.lists.size
        if (!isSubscribed && currentListsCount >= 1) {
            sendEffect(LibraryUiEffect.OpenSubscriptionPaywall)
        } else {
            updateState { it.copy(showCreateListBottomSheet = true, listName = "") }
        }
    }

    override fun onDismissCreateListBottomSheet() {
        updateState { it.copy(showCreateListBottomSheet = false) }
    }

    override fun onListValueChange(name: String) {
        updateState { it.copy(listName = name) }
    }

    override fun onSubmitCreateListClick() {
        val name = screenState.value.listName.trim()
        if (name.isNotEmpty()) {
            viewModelScope.launch {
                val isSubscribed = subscriptionRepository.isSubscribed.value
                val currentListsCount = playlistRepository.getCustomPlaylists().first().size
                if (!isSubscribed && currentListsCount >= 1) {
                    updateState { it.copy(showCreateListBottomSheet = false, listName = "") }
                    sendEffect(LibraryUiEffect.OpenSubscriptionPaywall)
                    return@launch
                }
                playlistRepository.createCustomPlaylist(name)
                updateState {
                    it.copy(
                        showCreateListBottomSheet = false,
                        listName = "",
                        showSnackBar = true,
                        snackMessageId = "New list created successfully."
                    )
                }
            }
        }
    }

    override fun onTrackClick(trackId: String) {
        viewModelScope.launch {
            val list = when {
                screenState.value.favorites.any { it.id == trackId } -> screenState.value.favorites
                screenState.value.history.any { it.id == trackId } -> screenState.value.history
                screenState.value.downloads.any { it.id == trackId } -> screenState.value.downloads
                else -> emptyList()
            }

            val selectedIndex = list.indexOfFirst { it.id == trackId }
            if (selectedIndex != -1) {
                val sources = list.map { item ->
                    val metadata = AudioMetadata(
                        id = item.id,
                        title = item.title,
                        artist = item.subtitle,
                        albumName = item.durationOrInfo,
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
    }
}
