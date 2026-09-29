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
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

interface LibraryInteractionListener {
    fun onListsViewAllClick()
    fun onFavoritesViewAllClick()
    fun onHistoryViewAllClick()
    fun onAddListClick()
    fun onDismissCreateListBottomSheet()
    fun onListValueChange(name: String)
    fun onSubmitCreateListClick()
    fun onTrackClick(trackId: String)
}

class LibraryViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val historyRepository: HistoryRepository,
    private val playlistRepository: PlaylistRepository,
    private val audioPlayer: AudioPlayer
) : BaseViewModel<LibraryUiState, LibraryUiEffect>(LibraryUiState()), LibraryInteractionListener {

    init {
        observeFavorites()
        observeHistory()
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
                        title = track.titleArabic.ifEmpty { track.titleEnglish },
                        subtitle = track.album?.reciter?.nameArabic ?: "",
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
                        title = track.titleArabic.ifEmpty { track.titleEnglish },
                        subtitle = track.album?.reciter?.nameArabic ?: "",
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

    override fun onFavoritesViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("Favorites"))
    }

    override fun onHistoryViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToDetail("History"))
    }

    override fun onAddListClick() {
        updateState { it.copy(showCreateListBottomSheet = true, listName = "") }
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
        val item = (screenState.value.favorites + screenState.value.history).find { it.id == trackId }
        if (item != null && item.audioUrl.isNotEmpty()) {
            audioPlayer.play(
                AudioSource.RemoteUrl(
                    url = item.audioUrl,
                    metadata = AudioMetadata(
                        id = item.id,
                        title = item.title,
                        artist = item.subtitle,
                        albumId = item.albumId,
                        albumName = item.subtitle,
                        imageUrl = item.imageUrl ?: "",
                        surahId = item.surahNumber
                    )
                )
            )
        }
    }
}
