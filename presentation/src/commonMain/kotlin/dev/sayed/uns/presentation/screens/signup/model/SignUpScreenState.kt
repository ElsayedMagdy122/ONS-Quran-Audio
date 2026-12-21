package dev.sayed.uns.presentation.screens.signup.model

import org.jetbrains.compose.resources.StringResource

data class SignUpScreenState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val profileImageBytes: ByteArray? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errors: Map<FormField, ValidationError?> = emptyMap(),
    val error: StringResource? = null,
    val isProcessSuccess: Boolean = false,
    val isOtpVerificationVisible: Boolean = false,
    val otpCode: String = "",
    val isOtpLoading: Boolean = false,
    val resendCountdown: Int = 0
) {
    enum class FormField {
        NAME,
        EMAIL,
        PASSWORD
    }

    enum class ValidationError {
        EMPTY_FIELD,
        TOO_SHORT_FIELD,
        TOO_LONG_FIELD,
        INVALID_EMAIL,
        INVALID_CHARACTERS
    }
}
