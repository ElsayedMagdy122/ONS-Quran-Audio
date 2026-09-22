package dev.sayed.uns.presentation.screens.lyrics.model

data class LyricsUiState(
    val currentSurah: LyricsSurahUiState? = null,
    val verseTimings: List<LyricsVerseTimingUiState> = emptyList(),
    val activeVerseNumber: Int = -1,
    val isSurahLoading: Boolean = false,
    val error: String? = null
)

sealed interface LyricsUiEffect {
    data class ShowError(val message: String) : LyricsUiEffect
}
