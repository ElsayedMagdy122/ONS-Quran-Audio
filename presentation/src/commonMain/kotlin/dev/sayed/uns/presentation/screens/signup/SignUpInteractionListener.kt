package dev.sayed.uns.presentation.screens.signup

interface SignUpInteractionListener {
    fun onNameChange(name: String)
    fun onEmailChange(email: String)
    fun onPasswordChange(password: String)
    fun onProfileImagePicked(bytes: ByteArray)
    fun onPasswordVisibilityIconClick()
    fun onSignUpClick()
    fun onLoginClick()
    fun onOtpCodeChange(code: String)
    fun onVerifyOtpClick()
    fun onResendOtpClick()
    fun onDismissOtpVerification()
}
