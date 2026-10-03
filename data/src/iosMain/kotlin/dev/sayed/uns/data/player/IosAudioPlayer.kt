package dev.sayed.uns.data.player

import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.player.SleepTimerOption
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
import platform.AVFoundation.AVPlayerStatusFailed
import platform.AVFoundation.AVPlayerStatusReadyToPlay
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.AVFoundation.setRate
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyPlaybackDuration
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyElapsedPlaybackTime
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import kotlin.random.Random

class IosAudioPlayer : AudioPlayer {

    private val avPlayer = AVPlayer()
    private val playerScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private var playlist: List<AudioSource> = emptyList()
    private var currentIndex: Int = -1
    private var shuffleEnabled: Boolean = false
    private var repeatMode: RepeatMode = RepeatMode.OFF
    private var playbackSpeed: Float = 1.0f

    private val _playerState = MutableStateFlow(AudioPlayerState())
    override val playerState: StateFlow<AudioPlayerState> = _playerState.asStateFlow()

    @OptIn(ExperimentalForeignApi::class)
    private fun updateNowPlayingInfo(
        title: String,
        artist: String,
        durationMs: Long,
        currentPosMs: Long
    ) {
        val nowPlayingInfo = mutableMapOf<Any?, Any?>()
        nowPlayingInfo[MPMediaItemPropertyTitle] = title
        nowPlayingInfo[MPMediaItemPropertyArtist] = artist
        if (durationMs > 0) {
            nowPlayingInfo[MPMediaItemPropertyPlaybackDuration] = durationMs / 1000.0
        }
        nowPlayingInfo[MPNowPlayingInfoPropertyElapsedPlaybackTime] = currentPosMs / 1000.0
        nowPlayingInfo[MPNowPlayingInfoPropertyPlaybackRate] =
            if (avPlayer.rate != 0f) avPlayer.rate.toDouble() else 1.0
        MPNowPlayingInfoCenter.defaultCenter().setNowPlayingInfo(nowPlayingInfo)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun play(source: AudioSource, startPositionMs: Long) {
        val existingIndex = playlist.indexOf(source)
        if (existingIndex != -1) {
            currentIndex = existingIndex
        } else {
            playlist = listOf(source)
            currentIndex = 0
        }
        playCurrentSource(startPositionMs)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun play(playlist: List<AudioSource>, startIndex: Int, startPositionMs: Long) {
        this.playlist = playlist
        this.currentIndex = startIndex.coerceIn(0, (playlist.size - 1).coerceAtLeast(0))
        playCurrentSource(startPositionMs)
    }

    override fun setPlaylist(playlist: List<AudioSource>, startIndex: Int) {
        this.playlist = playlist
        this.currentIndex = startIndex.coerceIn(0, (playlist.size - 1).coerceAtLeast(0))
        if (playlist.isNotEmpty() && currentIndex in playlist.indices) {
            prepare(playlist[currentIndex], 0L)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun playCurrentSource(startPositionMs: Long) {
        if (playlist.isEmpty() || currentIndex !in playlist.indices) return
        val source = playlist[currentIndex]

        val urlString = when (source) {
            is AudioSource.RemoteUrl -> source.url
            is AudioSource.LocalFile -> source.path
            is AudioSource.LocalResource -> source.name
        }

        val url = NSURL.URLWithString(urlString)
        if (url == null) {
            _playerState.update {
                it.copy(
                    status = AudioPlayerStatus.ERROR,
                    errorMessage = "Invalid URL: $urlString"
                )
            }
            return
        }

        val playerItem = AVPlayerItem(url)
        avPlayer.replaceCurrentItemWithPlayerItem(playerItem)

        if (startPositionMs > 0) {
            val time = CMTimeMakeWithSeconds(startPositionMs / 1000.0, 1000)
            avPlayer.seekToTime(time)
        }

        avPlayer.play()

        val metadata = source.metadata
        if (metadata != null) {
            updateNowPlayingInfo(metadata.title, metadata.artist, 0L, startPositionMs)
        }
        _playerState.update {
            it.copy(
                currentSource = source,
                status = AudioPlayerStatus.PLAYING,
                playlist = playlist,
                currentIndex = currentIndex,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                errorMessage = null
            )
        }
        startProgressTracker()
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun prepare(source: AudioSource, startPositionMs: Long) {
        val existingIndex = playlist.indexOf(source)
        if (existingIndex != -1) currentIndex = existingIndex
        else {
            playlist = listOf(source)
            currentIndex = 0
        }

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
        _playerState.update {
            it.copy(
                currentSource = source,
                status = AudioPlayerStatus.PAUSED,
                currentPositionMs = startPositionMs,
                playlist = playlist,
                currentIndex = currentIndex,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode
            )
        }
    }

    override fun next() {
        if (playlist.isEmpty()) return
        currentIndex = if (shuffleEnabled && playlist.size > 1) {
            var nextIdx: Int
            do {
                nextIdx = Random.nextInt(playlist.size)
            } while (nextIdx == currentIndex)
            nextIdx
        } else {
            if (currentIndex < playlist.size - 1) {
                currentIndex + 1
            } else {
                if (repeatMode == RepeatMode.ALL) 0 else currentIndex
            }
        }
        playCurrentSource(0L)
    }

    override fun previous() {
        if (playlist.isEmpty()) return
        currentIndex = if (shuffleEnabled && playlist.size > 1) {
            var prevIdx: Int
            do {
                prevIdx = Random.nextInt(playlist.size)
            } while (prevIdx == currentIndex)
            prevIdx
        } else {
            if (currentIndex > 0) {
                currentIndex - 1
            } else {
                if (repeatMode == RepeatMode.ALL) playlist.size - 1 else 0
            }
        }
        playCurrentSource(0L)
    }

    override fun setShuffleEnabled(enabled: Boolean) {
        shuffleEnabled = enabled
        _playerState.update { it.copy(shuffleEnabled = shuffleEnabled) }
    }

    override fun setRepeatMode(mode: RepeatMode) {
        repeatMode = mode
        _playerState.update { it.copy(repeatMode = mode) }
    }

    override fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed
        avPlayer.setRate(speed)
        _playerState.update { it.copy(playbackSpeed = speed) }
    }

    override fun setSleepTimer(option: SleepTimerOption) {
        _playerState.update { it.copy(sleepTimerOption = option) }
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
        playlist = emptyList()
        currentIndex = -1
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

                    val isEnded = duration > 0 && currentTime >= duration - 500
                    if (isEnded) {
                        handleTrackEnded()
                    }

                    val currentTrack = playlist.getOrNull(currentIndex)
                    val metadata = currentTrack?.metadata
                    if (metadata != null) {
                        updateNowPlayingInfo(
                            metadata.title,
                            metadata.artist,
                            if (duration.isNaN()) 0L else duration.toLong(),
                            if (currentTime.isNaN()) 0L else currentTime.toLong()
                        )
                    }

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

    private fun handleTrackEnded() {
        when (repeatMode) {
            RepeatMode.ONE -> {
                if (currentIndex in playlist.indices) {
                    play(playlist[currentIndex], 0L)
                }
            }

            RepeatMode.ALL, RepeatMode.OFF -> {
                if (currentIndex < playlist.size - 1) {
                    next()
                } else if (repeatMode == RepeatMode.ALL && playlist.isNotEmpty()) {
                    currentIndex = 0
                    play(playlist[currentIndex], 0L)
                }
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
