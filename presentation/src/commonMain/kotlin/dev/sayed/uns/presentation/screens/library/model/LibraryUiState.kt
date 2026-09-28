package dev.sayed.uns.presentation.screens.library.model

data class LibraryListUiState(
    val id: String,
    val title: String,
    val itemCount: Int,
    val imageUrl: String? = null
)

data class LibraryUiState(
    val isLoading: Boolean = false,
    val showCreateListBottomSheet: Boolean = false,
    val listName: String = "",
    val showSnackBar: Boolean = false,
    val snackMessageId: String = "",
    val lists: List<LibraryListUiState> = emptyList()
)
