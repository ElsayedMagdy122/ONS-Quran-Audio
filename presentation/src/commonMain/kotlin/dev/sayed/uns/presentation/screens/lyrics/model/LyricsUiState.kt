package dev.sayed.uns.presentation.screens.lyrics.model

import dev.sayed.uns.entity.Surah
import dev.sayed.uns.entity.VerseTiming

data class LyricsUiState(
    val currentSurah: Surah? = null,
    val verseTimings: List<VerseTiming> = emptyList(),
    val activeVerseNumber: Int = -1,
    val isSurahLoading: Boolean = false,
    val error: String? = null
)

sealed interface LyricsUiEffect {
    data class ShowError(val message: String) : LyricsUiEffect
}
