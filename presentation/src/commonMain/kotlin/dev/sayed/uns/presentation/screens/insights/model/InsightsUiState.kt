package dev.sayed.uns.presentation.screens.insights.model

import dev.sayed.uns.entity.SurahTrack

data class InsightsUiState(
    val isLoading: Boolean = false,
    val totalListeningMinutes: Long = 0L,
    val totalSurahsListened: Int = 0,
    val topReciterName: String = "",
    val historyTracks: List<SurahTrack> = emptyList(),
    val errorMessage: String? = null
)
