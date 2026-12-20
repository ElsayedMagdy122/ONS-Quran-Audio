package dev.sayed.uns.presentation.screens.downloads.model

sealed interface DownloadsUiEffect {
    /** Show a short snackbar message */
    data class ShowSnackbar(val message: String) : DownloadsUiEffect

    /** Navigate back */
    data object NavigateBack : DownloadsUiEffect
}
