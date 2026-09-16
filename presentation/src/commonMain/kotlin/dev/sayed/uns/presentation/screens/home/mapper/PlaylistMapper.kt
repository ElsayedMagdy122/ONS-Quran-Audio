package dev.sayed.uns.presentation.screens.home.mapper

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.presentation.screens.home.model.PlaylistUiState

fun Playlist.toPlaylistUiState(): PlaylistUiState {
    return PlaylistUiState(
        id = id,
        title = title,
        description = description.orEmpty(),
        imageUrl = coverImageUrl.orEmpty(),
    )
}
