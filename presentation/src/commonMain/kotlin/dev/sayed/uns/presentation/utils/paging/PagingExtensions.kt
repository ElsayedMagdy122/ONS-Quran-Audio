package dev.sayed.uns.presentation.utils.paging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Creates a cached [PagingData] flow from a pagination fetch function in the Presentation layer.
 *
 * @param T The domain entity type returned by the repository.
 * @param R The UI State model type rendered by Compose.
 * @param pageSize Default page size (defaults to 20).
 * @param fetchData Suspend function fetching domain entities for a page and page size.
 * @param mapToUiState Function mapping domain entity T to UI State model R.
 * @param onPageLoaded Optional callback invoked after a page of domain entities is loaded.
 */
fun <T : Any, R : Any> ViewModel.createPagingFlow(
    pageSize: Int = 20,
    fetchData: suspend (page: Int, pageSize: Int) -> List<T>,
    mapToUiState: (T) -> R,
    onPageLoaded: (suspend (page: Int, items: List<T>) -> Unit)? = null
): Flow<PagingData<R>> {
    return Pager(
        config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
        pagingSourceFactory = {
            UnsPagingSource(
                fetchData = fetchData,
                onPageLoaded = onPageLoaded
            )
        }
    ).flow.map { pagingData ->
        pagingData.map(mapToUiState)
    }.cachedIn(viewModelScope)
}
