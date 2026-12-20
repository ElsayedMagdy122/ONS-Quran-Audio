package dev.sayed.uns.presentation.screens.forgot_password

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.exception.AppException
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.forgot_password.model.ForgotPasswordEffect
import dev.sayed.uns.presentation.screens.forgot_password.model.ForgotPasswordUiState
import dev.sayed.uns.presentation.utils.AuthValidator
import dev.sayed.uns.presentation.utils.toUiMessage
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.otp_sent_success
import uns.presentation.generated.resources.password_reset_success

class ForgotPasswordViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<ForgotPasswordUiState, ForgotPasswordEffect>(ForgotPasswordUiState()),
    ForgotPasswordInteractionListener {

    private var countdownJob: Job? = null
    private var initialized = false

    fun init(initialEmail: String, fromProfile: Boolean) {
        if (initialized) return
        initialized = true
        updateState {
            it.copy(
                email = initialEmail.trim(),
                fromProfile = fromProfile
            )
        }
    }

    override fun onBackClick() {
        when (screenState.value.step) {
            ForgotPasswordUiState.Step.ENTER_EMAIL -> sendEffect(ForgotPasswordEffect.NavigateBack)
            ForgotPasswordUiState.Step.VERIFY_OTP -> {
                countdownJob?.cancel()
                updateState {
                    it.copy(
                        step = ForgotPasswordUiState.Step.ENTER_EMAIL,
                        otp = "",
                        otpError = null,
                        resendCountdownSeconds = 0
                    )
                }
            }
            ForgotPasswordUiState.Step.RESET_PASSWORD -> {
                if (screenState.value.fromProfile) {
                    sendEffect(ForgotPasswordEffect.NavigateBack)
                } else {
                    sendEffect(ForgotPasswordEffect.NavigateToHomeAfterReset)
                }
            }
        }
    }

    override fun onEmailChange(email: String) {
        updateState { it.copy(email = email, emailError = null) }
    }

    override fun onSendOtpClick() {
        val state = screenState.value
        if (state.isLoading) return

        val email = state.email.trim()
        val emailErr = AuthValidator.validateEmail(email)
        if (emailErr != null) {
            updateState { it.copy(emailError = emailErr) }
            return
        }

        tryToCall(
            block = { userRepository.sendPasswordResetOtp(email) },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        updateState {
                            it.copy(
                                email = email,
                                emailError = null,
                                otp = "",
                                otpError = null,
                                step = ForgotPasswordUiState.Step.VERIFY_OTP
                            )
                        }
                        startResendCountdown()
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(Res.string.otp_sent_success))
                    },
                    onFailure = { error ->
                        val msg = error.toUiMessage()
                        updateState { it.copy(emailError = msg) }
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(msg))
                    }
                )
            },
            onError = { throwable ->
                val msg = throwable.toUiMessage()
                updateState { it.copy(emailError = msg) }
                sendEffect(ForgotPasswordEffect.ShowSnackbar(msg))
            },
            onStart = { updateState { it.copy(isLoading = true) } },
            onEnd = { updateState { it.copy(isLoading = false) } }
        )
    }

    override fun onOtpChange(otp: String) {
        val cleaned = otp.filter { it.isDigit() }.take(AuthValidator.OTP_LENGTH)
        updateState { it.copy(otp = cleaned, otpError = null) }
    }

    override fun onVerifyOtpClick() {
        val state = screenState.value
        if (state.isLoading) return

        val otpErr = AuthValidator.validateOtp(state.otp, AuthValidator.OTP_LENGTH)
        if (otpErr != null) {
            updateState { it.copy(otpError = otpErr) }
            return
        }

        tryToCall(
            block = { userRepository.verifyPasswordResetOtp(state.email.trim(), state.otp) },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        countdownJob?.cancel()
                        updateState {
                            it.copy(
                                otpError = null,
                                resendCountdownSeconds = 0,
                                step = ForgotPasswordUiState.Step.RESET_PASSWORD
                            )
                        }
                    },
                    onFailure = { error ->
                        val msg = error.toUiMessage()
                        updateState { it.copy(otpError = msg) }
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(msg))
                    }
                )
            },
            onError = { throwable ->
                val msg = throwable.toUiMessage()
                updateState { it.copy(otpError = msg) }
                sendEffect(ForgotPasswordEffect.ShowSnackbar(msg))
            },
            onStart = { updateState { it.copy(isLoading = true) } },
            onEnd = { updateState { it.copy(isLoading = false) } }
        )
    }

    override fun onResendOtpClick() {
        val state = screenState.value
        if (!state.canResendOtp) return

        tryToCall(
            block = { userRepository.sendPasswordResetOtp(state.email.trim()) },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        updateState { it.copy(otp = "", otpError = null) }
                        startResendCountdown()
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(Res.string.otp_sent_success))
                    },
                    onFailure = { error ->
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(error.toUiMessage()))
                    }
                )
            },
            onError = { throwable ->
                sendEffect(ForgotPasswordEffect.ShowSnackbar(throwable.toUiMessage()))
            },
            onStart = { updateState { it.copy(isResending = true) } },
            onEnd = { updateState { it.copy(isResending = false) } }
        )
    }

    override fun onChangeEmailClick() {
        countdownJob?.cancel()
        updateState {
            it.copy(
                step = ForgotPasswordUiState.Step.ENTER_EMAIL,
                otp = "",
                otpError = null,
                resendCountdownSeconds = 0
            )
        }
    }

    override fun onNewPasswordChange(value: String) {
        updateState { it.copy(newPassword = value, newPasswordError = null, confirmPasswordError = null) }
    }

    override fun onConfirmNewPasswordChange(value: String) {
        updateState { it.copy(confirmNewPassword = value, confirmPasswordError = null) }
    }

    override fun onToggleNewPasswordVisibility() {
        updateState { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    override fun onToggleConfirmPasswordVisibility() {
        updateState { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    override fun onResetPasswordClick() {
        val state = screenState.value
        if (state.isLoading) return

        val passErr = AuthValidator.validatePassword(state.newPassword)
        val confirmErr = AuthValidator.validateConfirmPassword(state.newPassword, state.confirmNewPassword)
        if (passErr != null || confirmErr != null) {
            updateState {
                it.copy(
                    newPasswordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        tryToCall(
            block = { userRepository.updatePassword(state.newPassword) },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        viewModelScope.launch {
                            settingsRepository.setGuestState(false)
                        }
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(Res.string.password_reset_success))
                        if (state.fromProfile) {
                            sendEffect(ForgotPasswordEffect.NavigateBack)
                        } else {
                            sendEffect(ForgotPasswordEffect.NavigateToHomeAfterReset)
                        }
                    },
                    onFailure = { error ->
                        val msg = error.toUiMessage()
                        if (error is AppException.AuthException.SamePasswordException) {
                            updateState { it.copy(newPasswordError = msg) }
                        }
                        sendEffect(ForgotPasswordEffect.ShowSnackbar(msg))
                    }
                )
            },
            onError = { throwable ->
                sendEffect(ForgotPasswordEffect.ShowSnackbar(throwable.toUiMessage()))
            },
            onStart = { updateState { it.copy(isLoading = true) } },
            onEnd = { updateState { it.copy(isLoading = false) } }
        )
    }

    private fun startResendCountdown(seconds: Int = RESEND_COOLDOWN_SECONDS) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                updateState { it.copy(resendCountdownSeconds = remaining) }
                delay(1000L)
                remaining--
            }
            updateState { it.copy(resendCountdownSeconds = 0) }
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val RESEND_COOLDOWN_SECONDS = 60
    }
}
