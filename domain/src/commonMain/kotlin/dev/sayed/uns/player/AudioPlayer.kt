package dev.sayed.uns.player

import kotlinx.coroutines.flow.StateFlow

interface AudioPlayer {
    val playerState: StateFlow<AudioPlayerState>

    fun play(source: AudioSource, startPositionMs: Long = 0L)
    fun prepare(source: AudioSource, startPositionMs: Long = 0L)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(positionMs: Long)
    fun release()
}
