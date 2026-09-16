package dev.sayed.uns.presentation.screens.player

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerState
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepository
import dev.sayed.uns.presentation.screens.player.mapper.toUiState
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PlayerUiState(
    val verseTimings: List<VerseTiming> = emptyList(),
    val activeVerseText: String? = null,
    val error: String? = null
)

sealed interface PlayerUiEffect {
    data class ShowError(val message: String) : PlayerUiEffect
}

class PlayerViewModel(
    private val audioPlayer: AudioPlayer,
    private val trackRepository: TrackRepository,
    private val quranRepository: QuranRepository
) : BaseViewModel<PlayerUiState, PlayerUiEffect>(PlayerUiState()) {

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
                    val startMs = if (it.startTimeMs < 100000) it.startTimeMs * 1000 else it.startTimeMs
                    val endMs = if (it.endTimeMs < 100000) it.endTimeMs * 1000 else it.endTimeMs
                    currentPos in startMs..endMs
                } ?: timings.filter { 
                    val startMs = if (it.startTimeMs < 100000) it.startTimeMs * 1000 else it.startTimeMs
                    startMs <= currentPos 
                }.maxByOrNull { it.startTimeMs }

                if (activeTiming != null) {
                    val verse = surah.verses.find { it.aya_no == activeTiming.verseNumber }
                    verse?.text?.replace(Regex("\\(\\d+\\)"), "")?.trim()
                } else null
            } else null
        }
        .distinctUntilChanged()
        .onEach { verseText ->
            updateState { it.copy(activeVerseText = verseText) }
        }
        .launchIn(viewModelScope)
    }

    private fun observeCurrentSource() {
        audioPlayer.playerState.map { it.currentSource }
            .distinctUntilChanged()
            .onEach { source ->
                val metadata = source?.metadata
                val surahId = metadata?.surahId
                val reciterName = metadata?.artist
                val timings = metadata?.verseTimings ?: emptyList()

                if (surahId != null) {
                    val surah = quranRepository.getSurahById(surahId)
                    currentSurah.value = surah
                    
                    if (timings.isNotEmpty()) {
                        updateState { it.copy(verseTimings = timings) }
                    } else if (reciterName != null) {
                        fetchTimings(surahId, reciterName)
                    }
                } else {
                    currentSurah.value = null
                    updateState { it.copy(verseTimings = emptyList()) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchTimings(surahId: Int, reciterName: String) {
        tryToCall(
            block = { trackRepository.getVerseTimings(surahId, reciterName).first() },
            onSuccess = { timings ->
                updateState { it.copy(verseTimings = timings) }
            },
            onError = { e ->
                sendEffect(PlayerUiEffect.ShowError(e.message ?: "Failed to fetch timings"))
            }
        )
    }

    fun playPause() {
        val state = playerState.value
        if (state.status == dev.sayed.uns.player.AudioPlayerStatus.PLAYING) {
            audioPlayer.pause()
        } else {
            audioPlayer.resume()
        }
    }

    fun seekTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }
}
