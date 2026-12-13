package dev.sayed.uns.presentation.screens.library.model

data class LibraryListUiState(
    val id: String,
    val title: String,
    val itemCount: Int,
    val imageUrl: String? = null
)

data class LibraryItemUiState(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String? = null,
    val durationOrInfo: String? = null,
    val surahNumber: Int = 1,
    val audioUrl: String = "",
    val albumId: String = ""
)

data class LibraryUiState(
    val isLoading: Boolean = false,
    val showCreateListBottomSheet: Boolean = false,
    val listName: String = "",
    val showSnackBar: Boolean = false,
    val snackMessageId: String = "",
    val lists: List<LibraryListUiState> = emptyList(),
    val favorites: List<LibraryItemUiState> = emptyList(),
    val history: List<LibraryItemUiState> = emptyList(),
    val downloads: List<LibraryItemUiState> = emptyList(),
    val currentPlayingTrackId: String? = null,
    val isPlaying: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val trackIdPendingDelete: String? = null
)
