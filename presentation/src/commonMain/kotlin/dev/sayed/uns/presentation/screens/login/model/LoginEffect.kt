package dev.sayed.uns.presentation.screens.login.model

import org.jetbrains.compose.resources.StringResource

sealed interface LoginEffect {
    data object NavigateToForgetPassword : LoginEffect
    data object NavigateAfterLoginSuccessfully : LoginEffect
    data object NavigateToGuestHome : LoginEffect
    data object NavigateToSignUp : LoginEffect
    data class ShowSnackbar(val message: StringResource) : LoginEffect
}
