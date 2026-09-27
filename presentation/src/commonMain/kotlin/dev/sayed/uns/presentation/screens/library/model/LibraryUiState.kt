package dev.sayed.uns.presentation.screens.library.model

data class LibraryUiState(
    val isLoading: Boolean = false,
    val showCreateListBottomSheet: Boolean = false,
    val listName: String = "",
    val showSnackBar: Boolean = false,
    val snackMessageId: String = ""
)
