package dev.sayed.uns.presentation.screens.login.model

import org.jetbrains.compose.resources.StringResource

data class LoginScreenState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errors: Map<FormField, ValidationError?> = emptyMap(),
    val error: StringResource? = null,
    val showSnackBar: Boolean = false,
    val snackMessage: String? = null,
    val isProcessSuccess: Boolean = false,
) {
    enum class FormField {
        USERNAME,
        PASSWORD
    }

    enum class ValidationError {
        EMPTY_FIELD,
        TOO_SHORT_FIELD,
        INVALID_EMAIL,
        INVALID_CHARACTERS
    }
}
