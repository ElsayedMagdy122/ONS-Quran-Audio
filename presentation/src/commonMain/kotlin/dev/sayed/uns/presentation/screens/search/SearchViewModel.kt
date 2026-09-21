package dev.sayed.uns.presentation.screens.search

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.search.model.SearchUiEffect
import dev.sayed.uns.presentation.screens.search.model.SearchUiState
import dev.sayed.uns.presentation.screens.search.model.SearchUiState.ScreenStatus
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.SearchHistoryRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SearchViewModel(
    private val trackRepository: TrackRepository,
    private val albumRepository: AlbumRepository,
    private val reciterRepository: ReciterRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : BaseViewModel<SearchUiState, SearchUiEffect>(SearchUiState()), SearchInteractionListener {

    private val queryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            searchHistoryRepository.getSearchHistory().collect { history ->
                updateState { it.copy(searchHistory = history) }
            }
        }

        val trimmedQueryFlow = queryFlow
            .map { it.trim() }
            .distinctUntilChanged()

        updateState {
            it.copy(
                tracksPagingFlow = createSearchFlow(trimmedQueryFlow) { query ->
                    createSearchPager(
                        query = query,
                        fetchData = { page, size -> trackRepository.searchTracks(query, page, size).first() },
                        mapToUiState = { track -> track.toUiState() },
                        onFirstPageLoaded = {
                            searchHistoryRepository.addToSearchHistory(query)
                        }
                    )
                },
                albumsPagingFlow = createSearchFlow(trimmedQueryFlow) { query ->
                    createSearchPager(
                        query = query,
                        fetchData = { page, size -> albumRepository.searchAlbums(query, page, size).first() },
                        mapToUiState = { album -> album.toUiState() }
                    )
                },
                recitersPagingFlow = createSearchFlow(trimmedQueryFlow) { query ->
                    createSearchPager(
                        query = query,
                        fetchData = { page, size -> reciterRepository.searchReciters(query, page, size).first() },
                        mapToUiState = { reciter -> reciter.toUiState() }
                    )
                }
            )
        }
    }

    override fun onQueryChanged(query: String) {
        updateState { it.copy(query = query, isNetworkError = false) }
        queryFlow.value = query
        if (query.isBlank()) {
            updateState { it.copy(status = if (it.isSearchBarFocused) ScreenStatus.HISTORY else ScreenStatus.INITIAL) }
        }
    }

    override fun onSearch() {
        if (screenState.value.query.isNotBlank()) {
            sendEffect(SearchUiEffect.HideKeyboard)
            updateState { it.copy(status = ScreenStatus.RESULT) }
        }
    }

    override fun onCancelSearch() {
        updateState { it.copy(query = "", status = ScreenStatus.INITIAL, isSearchBarFocused = false) }
        queryFlow.value = ""
        sendEffect(SearchUiEffect.HideKeyboard)
    }

    override fun onHistoryItemClick(query: String) {
        onQueryChanged(query)
        onSearch()
    }

    override fun onClearHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearSearchHistory()
        }
    }

    override fun onFocusChange(isFocused: Boolean) {
        updateState { 
            it.copy(
                isSearchBarFocused = isFocused,
                status = when {
                    it.query.isNotEmpty() -> ScreenStatus.RESULT
                    isFocused -> ScreenStatus.HISTORY
                    else -> ScreenStatus.INITIAL
                }
            )
        }
    }

    override fun onRefresh() {
        onSearch()
    }

    override fun onCategoryChanged(category: SearchUiState.SearchCategory) {
        updateState { it.copy(selectedCategory = category) }
    }

    override fun onTrackClick(trackId: String) {
        sendEffect(SearchUiEffect.NavigateToTrack(trackId))
    }

    override fun onAlbumClick(albumId: String) {
        sendEffect(SearchUiEffect.NavigateToAlbum(albumId))
    }

    override fun onReciterClick(reciterId: String) {
        sendEffect(SearchUiEffect.NavigateToReciter(reciterId))
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class, kotlinx.coroutines.FlowPreview::class)
    private fun <R : Any> createSearchFlow(
        queryFlow: Flow<String>,
        createPager: (String) -> Pager<Int, R>
    ): Flow<PagingData<R>> {
        return queryFlow
            .debounce(500)
            .flatMapLatest { query ->
                if (query.isBlank()) emptyFlow()
                else createPager(query).flow
            }.cachedIn(viewModelScope)
    }

    private fun <T : Any, R : Any> createSearchPager(
        query: String,
        fetchData: suspend (page: Int, loadSize: Int) -> List<T>,
        mapToUiState: (T) -> R,
        onFirstPageLoaded: (suspend (List<T>) -> Unit)? = null
    ): Pager<Int, R> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                object : androidx.paging.PagingSource<Int, R>() {
                    override fun getRefreshKey(state: androidx.paging.PagingState<Int, R>): Int? = null
                    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, R> {
                        val page = params.key ?: 1
                        return try {
                            updateState { it.copy(status = if (page == 1) ScreenStatus.LOADING else it.status, isNetworkError = false) }
                            val data = fetchData(page, params.loadSize)

                            if (page == 1 && data.isNotEmpty() && query.isNotBlank()) {
                                onFirstPageLoaded?.invoke(data)
                            }

                            val uiData = data.map(mapToUiState)
                            updateState { it.copy(status = ScreenStatus.RESULT) }
                            LoadResult.Page(
                                data = uiData,
                                prevKey = if (page == 1) null else page - 1,
                                nextKey = if (data.isEmpty()) null else page + 1
                            )
                        } catch (t: Throwable) {
                            updateState { it.copy(status = if (page == 1) ScreenStatus.FAILED else it.status, isNetworkError = page == 1) }
                            LoadResult.Error(t)
                        }
                    }
                }
            }
        )
    }
}
