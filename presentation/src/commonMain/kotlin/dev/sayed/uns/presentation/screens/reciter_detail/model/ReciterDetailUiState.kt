package dev.sayed.uns.presentation.screens.reciter_detail.model

import dev.sayed.uns.presentation.screens.home.model.AlbumUiState

data class ReciterDetailUiState(
    val isLoading: Boolean = true,
    val reciterId: String = "",
    val reciterName: String = "",
    val reciterRole: String = "قارئ قرآن",
    val photoUrl: String = "",
    val birthDate: String? = null,
    val country: String? = null,
    val bio: String? = null,
    val isBioExpanded: Boolean = false,
    val albums: List<AlbumUiState> = emptyList(),
    val errorMessage: String? = null
)
