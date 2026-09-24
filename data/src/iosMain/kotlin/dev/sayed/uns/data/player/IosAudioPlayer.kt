package dev.sayed.uns.data.player

import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerStatus
import platform.AVFoundation.AVPlayerStatusFailed
import platform.AVFoundation.AVPlayerStatusReadyToPlay
import platform.AVFoundation.AVPlayerStatusUnknown
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.AVFoundation.status
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.darwin.NSObject

class IosAudioPlayer : AudioPlayer {

    private val avPlayer = AVPlayer()
    private val playerScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private val _playerState = MutableStateFlow(AudioPlayerState())
    override val playerState: StateFlow<AudioPlayerState> = _playerState.asStateFlow()

    @OptIn(ExperimentalForeignApi::class)
    override fun play(source: AudioSource, startPositionMs: Long) {
        val urlString = when (source) {
            is AudioSource.RemoteUrl -> source.url
            is AudioSource.LocalFile -> source.path
            is AudioSource.LocalResource -> source.name // Basic implementation for resources
        }

        val url = NSURL.URLWithString(urlString)
        if (url == null) {
            _playerState.update { it.copy(status = AudioPlayerStatus.ERROR, errorMessage = "Invalid URL: $urlString") }
            return
        }

        val playerItem = AVPlayerItem(url)
        avPlayer.replaceCurrentItemWithPlayerItem(playerItem)
        
        if (startPositionMs > 0) {
            val time = CMTimeMakeWithSeconds(startPositionMs / 1000.0, 1000)
            avPlayer.seekToTime(time)
        }
        
        avPlayer.play()
        _playerState.update { it.copy(currentSource = source, status = AudioPlayerStatus.PLAYING) }
        startProgressTracker()
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun prepare(source: AudioSource, startPositionMs: Long) {
        val urlString = when (source) {
            is AudioSource.RemoteUrl -> source.url
            is AudioSource.LocalFile -> source.path
            is AudioSource.LocalResource -> source.name
        }
        val url = NSURL.URLWithString(urlString) ?: return
        val playerItem = AVPlayerItem(url)
        avPlayer.replaceCurrentItemWithPlayerItem(playerItem)
        if (startPositionMs > 0) {
            val time = CMTimeMakeWithSeconds(startPositionMs / 1000.0, 1000)
            avPlayer.seekToTime(time)
        }
        _playerState.update { it.copy(currentSource = source, status = AudioPlayerStatus.PAUSED, currentPositionMs = startPositionMs) }
    }

    override fun pause() {
        avPlayer.pause()
        _playerState.update { it.copy(status = AudioPlayerStatus.PAUSED) }
        stopProgressTracker()
    }

    override fun resume() {
        avPlayer.play()
        _playerState.update { it.copy(status = AudioPlayerStatus.PLAYING) }
        startProgressTracker()
    }

    override fun stop() {
        avPlayer.pause()
        avPlayer.replaceCurrentItemWithPlayerItem(null)
        stopProgressTracker()
        _playerState.update { AudioPlayerState() }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun seekTo(positionMs: Long) {
        val time = CMTimeMakeWithSeconds(positionMs / 1000.0, 1000)
        avPlayer.seekToTime(time)
        _playerState.update { it.copy(currentPositionMs = positionMs) }
    }

    override fun release() {
        stopProgressTracker()
        avPlayer.replaceCurrentItemWithPlayerItem(null)
        playerScope.cancel()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = playerScope.launch {
            while (isActive) {
                val currentItem = avPlayer.currentItem
                if (currentItem != null) {
                    val currentTime = CMTimeGetSeconds(avPlayer.currentTime()) * 1000
                    val duration = CMTimeGetSeconds(currentItem.duration) * 1000
                    
                    _playerState.update {
                        it.copy(
                            currentPositionMs = if (currentTime.isNaN()) 0L else currentTime.toLong(),
                            durationMs = if (duration.isNaN()) 0L else duration.toLong(),
                            status = when (avPlayer.status) {
                                AVPlayerStatusReadyToPlay -> AudioPlayerStatus.PLAYING
                                AVPlayerStatusFailed -> AudioPlayerStatus.ERROR
                                else -> it.status
                            }
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
