package dev.sayed.uns.presentation.screens.player.model

data class PlayerUiState(
    val verseTimings: List<PlayerVerseTimingUiState> = emptyList(),
    val activeVerseNumber: Int = -1,
    val activeVerseText: String? = null,
    val isFavorite: Boolean = false,
    val error: String? = null
)
