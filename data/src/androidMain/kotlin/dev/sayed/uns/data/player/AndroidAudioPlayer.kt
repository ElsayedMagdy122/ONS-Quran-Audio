package dev.sayed.uns.data.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.player.RepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.io.File
import kotlin.random.Random

@OptIn(UnstableApi::class)
class AndroidAudioPlayer(
    private val context: Context
) : AudioPlayer {

    private val exoPlayer = ExoPlayer.Builder(context).build()
    private val playerScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private var playlist: List<AudioSource> = emptyList()
    private var currentIndex: Int = -1
    private var shuffleEnabled: Boolean = false
    private var repeatMode: RepeatMode = RepeatMode.OFF

    private val _playerState = MutableStateFlow(AudioPlayerState())
    override val playerState: StateFlow<AudioPlayerState> = _playerState.asStateFlow()

    init {
        setupPlayerListener()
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
                        repeatMode = repeatMode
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
                        repeatMode = repeatMode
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
            _playerState.update { it.copy(status = AudioPlayerStatus.ERROR, errorMessage = errorMsg) }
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
                repeatMode = repeatMode
            ) 
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.setMediaItem(MediaItem.fromUri(uri), startPositionMs)
        exoPlayer.prepare()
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
                repeatMode = repeatMode
            ) 
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.setMediaItem(MediaItem.fromUri(uri), startPositionMs)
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

    override fun pause() {
        exoPlayer.pause()
        stopProgressTracker()
    }

    override fun resume() {
        if (exoPlayer.playbackState == Player.STATE_ENDED) {
            exoPlayer.seekTo(0)
        }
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
        exoPlayer.release()
        playerScope.cancel()
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = playerScope.launch {
            while (isActive) {
                _playerState.update {
                    it.copy(
                        currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                        durationMs = exoPlayer.duration.coerceAtLeast(0L)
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
