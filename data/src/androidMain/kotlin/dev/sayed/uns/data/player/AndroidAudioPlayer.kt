package dev.sayed.uns.data.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.player.SleepTimerOption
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
import java.io.File
import kotlin.random.Random

@OptIn(UnstableApi::class)
class AndroidAudioPlayer(
    private val context: Context,
    private val exoPlayer: ExoPlayer
) : AudioPlayer {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val playerScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private var playlist: List<AudioSource> = emptyList()
    private var currentIndex: Int = -1
    private var shuffleEnabled: Boolean = false
    private var repeatMode: RepeatMode = RepeatMode.OFF
    private var playbackSpeed: Float = 1.0f
    private var sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF
    private var sleepTimerEndTimeMs: Long? = null

    private val _playerState = MutableStateFlow(AudioPlayerState())
    override val playerState: StateFlow<AudioPlayerState> = _playerState.asStateFlow()

    init {
        setupPlayerListener()
        PlaybackService.onNext = { next() }
        PlaybackService.onPrevious = { previous() }

        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, token).buildAsync()
    }

    private fun setupPlayerListener() {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val status = when (playbackState) {
                    Player.STATE_BUFFERING -> AudioPlayerStatus.BUFFERING
                    Player.STATE_READY -> if (exoPlayer.isPlaying) AudioPlayerStatus.PLAYING else AudioPlayerStatus.PAUSED
                    Player.STATE_ENDED -> {
                        handleTrackEnded()
                        AudioPlayerStatus.ENDED
                    }

                    Player.STATE_IDLE -> AudioPlayerStatus.IDLE
                    else -> AudioPlayerStatus.IDLE
                }

                _playerState.update {
                    it.copy(
                        status = status,
                        durationMs = exoPlayer.duration.coerceAtLeast(0L),
                        playlist = playlist,
                        currentIndex = currentIndex,
                        shuffleEnabled = shuffleEnabled,
                        repeatMode = repeatMode,
                        playbackSpeed = playbackSpeed
                    )
                }

                if (exoPlayer.isPlaying) startProgressTracker() else stopProgressTracker()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playerState.update {
                    it.copy(
                        status = if (isPlaying) AudioPlayerStatus.PLAYING else AudioPlayerStatus.PAUSED,
                        playlist = playlist,
                        currentIndex = currentIndex,
                        shuffleEnabled = shuffleEnabled,
                        repeatMode = repeatMode,
                        playbackSpeed = playbackSpeed
                    )
                }
                if (isPlaying) startProgressTracker() else stopProgressTracker()
            }

            override fun onPlayerError(error: PlaybackException) {
                println("AudioPlayer Error: ${error.message} (Code: ${error.errorCode})")
                error.printStackTrace()
                stopProgressTracker()
                _playerState.update {
                    it.copy(
                        status = AudioPlayerStatus.ERROR,
                        errorMessage = error.message ?: "Unknown Playback Error"
                    )
                }
            }
        })
    }

    private fun handleTrackEnded() {
        if (sleepTimerOption == SleepTimerOption.END_OF_SURAH) {
            pause()
            setSleepTimer(SleepTimerOption.OFF)
            return
        }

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

    private fun buildMediaItem(uri: Uri, source: AudioSource): MediaItem {
        val meta = source.metadata
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(meta.title)
                    .setArtist(meta.artist)
                    .apply {
                        meta.imageUrl?.let { setArtworkUri(it.toUri()) }
                    }
                    .build()
            )
            .build()
    }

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

    private fun playCurrentSource(startPositionMs: Long) {
        if (playlist.isEmpty() || currentIndex !in playlist.indices) return
        val source = playlist[currentIndex]

        val uri = when (source) {
            is AudioSource.RemoteUrl -> source.url.toUri()
            is AudioSource.LocalFile -> Uri.fromFile(File(source.path))
            is AudioSource.LocalResource -> {
                val resId = context.resources.getIdentifier(source.name, "raw", context.packageName)
                if (resId != 0) RawResourceDataSource.buildRawResourceUri(resId) else null
            }
        }

        if (uri == null) {
            val errorMsg = "Resource not found: $source"
            _playerState.update {
                it.copy(
                    status = AudioPlayerStatus.ERROR,
                    errorMessage = errorMsg
                )
            }
            return
        }

        _playerState.update {
            it.copy(
                currentSource = source,
                status = AudioPlayerStatus.BUFFERING,
                errorMessage = null,
                playlist = playlist,
                currentIndex = currentIndex,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                playbackSpeed = playbackSpeed
            )
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.setMediaItem(buildMediaItem(uri, source), startPositionMs)
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.prepare()
        if (startPositionMs > 0) {
            exoPlayer.seekTo(startPositionMs)
        }
        exoPlayer.play()
    }

    override fun prepare(source: AudioSource, startPositionMs: Long) {
        val existingIndex = playlist.indexOf(source)
        if (existingIndex != -1) currentIndex = existingIndex
        else {
            playlist = listOf(source)
            currentIndex = 0
        }

        val uri = when (source) {
            is AudioSource.RemoteUrl -> source.url.toUri()
            is AudioSource.LocalFile -> Uri.fromFile(File(source.path))
            is AudioSource.LocalResource -> {
                val resId = context.resources.getIdentifier(source.name, "raw", context.packageName)
                if (resId != 0) RawResourceDataSource.buildRawResourceUri(resId) else null
            }
        }

        if (uri == null) return

        _playerState.update {
            it.copy(
                currentSource = source,
                status = AudioPlayerStatus.PAUSED,
                currentPositionMs = startPositionMs,
                errorMessage = null,
                playlist = playlist,
                currentIndex = currentIndex,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                playbackSpeed = playbackSpeed
            )
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.setMediaItem(buildMediaItem(uri, source), startPositionMs)
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.prepare()
        if (startPositionMs > 0) {
            exoPlayer.seekTo(startPositionMs)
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
        if (exoPlayer.currentPosition > 3000L) {
            seekTo(0L)
            return
        }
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
        _playerState.update { it.copy(repeatMode = repeatMode) }
    }

    override fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed
        exoPlayer.setPlaybackSpeed(speed)
        _playerState.update { it.copy(playbackSpeed = playbackSpeed) }
    }

    override fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerOption = option
        if (option == SleepTimerOption.OFF) {
            sleepTimerEndTimeMs = null
        } else if (option == SleepTimerOption.END_OF_SURAH) {
            sleepTimerEndTimeMs = null
        } else {
            val minutes = option.minutes ?: 0
            sleepTimerEndTimeMs = System.currentTimeMillis() + (minutes * 60 * 1000L)
        }
        _playerState.update {
            it.copy(
                sleepTimerOption = sleepTimerOption,
                sleepTimerRemainingText = if (sleepTimerEndTimeMs != null) "00:00" else null
            )
        }
    }

    override fun pause() {
        exoPlayer.pause()
    }

    override fun resume() {
        exoPlayer.play()
    }

    override fun stop() {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        stopProgressTracker()
        playlist = emptyList()
        currentIndex = -1
        _playerState.update { AudioPlayerState() }
    }

    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _playerState.update { it.copy(currentPositionMs = positionMs) }
    }

    override fun release() {
        stopProgressTracker()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        PlaybackService.onNext = null
        PlaybackService.onPrevious = null
        playerScope.cancel()
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = playerScope.launch {
            while (isActive) {
                var remainingText: String? = null
                if (sleepTimerOption != SleepTimerOption.OFF && sleepTimerOption != SleepTimerOption.END_OF_SURAH && sleepTimerEndTimeMs != null) {
                    val remainingMs = sleepTimerEndTimeMs!! - System.currentTimeMillis()
                    if (remainingMs <= 0) {
                        pause()
                        setSleepTimer(SleepTimerOption.OFF)
                        break
                    } else {
                        val totalSec = remainingMs / 1000
                        val min = totalSec / 60
                        val sec = totalSec % 60
                        val minStr = min.toString().padStart(2, '0')
                        val secStr = sec.toString().padStart(2, '0')
                        remainingText = "$minStr:$secStr"
                    }
                }

                _playerState.update {
                    it.copy(
                        currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                        durationMs = exoPlayer.duration.coerceAtLeast(0L),
                        sleepTimerOption = sleepTimerOption,
                        sleepTimerRemainingText = remainingText
                    )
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
