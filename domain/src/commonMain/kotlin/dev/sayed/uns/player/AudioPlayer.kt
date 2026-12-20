package dev.sayed.uns.player

import kotlinx.coroutines.flow.StateFlow

interface AudioPlayer {
    val playerState: StateFlow<AudioPlayerState>

    fun play(source: AudioSource, startPositionMs: Long = 0L)
    fun play(playlist: List<AudioSource>, startIndex: Int = 0, startPositionMs: Long = 0L)
    fun prepare(source: AudioSource, startPositionMs: Long = 0L)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(positionMs: Long)
    fun next()
    fun previous()
    fun setShuffleEnabled(enabled: Boolean)
    fun setRepeatMode(mode: RepeatMode)
    fun setPlaybackSpeed(speed: Float)
    fun setSleepTimer(option: SleepTimerOption)
    fun setPlaylist(playlist: List<AudioSource>, startIndex: Int = 0)
    fun release()
}
