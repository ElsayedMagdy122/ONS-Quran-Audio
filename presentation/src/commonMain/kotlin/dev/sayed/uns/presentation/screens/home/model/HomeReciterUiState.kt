package dev.sayed.uns.presentation.screens.home.model

data class HomeReciterUiState(
    val id: String,
    val name: String,
    val imageUrl: String,
    val isNew: Boolean = false,
    val newBadgeText: String = "New"
)
