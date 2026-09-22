package dev.sayed.uns.presentation.screens.lyrics.model

data class LyricsSurahUiState(
    val id: Int,
    val verses: List<LyricsVerseUiState> = emptyList()
)
