package dev.sayed.uns.presentation.screens.signup.model

import org.jetbrains.compose.resources.StringResource

sealed interface SignUpEffect {
    data object NavigateAfterSignUpSuccessfully : SignUpEffect
    data object NavigateToLogin : SignUpEffect
    data class ShowSnackbar(val message: StringResource) : SignUpEffect
}
