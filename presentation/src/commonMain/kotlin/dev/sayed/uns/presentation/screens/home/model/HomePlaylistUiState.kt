package dev.sayed.uns.presentation.screens.home.model

data class HomePlaylistUiState(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val rating: String? = "7.5"
)
