package dev.sayed.uns.presentation.screens.lyrics

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.Surah
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.presentation.base.BaseViewModel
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
    }

    private fun observeCurrentSource() {
        playerState.map { it.currentSource }
            .distinctUntilChanged()
            .onEach { source ->
                val metadata = source?.metadata
                val surahId = metadata?.surahId
                val reciterName = metadata?.artist
                val timings = metadata?.verseTimings ?: emptyList()

                if (surahId != null) {
                    loadSurah(surahId)
                    if (timings.isNotEmpty()) {
                        updateState { it.copy(verseTimings = timings) }
                    } else if (reciterName != null) {
                        fetchTimings(surahId, reciterName)
                    }
                } else {
                    updateState { it.copy(currentSurah = null, verseTimings = emptyList(), isSurahLoading = false) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadSurah(surahId: Int) {
        viewModelScope.launch {
            try {
                updateState { it.copy(isSurahLoading = true) }
                val surah = quranRepository.getSurahById(surahId)
                updateState { it.copy(currentSurah = surah, isSurahLoading = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                updateState { it.copy(isSurahLoading = false) }
            }
        }
    }

    private fun fetchTimings(surahId: Int, reciterName: String) {
        tryToCall(
            block = { trackRepository.getVerseTimings(surahId, reciterName).first() },
            onSuccess = { timings ->
                updateState { it.copy(verseTimings = timings) }
            },
            onError = { e ->
                sendEffect(LyricsUiEffect.ShowError(e.message ?: "Failed to fetch timings"))
            }
        )
    }
}
