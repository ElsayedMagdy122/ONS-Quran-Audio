package dev.sayed.uns.presentation.screens.downloads.model

data class DownloadsUiState(
    val isLoading: Boolean = true,
    val downloads: List<DownloadTrackUiState> = emptyList(),
    val errorMessage: String? = null,
    val showDeleteConfirmDialog: Boolean = false,
    val trackIdPendingDelete: String? = null
)
