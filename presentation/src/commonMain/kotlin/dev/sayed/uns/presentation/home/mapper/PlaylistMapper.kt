package dev.sayed.uns.presentation.home.mapper

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.presentation.home.model.PlaylistUiState

fun Playlist.toPlaylistUiState(playlist: Playlist): PlaylistUiState {
    return PlaylistUiState(
        id = playlist.id,
        title = playlist.title,
        description = playlist.description.orEmpty(),
        imageUrl = playlist.coverImageUrl.orEmpty(),
    )
}
