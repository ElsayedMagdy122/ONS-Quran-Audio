package dev.sayed.uns.presentation.screens.forgot_password.model

import org.jetbrains.compose.resources.StringResource

data class ForgotPasswordUiState(
    val step: Step = Step.ENTER_EMAIL,
    val fromProfile: Boolean = false,
    val email: String = "",
    val otp: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val emailError: StringResource? = null,
    val otpError: StringResource? = null,
    val newPasswordError: StringResource? = null,
    val confirmPasswordError: StringResource? = null,
    val resendCountdownSeconds: Int = 0,
    val isLoading: Boolean = false,
    val isResending: Boolean = false
) {
    enum class Step {
        ENTER_EMAIL,
        VERIFY_OTP,
        RESET_PASSWORD
    }

    val canResendOtp: Boolean
        get() = resendCountdownSeconds == 0 && !isResending && !isLoading
}
