package dev.sayed.uns.presentation.screens.reciter_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.reciter_detail.mapper.toReciterDetailAlbumUiState
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailUiEffect
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReciterDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val reciterRepository: ReciterRepository,
    private val albumRepository: AlbumRepository
) : BaseViewModel<ReciterDetailUiState, ReciterDetailUiEffect>(ReciterDetailUiState()) {

    init {
        val route: Route.ReciterDetail? = try {
            savedStateHandle.toRoute<Route.ReciterDetail>()
        } catch (e: Exception) {
            null
        }
        val reciterId = route?.reciterId ?: savedStateHandle.get<String>("reciterId") ?: ""
        if (reciterId.isNotEmpty()) {
            loadReciterData(reciterId)
        }
    }

    fun loadReciterData(reciterId: String) {
        updateState { it.copy(reciterId = reciterId, isLoading = true, errorMessage = null) }
        fetchReciterDetails(reciterId)
        fetchReciterAlbums(reciterId)
        viewModelScope.launch {
            try {
                reciterRepository.recordReciterView(reciterId)
            } catch (_: Exception) {}
        }
    }

    fun refresh() {
        val reciterId = screenState.value.reciterId
        if (reciterId.isNotEmpty()) {
            updateState { it.copy(isRefreshing = true, errorMessage = null) }
            fetchReciterDetails(reciterId)
            fetchReciterAlbums(reciterId)
        }
    }

    private fun fetchReciterDetails(reciterId: String) {
        tryToCall(
            block = { reciterRepository.getReciterDetails(reciterId).first() },
            onSuccess = { reciter ->
                if (reciter != null) {
                    updateState { state ->
                        state.copy(
                            reciterName = reciter.name,
                            photoUrl = reciter.photoUrl,
                            country = reciter.country,
                            bio = reciter.bio,
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                } else {
                    updateState { it.copy(isLoading = false, isRefreshing = false, errorMessage = "لم يتم العثور على القارئ") }
                }
            },
            onError = { error ->
                updateState { it.copy(isLoading = false, isRefreshing = false, errorMessage = error.message ?: "حدث خطأ ما") }
            }
        )
    }

    private fun fetchReciterAlbums(reciterId: String) {
        tryToCall(
            block = { albumRepository.getAlbumsByReciter(reciterId).first() },
            onSuccess = { albums ->
                updateState { state ->
                    state.copy(
                        albums = albums.map { it.toReciterDetailAlbumUiState() },
                        isRefreshing = false
                    )
                }
            },
            onError = {
                updateState { it.copy(isRefreshing = false) }
            }
        )
    }

    fun toggleBioExpansion() {
        updateState { it.copy(isBioExpanded = !it.isBioExpanded) }
    }

    fun onBackClick() {
        sendEffect(ReciterDetailUiEffect.NavigateBack)
    }

    fun onAlbumClick(albumId: String) {
        sendEffect(ReciterDetailUiEffect.NavigateToAlbum(albumId))
    }
}
