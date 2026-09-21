package dev.sayed.uns.presentation.screens.search

import dev.sayed.uns.presentation.screens.search.model.SearchUiState.SearchCategory

interface SearchInteractionListener {
    fun onQueryChanged(query: String)
    fun onSearch()
    fun onCancelSearch()
    fun onHistoryItemClick(query: String)
    fun onClearHistory()
    fun onFocusChange(isFocused: Boolean)
    fun onRefresh()
    fun onCategoryChanged(category: SearchCategory)
    fun onTrackClick(trackId: String)
    fun onAlbumClick(albumId: String)
    fun onReciterClick(reciterId: String)
}
