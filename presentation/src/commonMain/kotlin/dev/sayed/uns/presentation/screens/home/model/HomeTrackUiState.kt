package dev.sayed.uns.presentation.screens.home.model

data class HomeTrackUiState(
    val id: String,
    val albumId: String,
    val surahNumber: Int,
    val title: String,
    val artist: String,
    val imageUrl: String,
    val audioUrl: String,
    val durationText: String,
    val durationMs: Long,
    val albumName: String? = null,
    val verseTimings: List<HomeVerseTimingUiState> = emptyList()
)
