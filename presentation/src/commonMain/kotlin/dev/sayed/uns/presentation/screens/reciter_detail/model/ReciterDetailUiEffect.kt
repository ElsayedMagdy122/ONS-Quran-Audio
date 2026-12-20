package dev.sayed.uns.presentation.screens.reciter_detail.model

sealed interface ReciterDetailUiEffect {
    data object NavigateBack : ReciterDetailUiEffect
    data class NavigateToAlbum(val albumId: String) : ReciterDetailUiEffect
    data class NavigateToReciter(val reciterId: String) : ReciterDetailUiEffect
    data object NavigateToAllReciters : ReciterDetailUiEffect
}
