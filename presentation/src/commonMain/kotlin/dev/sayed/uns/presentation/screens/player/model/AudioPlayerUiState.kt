package dev.sayed.uns.presentation.screens.player.model

import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.player.SleepTimerOption

data class AudioPlayerUiState(
    val currentTrack: PlayerTrackUiState? = null,
    val status: AudioPlayerStatus = AudioPlayerStatus.IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val progress: Float = 0f,
    val errorMessage: String? = null,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingText: String? = null
)
