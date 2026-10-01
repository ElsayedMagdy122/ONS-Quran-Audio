package dev.sayed.uns.presentation.components

import dev.sayed.uns.entity.SurahTrack

data class TrackOptionsUiState(
    val selectedTrack: SurahTrack? = null,
    val isTrackOptionsVisible: Boolean = false,
    val isPlaylistSelectionVisible: Boolean = false,
    val isFavorite: Boolean = false,
    val playlists: List<PlaylistSelectionItem> = emptyList(),
    val isCreatePlaylistDialogVisible: Boolean = false
)
