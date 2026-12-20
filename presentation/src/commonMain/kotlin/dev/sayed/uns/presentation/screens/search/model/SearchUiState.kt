package dev.sayed.uns.presentation.screens.search.model

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

import dev.sayed.uns.entity.DownloadedTrack
import org.jetbrains.compose.resources.StringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.tab_albums
import uns.presentation.generated.resources.tab_reciters
import uns.presentation.generated.resources.tab_surahs

data class SearchUiState(
    val query: String = "",
    val selectedCategory: SearchCategory = SearchCategory.SURAHS,
    val isLoading: Boolean = false,
    val isNetworkError: Boolean = false,
    val isSearchBarFocused: Boolean = false,
    val status: ScreenStatus = ScreenStatus.INITIAL,
    val tracksPagingFlow: Flow<PagingData<SearchTrackUiState>> = emptyFlow(),
    val albumsPagingFlow: Flow<PagingData<SearchAlbumUiState>> = emptyFlow(),
    val recitersPagingFlow: Flow<PagingData<SearchReciterUiState>> = emptyFlow(),
    val searchHistory: List<String> = emptyList(),
    val downloadedTracksMap: Map<String, DownloadedTrack> = emptyMap()
) {
    enum class ScreenStatus {
        INITIAL,
        HISTORY,
        RESULT,
        LOADING,
        FAILED
    }

    enum class SearchCategory(val titleRes: StringResource) {
        SURAHS(Res.string.tab_surahs),
        RECITERS(Res.string.tab_reciters),
        ALBUMS(Res.string.tab_albums)
    }
}
