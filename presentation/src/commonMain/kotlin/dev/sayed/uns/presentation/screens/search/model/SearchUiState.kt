package dev.sayed.uns.presentation.screens.search.model

import androidx.paging.PagingData
import dev.sayed.uns.presentation.screens.home.model.AlbumUiState
import dev.sayed.uns.presentation.screens.home.model.ReciterUiState
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class SearchUiState(
    val query: String = "",
    val selectedCategory: SearchCategory = SearchCategory.TRACKS,
    val isLoading: Boolean = false,
    val isNetworkError: Boolean = false,
    val isSearchBarFocused: Boolean = false,
    val status: ScreenStatus = ScreenStatus.INITIAL,
    val tracksPagingFlow: Flow<PagingData<TrackUiState>> = emptyFlow(),
    val albumsPagingFlow: Flow<PagingData<AlbumUiState>> = emptyFlow(),
    val recitersPagingFlow: Flow<PagingData<ReciterUiState>> = emptyFlow(),
    val searchHistory: List<String> = emptyList()
) {
    enum class ScreenStatus {
        INITIAL,
        HISTORY,
        RESULT,
        LOADING,
        FAILED
    }

    enum class SearchCategory(val title: String) {
        TRACKS("تراكات"),
        ALBUMS("ألبومات"),
        RECITERS("قراء")
    }
}
