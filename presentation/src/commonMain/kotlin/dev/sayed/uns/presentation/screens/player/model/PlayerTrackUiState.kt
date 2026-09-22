package dev.sayed.uns.presentation.screens.player.model

data class PlayerTrackUiState(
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
    val verseTimings: List<PlayerVerseTimingUiState> = emptyList()
)
