package dev.sayed.uns.presentation.screens.login

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.login.model.LoginEffect
import dev.sayed.uns.presentation.screens.login.model.LoginScreenState
import dev.sayed.uns.presentation.utils.toUiMessage
import dev.sayed.uns.repository.UserRepository
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.launch
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.account_banned_message

class LoginViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<LoginScreenState, LoginEffect>(LoginScreenState()), LoginInteractionListener {

    override fun onUsernameChange(username: String) {
        updateState { it.copy(username = username, error = null) }
        resetUsernameValidation()
    }

    override fun onPasswordChange(password: String) {
        updateState { it.copy(password = password, error = null) }
        resetPasswordValidation()
    }

    override fun onPasswordVisibilityIconClick() {
        updateState { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    override fun onForgetPasswordClick() {
        sendEffect(LoginEffect.NavigateToForgetPassword)
    }

    override fun onLoginClick() {
        val isValid = validateFields()
        if (!isValid) return

        val username = screenState.value.username
        val password = screenState.value.password

        tryToCall(
            block = { userRepository.signIn(email = username, password = password) },
            onSuccess = { result ->
                result.fold(
                    onSuccess = { user ->
                        if (user.isBanned) {
                            viewModelScope.launch {
                                userRepository.signOut()
                            }
                            val banMsg = Res.string.account_banned_message
                            updateState { it.copy(error = banMsg) }
                            sendEffect(LoginEffect.ShowSnackbar(banMsg))
                        } else {
                            viewModelScope.launch {
                                settingsRepository.setGuestState(false)
                            }
                            updateState { it.copy(error = null) }
                            sendEffect(LoginEffect.NavigateAfterLoginSuccessfully)
                        }
                    },
                    onFailure = { error ->
                        handleError(error)
                    }
                )
            },
            onError = { throwable ->
                handleError(throwable)
            },
            onStart = { updateState { it.copy(isLoading = true) } },
            onEnd = { updateState { it.copy(isLoading = false) } }
        )
    }

    override fun onContinueAsAGuestClick() {
        tryToCall<Unit>(
            block = { settingsRepository.setGuestState(true) },
            onSuccess = { sendEffect(LoginEffect.NavigateToGuestHome) },
            onError = {},
        )
    }

    override fun onSignUpClick() {
        sendEffect(LoginEffect.NavigateToSignUp)
    }

    private fun handleError(throwable: Throwable) {
        val message = throwable.toUiMessage()
        updateState { it.copy(error = message) }
        sendEffect(LoginEffect.ShowSnackbar(message))
    }

    private fun validateFields(): Boolean {
        resetUsernameValidation()
        resetPasswordValidation()

        val isUsernameValid = validateUsername()
        val isPasswordValid = validatePassword()

        return isUsernameValid && isPasswordValid
    }

    private fun validateUsername(): Boolean {
        val email = screenState.value.username
        val gmailRegex = "^[a-zA-Z0-9._%+-]+@gmail\\.com$".toRegex()
        return when {
            email.isEmpty() -> {
                updateState {
                    it.copy(
                        errors = it.errors.toMutableMap().apply {
                            this[LoginScreenState.FormField.USERNAME] =
                                LoginScreenState.ValidationError.EMPTY_FIELD
                        }
                    )
                }
                false
            }
            !email.matches(gmailRegex) -> {
                updateState {
                    it.copy(
                        errors = it.errors.toMutableMap().apply {
                            this[LoginScreenState.FormField.USERNAME] =
                                LoginScreenState.ValidationError.INVALID_EMAIL
                        }
                    )
                }
                false
            }
            else -> {
                resetUsernameValidation()
                true
            }
        }
    }

    private fun validatePassword(): Boolean {
        val password = screenState.value.password
        val passwordRegex = "^[a-zA-Z0-9@#$%^&+=_.-]{4,}$".toRegex()
        return when {
            password.isEmpty() -> {
                updateState {
                    it.copy(
                        errors = it.errors.toMutableMap().apply {
                            this[LoginScreenState.FormField.PASSWORD] =
                                LoginScreenState.ValidationError.EMPTY_FIELD
                        }
                    )
                }
                false
            }
            password.length < 4 -> {
                updateState {
                    it.copy(
                        errors = it.errors.toMutableMap().apply {
                            this[LoginScreenState.FormField.PASSWORD] =
                                LoginScreenState.ValidationError.TOO_SHORT_FIELD
                        }
                    )
                }
                false
            }
            !password.matches(passwordRegex) -> {
                updateState {
                    it.copy(
                        errors = it.errors.toMutableMap().apply {
                            this[LoginScreenState.FormField.PASSWORD] =
                                LoginScreenState.ValidationError.INVALID_CHARACTERS
                        }
                    )
                }
                false
            }
            else -> {
                resetPasswordValidation()
                true
            }
        }
    }

    private fun resetUsernameValidation() {
        updateState {
            it.copy(
                errors = it.errors.toMutableMap().apply {
                    this[LoginScreenState.FormField.USERNAME] = null
                }
            )
        }
    }

    private fun resetPasswordValidation() {
        updateState {
            it.copy(
                errors = it.errors.toMutableMap().apply {
                    this[LoginScreenState.FormField.PASSWORD] = null
                }
            )
        }
    }
}
