package dev.sayed.uns.presentation.screens.forgot_password

interface ForgotPasswordInteractionListener {
    fun onBackClick()
    fun onEmailChange(email: String)
    fun onSendOtpClick()
    fun onOtpChange(otp: String)
    fun onVerifyOtpClick()
    fun onResendOtpClick()
    fun onChangeEmailClick()
    fun onNewPasswordChange(value: String)
    fun onConfirmNewPasswordChange(value: String)
    fun onToggleNewPasswordVisibility()
    fun onToggleConfirmPasswordVisibility()
    fun onResetPasswordClick()
}
