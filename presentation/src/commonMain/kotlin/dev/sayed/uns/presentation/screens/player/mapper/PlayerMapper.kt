package dev.sayed.uns.presentation.screens.player.mapper

import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerTrackUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerVerseTimingUiState

fun VerseTiming.toPlayerVerseTimingUiState(): PlayerVerseTimingUiState = PlayerVerseTimingUiState(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun AudioPlayerState.toUiState(): AudioPlayerUiState {
    val currentTrack = currentSource?.let { source ->
        val metadata = source.metadata
        PlayerTrackUiState(
            id = metadata.id ?: metadata.surahId?.toString() ?: "",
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
            durationText = "",
            durationMs = durationMs,
            verseTimings = metadata.verseTimings.map { it.toPlayerVerseTimingUiState() }
        )
    }

    return AudioPlayerUiState(
        currentTrack = currentTrack,
        status = status,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        progress = if (durationMs > 0) currentPositionMs.toFloat() / durationMs else 0f,
        errorMessage = errorMessage,
        shuffleEnabled = shuffleEnabled,
        repeatMode = repeatMode,
        playbackSpeed = playbackSpeed,
        sleepTimerOption = sleepTimerOption,
        sleepTimerRemainingText = sleepTimerRemainingText
    )
}
