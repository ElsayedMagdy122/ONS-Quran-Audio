package dev.sayed.uns.presentation.screens.more.model

sealed interface MoreEffect {
    data object NavigateToLogin : MoreEffect
    data object NavigateToEditProfile : MoreEffect
}
