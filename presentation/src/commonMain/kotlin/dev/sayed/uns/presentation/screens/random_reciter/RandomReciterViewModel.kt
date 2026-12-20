package dev.sayed.uns.presentation.screens.random_reciter

import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.first

class RandomReciterViewModel(
    private val reciterRepository: ReciterRepository
) : BaseViewModel<RandomReciterUiState, RandomReciterUiEffect>(RandomReciterUiState()) {

    init {
        loadReciters()
    }

    fun loadReciters() {
        tryToCall(
            block = { reciterRepository.getRecommendedReciters(page = 1, pageSize = 30).first() },
            onSuccess = { list ->
                val uiReciters = list
                    .distinctBy { it.id }
                    .map { it.toUiState() }
                val initialSelected = uiReciters.firstOrNull()
                updateState {
                    it.copy(
                        reciters = uiReciters,
                        selectedReciter = initialSelected,
                        selectedIndex = 0,
                        isLoading = false,
                        error = null
                    )
                }
            },
            onError = { error ->
                updateState {
                    it.copy(
                        isLoading = false,
                        error = error.message.orEmpty()
                    )
                }
            },
            onStart = {
                updateState { it.copy(isLoading = true, error = null) }
            }
        )
    }

    fun onReciterSelected(reciter: HomeReciterUiState, index: Int) {
        updateState {
            it.copy(
                selectedReciter = reciter,
                selectedIndex = index,
                isSpinning = false
            )
        }
    }

    fun onSpinningChanged(spinning: Boolean) {
        updateState { it.copy(isSpinning = spinning) }
    }

    fun onBackClick() {
        sendEffect(RandomReciterUiEffect.NavigateBack)
    }

    fun onGoToReciterClick(reciterId: String) {
        sendEffect(RandomReciterUiEffect.NavigateToReciterDetail(reciterId))
    }

    fun setHasStarted(started: Boolean) {
        updateState { it.copy(hasStarted = started) }
    }
}
