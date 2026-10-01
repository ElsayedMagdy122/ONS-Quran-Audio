package dev.sayed.uns.presentation.components

import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

val LocalTrackOptionsViewModel = compositionLocalOf<TrackOptionsViewModel?> { null }

class TrackOptionsViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val playlistRepository: PlaylistRepository
) : BaseViewModel<TrackOptionsUiState, TrackOptionsUiEffect>(TrackOptionsUiState()) {

    fun openOptions(track: SurahTrack) {
        updateState { it.copy(selectedTrack = track, isTrackOptionsVisible = true) }
        observeTrackFavoriteStatus(track.id)
        loadPlaylistsForTrack(track.id)
    }

    fun dismissOptions() {
        updateState { it.copy(isTrackOptionsVisible = false) }
    }

    fun openPlaylistSelection() {
        updateState { it.copy(isTrackOptionsVisible = false, isPlaylistSelectionVisible = true) }
    }

    fun dismissPlaylistSelection() {
        updateState { it.copy(isPlaylistSelectionVisible = false) }
    }

    fun toggleFavorite() {
        val track = screenState.value.selectedTrack ?: return
        val isFavorite = screenState.value.isFavorite
        viewModelScope.launch {
            if (isFavorite) {
                favoriteRepository.removeFromFavorites(track.id, track.albumId)
            } else {
                favoriteRepository.addToFavorites(track)
            }
        }
    }

    fun togglePlaylist(playlistId: String) {
        val track = screenState.value.selectedTrack ?: return
        val playlist = screenState.value.playlists.find { it.id == playlistId } ?: return
        viewModelScope.launch {
            if (playlist.isAdded) {
                playlistRepository.removeTrackFromPlaylist(playlistId, track.id)
            } else {
                playlistRepository.addTrackToPlaylist(playlistId, track)
                updateState { it.copy(isPlaylistSelectionVisible = false) }
                sendEffect(TrackOptionsUiEffect.ShowSnackbar("Added to playlist"))
            }
        }
    }

    fun createNewPlaylist(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            playlistRepository.createCustomPlaylist(title)
            val track = screenState.value.selectedTrack
            if (track != null) {
                loadPlaylistsForTrack(track.id)
            }
            showCreatePlaylistDialog(false)
        }
    }

    fun showCreatePlaylistDialog(show: Boolean) {
        updateState { it.copy(isCreatePlaylistDialogVisible = show) }
    }

    private fun observeTrackFavoriteStatus(trackId: String) {
        favoriteRepository.isFavorite(trackId)
            .onEach { isFav ->
                updateState { it.copy(isFavorite = isFav) }
            }
            .launchIn(viewModelScope)
    }

    private fun loadPlaylistsForTrack(trackId: String) {
        combine(
            playlistRepository.getCustomPlaylists(),
            playlistRepository.getPlaylistsContainingTrack(trackId)
        ) { customPlaylists, containingIds ->
            customPlaylists.map { playlist ->
                PlaylistSelectionItem(
                    id = playlist.id,
                    title = playlist.title,
                    isAdded = containingIds.contains(playlist.id)
                )
            }
        }.onEach { items ->
            updateState { it.copy(playlists = items) }
        }.launchIn(viewModelScope)
    }
}
