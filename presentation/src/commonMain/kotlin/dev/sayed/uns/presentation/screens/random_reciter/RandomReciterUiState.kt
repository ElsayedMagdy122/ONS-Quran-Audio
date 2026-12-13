package dev.sayed.uns.presentation.screens.random_reciter

import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState

data class RandomReciterUiState(
    val reciters: List<HomeReciterUiState> = emptyList(),
    val selectedReciter: HomeReciterUiState? = null,
    val selectedIndex: Int = 0,
    val isLoading: Boolean = true,
    val isSpinning: Boolean = false,
    val hasStarted: Boolean = false,
    val error: String? = null
)
