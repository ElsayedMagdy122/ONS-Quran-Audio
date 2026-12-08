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
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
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
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.MediaPlayer.MPChangePlaybackPositionCommandEvent
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyPlaybackDuration
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyElapsedPlaybackTime
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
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

    init {
        setupAudioSession()
        setupRemoteCommands()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun setupAudioSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun setupRemoteCommands() {
        val center = MPRemoteCommandCenter.sharedCommandCenter()

        center.playCommand.addTargetWithHandler { _ -> resume(); MPRemoteCommandHandlerStatusSuccess }
        center.pauseCommand.addTargetWithHandler { _ -> pause(); MPRemoteCommandHandlerStatusSuccess }
        center.nextTrackCommand.addTargetWithHandler { _ -> next(); MPRemoteCommandHandlerStatusSuccess }
        center.previousTrackCommand.addTargetWithHandler { _ -> previous(); MPRemoteCommandHandlerStatusSuccess }
        center.changePlaybackPositionCommand.addTargetWithHandler { event ->
            (event as? MPChangePlaybackPositionCommandEvent)?.let {
                seekTo((it.positionTime * 1000).toLong())
            }
            MPRemoteCommandHandlerStatusSuccess
        }
    }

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

        val url = when (source) {
            is AudioSource.RemoteUrl -> NSURL.URLWithString(source.url)
            is AudioSource.LocalFile -> NSURL.fileURLWithPath(source.path)
            is AudioSource.LocalResource -> NSBundle.mainBundle.URLForResource(source.name, null)
        }

        if (url == null) {
            _playerState.update {
                it.copy(
                    status = AudioPlayerStatus.ERROR,
                    errorMessage = "Invalid URL for source: $source"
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
        if (playbackSpeed != 1.0f) {
            avPlayer.setRate(playbackSpeed)
        }

        val metadata = source.metadata
        updateNowPlayingInfo(metadata.title, metadata.artist, 0L, startPositionMs)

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

        val url = when (source) {
            is AudioSource.RemoteUrl -> NSURL.URLWithString(source.url)
            is AudioSource.LocalFile -> NSURL.fileURLWithPath(source.path)
            is AudioSource.LocalResource -> NSBundle.mainBundle.URLForResource(source.name, null)
        }
        if (url == null) return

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
        if (avPlayer.rate != 0f) {
            avPlayer.setRate(speed)
        }
        _playerState.update { it.copy(playbackSpeed = speed) }
    }

    override fun setSleepTimer(option: SleepTimerOption) {
        _playerState.update { it.copy(sleepTimerOption = option) }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun pause() {
        avPlayer.pause()
        _playerState.update { it.copy(status = AudioPlayerStatus.PAUSED) }
        val currentSource = _playerState.value.currentSource
        if (currentSource != null) {
            val currentItem = avPlayer.currentItem
            val durationMs = if (currentItem != null) (CMTimeGetSeconds(currentItem.duration) * 1000).toLong() else 0L
            val currentPosMs = (CMTimeGetSeconds(avPlayer.currentTime()) * 1000).toLong()
            updateNowPlayingInfo(currentSource.metadata.title, currentSource.metadata.artist, durationMs, currentPosMs)
        }
        stopProgressTracker()
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun resume() {
        avPlayer.play()
        if (playbackSpeed != 1.0f) {
            avPlayer.setRate(playbackSpeed)
        }
        _playerState.update { it.copy(status = AudioPlayerStatus.PLAYING) }
        val currentSource = _playerState.value.currentSource
        if (currentSource != null) {
            val currentItem = avPlayer.currentItem
            val durationMs = if (currentItem != null) (CMTimeGetSeconds(currentItem.duration) * 1000).toLong() else 0L
            val currentPosMs = (CMTimeGetSeconds(avPlayer.currentTime()) * 1000).toLong()
            updateNowPlayingInfo(currentSource.metadata.title, currentSource.metadata.artist, durationMs, currentPosMs)
        }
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
        val currentSource = _playerState.value.currentSource
        if (currentSource != null) {
            val currentItem = avPlayer.currentItem
            val durationMs = if (currentItem != null) (CMTimeGetSeconds(currentItem.duration) * 1000).toLong() else 0L
            updateNowPlayingInfo(currentSource.metadata.title, currentSource.metadata.artist, durationMs, positionMs)
        }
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
                var durationMs = 0L
                var currentPosMs = 0L

                if (currentItem != null) {
                    durationMs = (CMTimeGetSeconds(currentItem.duration) * 1000).toLong()
                    currentPosMs = (CMTimeGetSeconds(avPlayer.currentTime()) * 1000).toLong()
                    if (durationMs > 0 && currentPosMs >= durationMs - 500) {
                        handleTrackEnded()
                        break
                    }
                }

                _playerState.update {
                    it.copy(
                        currentPositionMs = currentPosMs.coerceAtLeast(0L),
                        durationMs = durationMs.coerceAtLeast(0L)
                    )
                }

                delay(500L)
            }
        }
    }

    private fun handleTrackEnded() {
        when (repeatMode) {
            RepeatMode.ONE -> {
                playCurrentSource(0L)
            }

            RepeatMode.ALL -> {
                if (currentIndex < playlist.size - 1) {
                    currentIndex++
                    playCurrentSource(0L)
                } else if (playlist.isNotEmpty()) {
                    currentIndex = 0
                    playCurrentSource(0L)
                }
            }

            RepeatMode.OFF -> {
                if (currentIndex < playlist.size - 1) {
                    currentIndex++
                    playCurrentSource(0L)
                } else {
                    _playerState.update { it.copy(status = AudioPlayerStatus.ENDED) }
                }
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
