package dev.sayed.uns.presentation.screens.edit_profile.model

import org.jetbrains.compose.resources.StringResource

sealed interface EditProfileEffect {
    data object NavigateBack : EditProfileEffect
    data object NavigateToLogin : EditProfileEffect
    data class NavigateToForgotPassword(val email: String) : EditProfileEffect
    data class ShowSnackbar(val message: StringResource) : EditProfileEffect
}
