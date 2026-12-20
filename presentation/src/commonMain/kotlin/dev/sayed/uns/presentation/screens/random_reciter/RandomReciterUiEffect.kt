package dev.sayed.uns.presentation.screens.random_reciter

sealed interface RandomReciterUiEffect {
    data object NavigateBack : RandomReciterUiEffect
    data class NavigateToReciterDetail(val reciterId: String) : RandomReciterUiEffect
}
