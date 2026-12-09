package dev.sayed.uns.presentation.screens.reciter_detail.model

data class ReciterDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val reciterId: String = "",
    val reciterName: String = "",
    val reciterRole: String = "قارئ قرآن",
    val photoUrl: String = "",
    val birthDate: String? = null,
    val country: String? = null,
    val bio: String? = null,
    val isBioExpanded: Boolean = false,
    val albums: List<ReciterDetailAlbumUiState> = emptyList(),
    val errorMessage: String? = null
)
