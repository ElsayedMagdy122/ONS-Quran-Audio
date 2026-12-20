package dev.sayed.uns.player

import kotlinx.serialization.Serializable

@Serializable
data class AudioPlayerState(
    val currentSource: AudioSource? = null,
    val status: AudioPlayerStatus = AudioPlayerStatus.IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null,
    val playlist: List<AudioSource> = emptyList(),
    val currentIndex: Int = -1,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingText: String? = null
)

@Serializable
enum class RepeatMode {
    OFF,
    ONE,
    ALL
}

@Serializable
enum class AudioPlayerStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ENDED,
    ERROR
}
