package dev.sayed.uns.presentation.screens.section_detail

import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState

data class SectionDetailUiState(
    val title: String = "",
    val sectionType: Route.SectionType = Route.SectionType.RECOMMENDED_ALBUMS,
    val isLoading: Boolean = true,
    val error: String? = null,
    val albums: List<HomeAlbumUiState> = emptyList(),
    val reciters: List<HomeReciterUiState> = emptyList(),
    val playlists: List<HomePlaylistUiState> = emptyList()
)
