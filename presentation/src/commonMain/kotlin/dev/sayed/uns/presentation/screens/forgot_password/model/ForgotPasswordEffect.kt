package dev.sayed.uns.presentation.screens.forgot_password.model

import org.jetbrains.compose.resources.StringResource

sealed interface ForgotPasswordEffect {
    data object NavigateBack : ForgotPasswordEffect
    data object NavigateToHomeAfterReset : ForgotPasswordEffect
    data class ShowSnackbar(val message: StringResource) : ForgotPasswordEffect
}
