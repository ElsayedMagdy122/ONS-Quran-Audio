package dev.sayed.uns.presentation.screens.player.model

import dev.sayed.uns.entity.VerseTiming

data class PlayerUiState(
    val verseTimings: List<VerseTiming> = emptyList(),
    val activeVerseNumber: Int = -1,
    val activeVerseText: String? = null,
    val error: String? = null
)