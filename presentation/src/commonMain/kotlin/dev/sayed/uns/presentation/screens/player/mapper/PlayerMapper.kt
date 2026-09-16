package dev.sayed.uns.presentation.screens.player.mapper

import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState

fun AudioPlayerState.toUiState(): AudioPlayerUiState {
    val currentTrack = currentSource?.let { source ->
        val metadata = source.metadata
        TrackUiState(
            id = "", // Source doesn't have ID, might need to pass it or use URL
            albumId = metadata.albumId ?: "",
            surahNumber = metadata.surahId ?: 0,
            title = metadata.title,
            artist = metadata.artist,
            imageUrl = metadata.imageUrl ?: "",
            audioUrl = when (source) {
                is AudioSource.RemoteUrl -> source.url
                is AudioSource.LocalFile -> source.path
                is AudioSource.LocalResource -> source.name
            },
            durationText = "", // Handled by progress/duration in PlayerState
            durationMs = durationMs,
            verseTimings = metadata.verseTimings
        )
    }

    return AudioPlayerUiState(
        currentTrack = currentTrack,
        status = status,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        progress = if (durationMs > 0) currentPositionMs.toFloat() / durationMs else 0f,
        errorMessage = errorMessage
    )
}
