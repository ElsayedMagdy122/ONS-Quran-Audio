package dev.sayed.uns.presentation.screens.library

import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.library.model.LibraryListUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryUiEffect
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState

class LibraryViewModel : BaseViewModel<LibraryUiState, LibraryUiEffect>(LibraryUiState()) {

    fun onListsViewAllClick() {
        sendEffect(LibraryUiEffect.NavigateToListDetail)
    }
    fun onFavoritesViewAllClick() {}
    fun onHistoryViewAllClick() {}

    fun onAddListClick() {
        updateState { it.copy(showCreateListBottomSheet = true, listName = "") }
    }

    fun onDismissCreateListBottomSheet() {
        updateState { it.copy(showCreateListBottomSheet = false) }
    }

    fun onListValueChange(name: String) {
        updateState { it.copy(listName = name) }
    }

    fun onSubmitCreateListClick() {
        val name = screenState.value.listName.trim()
        if (name.isNotEmpty()) {
            val newList = LibraryListUiState(
                id = kotlin.random.Random.nextLong().toString(),
                title = name,
                itemCount = 0
            )
            updateState { state ->
                state.copy(
                    lists = state.lists + newList,
                    showCreateListBottomSheet = false,
                    listName = "",
                    showSnackBar = true,
                    snackMessageId = "New list created successfully."
                )
            }
        }
    }
}
