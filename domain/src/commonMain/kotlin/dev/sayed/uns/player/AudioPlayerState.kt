package dev.sayed.uns.player

import kotlinx.serialization.Serializable

@Serializable
data class AudioPlayerState(
    val currentSource: AudioSource? = null,
    val status: AudioPlayerStatus = AudioPlayerStatus.IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null
)

@Serializable
enum class AudioPlayerStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ENDED,
    ERROR
}
