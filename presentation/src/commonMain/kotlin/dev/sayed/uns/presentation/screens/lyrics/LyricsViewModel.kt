package dev.sayed.uns.presentation.screens.lyrics

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.lyrics.mapper.toLyricsSurahUiState
import dev.sayed.uns.presentation.screens.lyrics.mapper.toLyricsVerseTimingUiState
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiEffect
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LyricsViewModel(
    private val audioPlayer: AudioPlayer,
    private val trackRepository: TrackRepository,
    private val quranRepository: QuranRepository
) : BaseViewModel<LyricsUiState, LyricsUiEffect>(LyricsUiState()) {

    val playerState: StateFlow<AudioPlayerState> = audioPlayer.playerState

    init {
        observeCurrentSource()
        observeActiveVerse()
    }

    private fun observeActiveVerse() {
        combine(playerState, screenState) { pState, sState ->
            val timings = sState.verseTimings
            val currentPos = pState.currentPositionMs

            if (timings.isNotEmpty()) {
                val activeTiming = timings.find {
                    currentPos in it.startTimeMs..it.endTimeMs
                } ?: timings.filter { 
                    it.startTimeMs <= currentPos 
                }.maxByOrNull { it.startTimeMs }

                activeTiming?.verseNumber ?: -1
            } else -1
        }
        .distinctUntilChanged()
        .onEach { verseNumber ->
            updateState { it.copy(activeVerseNumber = verseNumber) }
        }
        .launchIn(viewModelScope)
    }

    private fun observeCurrentSource() {
        playerState.map { it.currentSource }
            .distinctUntilChanged()
            .onEach { source ->
                val metadata = source?.metadata
                val surahId = metadata?.surahId
                val albumId = metadata?.albumId
                val timings = metadata?.verseTimings ?: emptyList()

                if (surahId != null) {
                    loadSurah(surahId)
                    if (timings.isNotEmpty()) {
                        updateState { it.copy(verseTimings = timings.map { t -> t.toLyricsVerseTimingUiState() }) }
                    } else if (albumId != null) {
                        fetchTimings(surahId, albumId)
                    }
                } else {
                    updateState { it.copy(currentSurah = null, verseTimings = emptyList(), activeVerseNumber = -1, isSurahLoading = false) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadSurah(surahId: Int) {
        viewModelScope.launch {
            try {
                updateState { it.copy(isSurahLoading = true) }
                val surah = quranRepository.getSurahById(surahId)
                updateState { it.copy(currentSurah = surah?.toLyricsSurahUiState(), isSurahLoading = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                updateState { it.copy(isSurahLoading = false) }
            }
        }
    }

    private fun fetchTimings(surahId: Int, albumId: String) {
        tryToCall(
            block = { trackRepository.getVerseTimings(surahId, albumId).first() },
            onSuccess = { timings ->
                updateState { it.copy(verseTimings = timings.map { t -> t.toLyricsVerseTimingUiState() }) }
            },
            onError = { e ->
                sendEffect(LyricsUiEffect.ShowError(e.message ?: "Failed to fetch timings"))
            }
        )
    }
}
