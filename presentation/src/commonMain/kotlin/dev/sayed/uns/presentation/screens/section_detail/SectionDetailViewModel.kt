package dev.sayed.uns.presentation.screens.section_detail

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.first

class SectionDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val albumRepository: AlbumRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository
) : BaseViewModel<SectionDetailUiState, SectionDetailUiEffect>(SectionDetailUiState()) {

    private val route = try {
        savedStateHandle.toRoute<Route.SectionDetail>()
    } catch (e: Exception) {
        null
    }

    init {
        val title = route?.title ?: ""
        val sectionType = try {
            Route.SectionType.valueOf(route?.sectionTypeName ?: Route.SectionType.RECOMMENDED_ALBUMS.name)
        } catch (e: Exception) {
            Route.SectionType.RECOMMENDED_ALBUMS
        }
        updateState { it.copy(title = title, sectionType = sectionType) }
        loadData(sectionType)
    }

    fun retry() {
        loadData(screenState.value.sectionType)
    }

    private fun <T> fetchSection(
        block: suspend () -> List<T>,
        update: (SectionDetailUiState, List<T>) -> SectionDetailUiState
    ) {
        tryToCall(
            block = block,
            onSuccess = { list -> updateState { state -> update(state, list).copy(isLoading = false) } },
            onError = { e -> updateState { it.copy(isLoading = false, error = e.message ?: "حدث خطأ") } }
        )
    }

    private fun loadData(sectionType: Route.SectionType) {
        updateState { it.copy(isLoading = true, error = null) }
        when (sectionType) {
            Route.SectionType.PLAYLISTS ->
                fetchSection({ playlistRepository.getRandomSystemPlaylists(limit = 20).first() }) { state, list ->
                    state.copy(playlists = list.map { it.toUiState() })
                }
            Route.SectionType.TRENDING_RECITERS ->
                fetchSection({ reciterRepository.getRecommendedReciters(page = 1, pageSize = 20).first() }) { state, list ->
                    state.copy(reciters = list.map { it.toUiState() })
                }
            Route.SectionType.MUJAWWAD_RECITERS ->
                fetchSection({ reciterRepository.getMujawwadReciters(page = 1, pageSize = 20).first() }) { state, list ->
                    state.copy(reciters = list.map { it.toUiState() })
                }
            Route.SectionType.RECOMMENDED_ALBUMS ->
                fetchSection({ albumRepository.getRecommendedAlbums(page = 1, pageSize = 20).first() }) { state, list ->
                    state.copy(albums = list.map { it.toUiState() })
                }
            Route.SectionType.MURATTAL_ALBUMS,
            Route.SectionType.MUJAWWAD_ALBUMS ->
                fetchSection({ albumRepository.getAlbumsByType(sectionType.queryValue!!, limit = 20).first() }) { state, list ->
                    state.copy(albums = list.map { it.toUiState() })
                }
        }
    }

    fun onBackClick() {
        sendEffect(SectionDetailUiEffect.NavigateBack)
    }

    fun onAlbumClick(albumId: String) {
        sendEffect(SectionDetailUiEffect.NavigateToAlbum(albumId))
    }

    fun onReciterClick(reciterId: String) {
        sendEffect(SectionDetailUiEffect.NavigateToReciter(reciterId))
    }

    fun onPlaylistClick(playlistId: String) {
        sendEffect(SectionDetailUiEffect.NavigateToPlaylist(playlistId))
    }
}
