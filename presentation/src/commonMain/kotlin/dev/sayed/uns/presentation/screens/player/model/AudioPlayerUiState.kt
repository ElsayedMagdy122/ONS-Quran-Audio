package dev.sayed.uns.presentation.screens.player.model

import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.home.model.TrackUiState

data class AudioPlayerUiState(
    val currentTrack: TrackUiState? = null,
    val status: AudioPlayerStatus = AudioPlayerStatus.IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val progress: Float = 0f,
    val errorMessage: String? = null
)
