package dev.sayed.uns.presentation.screens.player

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepository
import dev.sayed.uns.presentation.screens.player.mapper.toPlayerVerseTimingUiState
import dev.sayed.uns.presentation.screens.player.mapper.toUiState
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerUiState
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*

class PlayerViewModel(
    private val audioPlayer: AudioPlayer,
    private val trackRepository: TrackRepository,
    private val quranRepository: QuranRepository
) : BaseViewModel<PlayerUiState, PlayerUiEffect>(PlayerUiState()), PlayerInteractionListener {

    val playerState: StateFlow<AudioPlayerUiState> = audioPlayer.playerState
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioPlayerUiState())

    private val currentSurah = MutableStateFlow<dev.sayed.uns.entity.Surah?>(null)

    init {
        observeCurrentSource()
        observeActiveVerse()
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
            updateState { it.copy(activeVerseNumber = verseNumber, activeVerseText = verseText) }
        }
        .launchIn(viewModelScope)
    }

    private fun observeCurrentSource() {
        audioPlayer.playerState.map { it.currentSource }
            .distinctUntilChanged()
            .onEach { source ->
                val metadata = source?.metadata
                val surahId = metadata?.surahId
                val albumId = metadata?.albumId
                val timings = metadata?.verseTimings ?: emptyList()

                if (surahId != null) {
                    val surah = quranRepository.getSurahById(surahId)
                    currentSurah.value = surah
                    
                    if (timings.isNotEmpty()) {
                        updateState { it.copy(verseTimings = timings.map { t -> t.toPlayerVerseTimingUiState() }) }
                    } else if (albumId != null) {
                        fetchTimings(surahId, albumId)
                    }
                } else {
                    currentSurah.value = null
                    updateState { it.copy(verseTimings = emptyList(), activeVerseNumber = -1, activeVerseText = null) }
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

    override fun onNextClick() {
        // TODO: Implement next
    }

    override fun onPreviousClick() {
        // TODO: Implement previous
    }

    override fun onRepeatClick() {
        // TODO: Implement repeat logic in AudioPlayer
    }

    override fun onShuffleClick() {
        // TODO: Implement shuffle logic in AudioPlayer
    }

    override fun onFavoriteClick(trackId: String) {
        // TODO: Implement favorite logic
    }

    override fun onVerseClick(verseNumber: Int) {
        val timing = screenState.value.verseTimings.find { it.verseNumber == verseNumber }
        timing?.let {
            audioPlayer.seekTo(it.startTimeMs)
        }
    }

    override fun onExpandLyrics() {
        sendEffect(PlayerUiEffect.ExpandLyrics)
    }
}
