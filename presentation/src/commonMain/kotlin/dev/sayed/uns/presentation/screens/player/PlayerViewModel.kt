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
    private val listeningStatsRepository: dev.sayed.uns.repository.ListeningStatsRepository,
    private val userRepository: dev.sayed.uns.repository.UserRepository,
    private val subscriptionRepository: dev.sayed.uns.repository.SubscriptionRepository
) : BaseViewModel<PlayerUiState, PlayerUiEffect>(PlayerUiState()), PlayerInteractionListener {

    val playerState: StateFlow<AudioPlayerUiState> = audioPlayer.playerState
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioPlayerUiState())

    private val currentSurah = MutableStateFlow<dev.sayed.uns.entity.Surah?>(null)
    private var lastHistoryTrackId: String? = null

    private var activeTrackId: String? = null
    private var activeTrackTitle: String? = null
    private var activeReciterId: String? = null
    private var activeReciterName: String? = null
    private var activeReciterImageUrl: String? = null
    private var trackingJob: kotlinx.coroutines.Job? = null
    private var sessionElapsedSeconds = 0
    private var lastFlushedSeconds = 0
    private var currentSessionDbId: Long = 0L

    init {
        observeCurrentSource()
        observeActiveVerse()
        fetchWallpapers()
        observePlaybackForInsights()
        observeSelectedWallpaper()
    }

    override fun onCleared() {
        super.onCleared()
        stopTrackingAndFlush()
    }

    private fun observePlaybackForInsights() {
        audioPlayer.playerState
            .map { state ->
                val isPlaying = state.status == AudioPlayerStatus.PLAYING
                val metadata = state.currentSource?.metadata
                Pair(isPlaying, metadata)
            }
            .distinctUntilChanged()
            .onEach { (isPlaying, metadata) ->
                if (isPlaying && metadata != null) {
                    val newTitle = metadata.title.ifEmpty { "تلاوة قرآنية" }
                    val newReciterName = metadata.artist.ifEmpty { "قارئ" }
                    val newReciterId = metadata.reciterId ?: metadata.albumId ?: "1"
                    val newImageUrl = metadata.imageUrl ?: ""
                    val newTrackId = metadata.id

                    if (activeTrackTitle != null && activeTrackTitle != newTitle) {
                        stopTrackingAndFlush()
                    }

                    activeTrackId = newTrackId
                    activeTrackTitle = newTitle
                    activeReciterName = newReciterName
                    activeReciterId = newReciterId
                    activeReciterImageUrl = newImageUrl

                    if (trackingJob == null || trackingJob?.isActive != true) {
                        trackingJob = viewModelScope.launch {
                            while (true) {
                                delay(1000L)
                                sessionElapsedSeconds++

                                if (sessionElapsedSeconds % 5 == 0) {
                                    saveSessionLive()
                                }

                                if (sessionElapsedSeconds - lastFlushedSeconds >= 30) {
                                    flushSupabasePlayEvent()
                                }
                            }
                        }
                    }
                } else {
                    stopTrackingAndFlush()
                }
            }
            .launchIn(viewModelScope)
    }

    private fun saveSessionLive() {
        if (sessionElapsedSeconds >= 2 && activeTrackTitle != null) {
            val title = activeTrackTitle ?: "تلاوة"
            val rId = activeReciterId ?: "1"
            val rName = activeReciterName ?: "قارئ"
            val rImg = activeReciterImageUrl ?: ""
            val secs = sessionElapsedSeconds
            val dbId = currentSessionDbId

            viewModelScope.launch {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                    try {
                        val returnedId = listeningStatsRepository.recordOrUpdateListeningSession(
                            sessionId = dbId,
                            surahName = title,
                            reciterId = rId,
                            reciterName = rName,
                            reciterImageUrl = rImg,
                            durationSeconds = secs
                        )
                        currentSessionDbId = returnedId
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun flushSupabasePlayEvent() {
        val delta = sessionElapsedSeconds - lastFlushedSeconds
        val trackId = activeTrackId
        if (delta >= 1 && !trackId.isNullOrEmpty()) {
            println("UNS_DEBUG: FLUSHING PLAY EVENT -> delta=$delta, trackId=$trackId")
            val secsToLog = delta
            lastFlushedSeconds = sessionElapsedSeconds
            viewModelScope.launch {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                    try {
                        val res = userRepository.logPlayEvent(trackId, secsToLog)
                        println("UNS_DEBUG: logPlayEvent Result = $res")
                    } catch (e: Throwable) {
                        println("UNS_DEBUG: logPlayEvent Exception = ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun stopTrackingAndFlush() {
        trackingJob?.cancel()
        trackingJob = null
        saveSessionLive()
        flushSupabasePlayEvent()
        currentSessionDbId = 0L
        sessionElapsedSeconds = 0
        lastFlushedSeconds = 0
        activeTrackId = null
        activeTrackTitle = null
    }

    private fun fetchWallpapers() {
        updateState { it.copy(isWallpapersLoading = true) }
        wallpaperRepository.getWallpapers()
            .onEach { remoteWallpapers ->
                if (remoteWallpapers.isNotEmpty()) {
                    val wallpaperItems = remoteWallpapers.map { w ->
                        dev.sayed.uns.presentation.screens.player.components.WallpaperItem(
                            id = w.id,
                            title = w.title,
                            category = w.category,
                            imageUrl = w.url,
                            isVideo = w.isVideo,
                            isFree = w.isFree,
                            aspectRatio = w.aspectRatio
                        )
                    }
                    updateState { it.copy(wallpapers = wallpaperItems, isWallpapersLoading = false) }
                } else {
                    updateState { it.copy(isWallpapersLoading = false) }
                }
            }
            .catch { _ ->
                updateState { it.copy(isWallpapersLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeSelectedWallpaper() {
        wallpaperRepository.getSelectedWallpaper()
            .onEach { wallpaperUrl ->
                updateState { it.copy(selectedWallpaperUrl = wallpaperUrl) }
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
                    updateState { it.copy(currentSurah = surah, selectedStartVerse = null, selectedEndVerse = null) }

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
                            riwaya = dev.sayed.uns.entity.Riwaya("", ""),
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
                    if (lastHistoryTrackId != trackId && playerState.durationMs > 0) {
                        lastHistoryTrackId = trackId
                        viewModelScope.launch {
                            historyRepository.addHistoryTrack(track)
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
                            isFavorite = false,
                            currentSurah = null,
                            selectedStartVerse = null,
                            selectedEndVerse = null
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
                    riwaya = dev.sayed.uns.entity.Riwaya("", ""),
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
        if (wallpaperUrl != null) {
            val matched = screenState.value.wallpapers.firstOrNull {
                it.imageUrl == wallpaperUrl || it.id == wallpaperUrl
            }
            if (matched != null && !matched.isFree && !subscriptionRepository.isSubscribed.value) {
                sendEffect(PlayerUiEffect.OpenSubscriptionPaywall)
                return
            }
        }
        viewModelScope.launch {
            wallpaperRepository.saveSelectedWallpaper(wallpaperUrl)
        }
    }

    override fun onDismissWallpaperSheet() {
        updateState { it.copy(isWallpaperSheetOpen = false) }
    }

    override fun onRetryWallpapers() {
        fetchWallpapers()
    }

    override fun onQueueClick() {
        onOpenVerseSelection()
    }

    override fun onShareClick() {}

    override fun onOpenVerseSelection() {
        updateState { it.copy(isVerseSelectionSheetOpen = true) }
    }

    override fun onDismissVerseSelection() {
        updateState { it.copy(isVerseSelectionSheetOpen = false) }
    }

    override fun onSelectStartVerse(verseNumber: Int) {
        updateState {
            val currentEnd = it.selectedEndVerse
            it.copy(
                selectedStartVerse = verseNumber,
                selectedEndVerse = if (currentEnd != null && currentEnd < verseNumber) null else currentEnd
            )
        }
    }

    override fun onSelectEndVerse(verseNumber: Int) {
        val startVerse = screenState.value.selectedStartVerse
        if (startVerse != null && verseNumber < startVerse) {
            sendEffect(PlayerUiEffect.ShowSnackbar("لا يمكن أن تكون آية النهاية أقل من آية البداية"))
            return
        }
        updateState { it.copy(selectedEndVerse = verseNumber) }
    }

    override fun onPlayVerseRange(startVerse: Int, endVerse: Int?) {
        if (endVerse != null && endVerse < startVerse) {
            sendEffect(PlayerUiEffect.ShowSnackbar("لا يمكن أن تكون آية النهاية أقل من آية البداية"))
            return
        }
        updateState {
            it.copy(
                selectedStartVerse = startVerse,
                selectedEndVerse = endVerse,
                isVerseSelectionSheetOpen = false
            )
        }
        onVerseClick(startVerse)
    }
}
