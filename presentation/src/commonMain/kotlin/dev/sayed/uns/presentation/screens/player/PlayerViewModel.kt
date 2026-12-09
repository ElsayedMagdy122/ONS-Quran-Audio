package dev.sayed.uns.presentation.screens.player

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.player.SleepTimerOption
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepository
import dev.sayed.uns.presentation.screens.player.mapper.toPlayerVerseTimingUiState
import dev.sayed.uns.presentation.screens.player.mapper.toUiState
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerUiState
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val audioPlayer: AudioPlayer,
    private val trackRepository: TrackRepository,
    private val quranRepository: QuranRepository,
    private val favoriteRepository: FavoriteRepository,
    private val historyRepository: HistoryRepository,
    private val wallpaperRepository: dev.sayed.uns.repository.WallpaperRepository,
    private val listeningStatsRepository: dev.sayed.uns.repository.ListeningStatsRepository
) : BaseViewModel<PlayerUiState, PlayerUiEffect>(PlayerUiState()), PlayerInteractionListener {

    val playerState: StateFlow<AudioPlayerUiState> = audioPlayer.playerState
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioPlayerUiState())

    private val currentSurah = MutableStateFlow<dev.sayed.uns.entity.Surah?>(null)
    private var playEventJob: kotlinx.coroutines.Job? = null
    private var lastRecordedTrackId: String? = null

    private var lastRecordedPositionMs = 0L
    private var sessionAccumulatedSeconds = 0
    private var activeTrackTitle: String? = null
    private var activeReciterId: String? = null
    private var activeReciterName: String? = null
    private var activeReciterImageUrl: String? = null

    init {
        observeCurrentSource()
        observeActiveVerse()
        fetchWallpapers()
        observePlaybackForInsights()
    }

    override fun onCleared() {
        super.onCleared()
        try {
            kotlinx.coroutines.runBlocking(kotlinx.coroutines.NonCancellable) {
                if (sessionAccumulatedSeconds > 0 && activeTrackTitle != null) {
                    listeningStatsRepository.recordListeningSession(
                        surahName = activeTrackTitle ?: "تلاوة",
                        reciterId = activeReciterId ?: "1",
                        reciterName = activeReciterName ?: "قارئ",
                        reciterImageUrl = activeReciterImageUrl ?: "",
                        durationSeconds = sessionAccumulatedSeconds
                    )
                }
            }
        } catch (_: Throwable) {}
    }

    private var trackingJob: kotlinx.coroutines.Job? = null

    private fun observePlaybackForInsights() {
        audioPlayer.playerState
            .map { state ->
                val isPlaying = state.status == AudioPlayerStatus.PLAYING
                val metadata = state.currentSource?.metadata
                Pair(isPlaying, metadata)
            }
            .distinctUntilChanged()
            .onEach { (isPlaying, metadata) ->
                trackingJob?.cancel()
                trackingJob = null

                if (isPlaying && metadata != null) {
                    activeTrackTitle = metadata.title.ifEmpty { "تلاوة قرآنية" }
                    activeReciterName = metadata.artist.ifEmpty { "قارئ" }
                    activeReciterId = metadata.albumId ?: "1"
                    activeReciterImageUrl = metadata.imageUrl ?: ""

                    trackingJob = viewModelScope.launch {
                        while (true) {
                            delay(1000L) // 1 second tick while playing
                            sessionAccumulatedSeconds++

                            // Save to Room database every 10 seconds instantly
                            if (sessionAccumulatedSeconds >= 10) {
                                val title = activeTrackTitle ?: "تلاوة"
                                val rId = activeReciterId ?: "1"
                                val rName = activeReciterName ?: "قارئ"
                                val rImg = activeReciterImageUrl ?: ""
                                val secs = sessionAccumulatedSeconds
                                sessionAccumulatedSeconds = 0

                                try {
                                    listeningStatsRepository.recordListeningSession(
                                        surahName = title,
                                        reciterId = rId,
                                        reciterName = rName,
                                        reciterImageUrl = rImg,
                                        durationSeconds = secs
                                    )
                                } catch (e: Throwable) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    }
                } else {
                    flushListeningSession()
                }
            }
            .launchIn(viewModelScope)
    }

    private fun flushListeningSession() {
        trackingJob?.cancel()
        trackingJob = null
        if (sessionAccumulatedSeconds > 0 && activeTrackTitle != null) {
            val title = activeTrackTitle ?: "تلاوة"
            val rId = activeReciterId ?: "1"
            val rName = activeReciterName ?: "قارئ"
            val rImg = activeReciterImageUrl ?: ""
            val secs = sessionAccumulatedSeconds
            sessionAccumulatedSeconds = 0

            viewModelScope.launch {
                try {
                    listeningStatsRepository.recordListeningSession(
                        surahName = title,
                        reciterId = rId,
                        reciterName = rName,
                        reciterImageUrl = rImg,
                        durationSeconds = secs
                    )
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun fetchWallpapers() {
        println("UNS_WALLPAPER_DEBUG: PlayerViewModel.fetchWallpapers() called")
        updateState { it.copy(isWallpapersLoading = true) }
        wallpaperRepository.getWallpapers()
            .onEach { remoteWallpapers ->
                println("UNS_WALLPAPER_DEBUG: PlayerViewModel received wallpapers count: ${remoteWallpapers.size}")
                if (remoteWallpapers.isNotEmpty()) {
                    val wallpaperItems = remoteWallpapers.map { w ->
                        dev.sayed.uns.presentation.screens.player.components.WallpaperItem(
                            id = w.id,
                            imageUrl = w.url,
                            aspectRatio = w.aspectRatio
                        )
                    }
                    updateState { it.copy(wallpapers = wallpaperItems, isWallpapersLoading = false) }
                } else {
                    println("UNS_WALLPAPER_DEBUG: Remote wallpapers list is empty!")
                    updateState { it.copy(isWallpapersLoading = false) }
                }
            }
            .catch { e ->
                println("UNS_WALLPAPER_DEBUG: Flow exception in fetchWallpapers: ${e.message}")
                e.printStackTrace()
                updateState { it.copy(isWallpapersLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeActiveVerse() {
        combine(playerState, screenState, currentSurah) { pState, sState, surah ->
            val timings = sState.verseTimings
            val currentPos = pState.currentPositionMs
            val surahId = pState.currentTrack?.surahNumber

            if (timings.isNotEmpty() && surahId != null && surah?.id == surahId) {
                val activeTiming = timings.find {
                    currentPos in it.startTimeMs..it.endTimeMs
                } ?: timings.filter {
                    it.startTimeMs <= currentPos
                }.maxByOrNull { it.startTimeMs }

                if (activeTiming != null) {
                    val verse = surah.verses.find { it.aya_no == activeTiming.verseNumber }
                    val text = verse?.text?.replace(Regex("\\(\\d+\\)"), "")?.trim()
                    activeTiming.verseNumber to text
                } else -1 to null
            } else -1 to null
        }
            .distinctUntilChanged()
            .onEach { (verseNumber, verseText) ->
                updateState {
                    it.copy(
                        activeVerseNumber = verseNumber,
                        activeVerseText = verseText
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeCurrentSource() {
        audioPlayer.playerState
            .distinctUntilChangedBy { it.currentSource to (it.durationMs > 0) }
            .onEach { playerState ->
                val source = playerState.currentSource
                val metadata = source?.metadata
                val surahId = metadata?.surahId
                val albumId = metadata?.albumId
                val timings = metadata?.verseTimings ?: emptyList()

                if (metadata != null && surahId != null && source != null) {
                    val surah = quranRepository.getSurahById(surahId)
                    currentSurah.value = surah

                    val trackId = metadata.id ?: surahId.toString()
                    val albumIdVal = metadata.albumId ?: ""

                    val audioUrl = when (source) {
                        is AudioSource.RemoteUrl -> source.url
                        is AudioSource.LocalFile -> source.path
                        is AudioSource.LocalResource -> source.name
                    }
                    val track = dev.sayed.uns.entity.SurahTrack(
                        id = trackId,
                        albumId = albumIdVal,
                        surahNumber = surahId,
                        title = metadata.title,
                        audioUrl = audioUrl,
                        durationMs = playerState.durationMs,
                        hasVerseTiming = metadata.verseTimings.isNotEmpty(),
                        verseTimings = metadata.verseTimings,
                        album = dev.sayed.uns.entity.RecitationAlbum(
                            id = albumIdVal,
                            reciterId = "",
                            riwaya = dev.sayed.uns.entity.Riwaya("", "", "", null),
                            title = metadata.albumName ?: metadata.title,
                            coverImageUrl = metadata.imageUrl ?: "",
                            surahsCount = 114,
                            type = "",
                            externalId = null,
                            reciter = dev.sayed.uns.entity.Reciter(
                                id = "",
                                name = metadata.artist,
                                photoUrl = metadata.imageUrl ?: "",
                                bio = null,
                                country = null
                            )
                        )
                    )
                    viewModelScope.launch {
                        historyRepository.addHistoryTrack(track)
                    }

                    playEventJob?.cancel()
                    if (lastRecordedTrackId != trackId) {
                        playEventJob = viewModelScope.launch {
                            val duration = playerState.durationMs
                            val thresholdMs = if (duration > 0) {
                                minOf(duration / 2, 30_000L).coerceAtLeast(5_000L)
                            } else {
                                15_000L
                            }
                            delay(thresholdMs)
                            if (lastRecordedTrackId != trackId) {
                                lastRecordedTrackId = trackId
                                try {
                                    trackRepository.recordPlayEvent(trackId)
                                } catch (_: Exception) {}
                            }
                        }
                    }

                    favoriteRepository.isFavorite(trackId, albumIdVal)
                        .onEach { isFav ->
                            updateState { it.copy(isFavorite = isFav) }
                        }
                        .launchIn(viewModelScope)

                    if (timings.isNotEmpty()) {
                        updateState { it.copy(verseTimings = timings.map { t -> t.toPlayerVerseTimingUiState() }) }
                    } else if (albumId != null) {
                        fetchTimings(surahId, albumId)
                    }
                } else {
                    currentSurah.value = null
                    updateState {
                        it.copy(
                            verseTimings = emptyList(),
                            activeVerseNumber = -1,
                            activeVerseText = null,
                            isFavorite = false
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchTimings(surahId: Int, albumId: String) {
        tryToCall(
            block = { trackRepository.getVerseTimings(surahId, albumId).first() },
            onSuccess = { timings ->
                updateState { it.copy(verseTimings = timings.map { t -> t.toPlayerVerseTimingUiState() }) }
            },
            onError = { e ->
                sendEffect(PlayerUiEffect.ShowError(e.message ?: "Failed to fetch timings"))
            }
        )
    }

    override fun onBackClick() {
        sendEffect(PlayerUiEffect.NavigateBack)
    }

    override fun onPlayPauseClick() {
        val state = playerState.value
        if (state.status == dev.sayed.uns.player.AudioPlayerStatus.PLAYING) {
            audioPlayer.pause()
        } else {
            audioPlayer.resume()
        }
    }

    override fun onSeek(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    override fun onSeekForward10() {
        val currentPos = playerState.value.currentPositionMs
        val totalDuration = playerState.value.durationMs
        val targetPos = (currentPos + 10_000L).coerceAtMost(totalDuration)
        audioPlayer.seekTo(targetPos)
    }

    override fun onSeekBackward10() {
        val currentPos = playerState.value.currentPositionMs
        val targetPos = (currentPos - 10_000L).coerceAtLeast(0L)
        audioPlayer.seekTo(targetPos)
    }

    override fun onPlaybackSpeedChange(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
    }

    override fun onSleepTimerSelect(option: SleepTimerOption) {
        audioPlayer.setSleepTimer(option)
    }

    override fun onNextClick() {
        audioPlayer.next()
    }

    override fun onPreviousClick() {
        audioPlayer.previous()
    }

    override fun onRepeatClick() {
        val currentMode = audioPlayer.playerState.value.repeatMode
        val nextMode = if (currentMode == RepeatMode.OFF) RepeatMode.ONE else RepeatMode.OFF
        audioPlayer.setRepeatMode(nextMode)
    }

    override fun onShuffleClick() {
        val currentShuffle = audioPlayer.playerState.value.shuffleEnabled
        audioPlayer.setShuffleEnabled(!currentShuffle)
    }

    override fun onFavoriteClick(trackId: String) {
        viewModelScope.launch {
            val state = playerState.value
            val metadata = audioPlayer.playerState.value.currentSource?.metadata
            val audioUrl = when (val source = audioPlayer.playerState.value.currentSource) {
                is AudioSource.RemoteUrl -> source.url
                is AudioSource.LocalFile -> source.path
                is AudioSource.LocalResource -> source.name
                null -> ""
            }
            val id = metadata?.id ?: trackId
            val albumIdVal = metadata?.albumId ?: ""
            val track = dev.sayed.uns.entity.SurahTrack(
                id = id,
                albumId = albumIdVal,
                surahNumber = metadata?.surahId ?: 1,
                title = metadata?.title ?: "",
                audioUrl = audioUrl,
                durationMs = state.durationMs,
                hasVerseTiming = false,
                verseTimings = null,
                album = dev.sayed.uns.entity.RecitationAlbum(
                    id = albumIdVal,
                    reciterId = "",
                    riwaya = dev.sayed.uns.entity.Riwaya("", "", "", null),
                    title = metadata?.albumName ?: (metadata?.title ?: ""),
                    coverImageUrl = metadata?.imageUrl ?: "",
                    surahsCount = 114,
                    type = "",
                    externalId = null,
                    reciter = dev.sayed.uns.entity.Reciter(
                        id = "",
                        name = metadata?.artist ?: "",
                        photoUrl = metadata?.imageUrl ?: "",
                        bio = null,
                        country = null
                    )
                )
            )
            if (screenState.value.isFavorite) {
                favoriteRepository.removeFromFavorites(id, albumIdVal)
            } else {
                favoriteRepository.addToFavorites(track)
            }
        }
    }

    override fun onVerseClick(verseNumber: Int) {
        val timing = screenState.value.verseTimings.find { t -> t.verseNumber == verseNumber }
        timing?.let {
            audioPlayer.seekTo(it.startTimeMs)
        }
    }

    override fun onExpandLyrics() {
        sendEffect(PlayerUiEffect.ExpandLyrics)
    }

    override fun onVolumeClick() {}

    override fun onBackgroundThemeClick() {}

    override fun onWallpaperClick() {
        updateState { it.copy(isWallpaperSheetOpen = true) }
    }

    override fun onWallpaperSelect(wallpaperUrl: String?) {
        updateState { it.copy(selectedWallpaperUrl = wallpaperUrl) }
    }

    override fun onDismissWallpaperSheet() {
        updateState { it.copy(isWallpaperSheetOpen = false) }
    }

    override fun onQueueClick() {}

    override fun onShareClick() {}
}
