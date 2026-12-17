package dev.sayed.uns.presentation.screens.signup

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.signup.model.SignUpEffect
import dev.sayed.uns.presentation.screens.signup.model.SignUpScreenState
import dev.sayed.uns.presentation.utils.toUiMessage
import dev.sayed.uns.repository.UserRepository
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.launch

class SignUpViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<SignUpScreenState, SignUpEffect>(SignUpScreenState()), SignUpInteractionListener {

    override fun onNameChange(name: String) {
        updateState { it.copy(name = name) }
        resetValidation(SignUpScreenState.FormField.NAME)
    }

    override fun onEmailChange(email: String) {
        updateState { it.copy(email = email) }
        resetValidation(SignUpScreenState.FormField.EMAIL)
    }

    override fun onPasswordChange(password: String) {
        updateState { it.copy(password = password) }
        resetValidation(SignUpScreenState.FormField.PASSWORD)
    }

    override fun onProfileImagePicked(bytes: ByteArray) {
        val compressed = dev.sayed.uns.presentation.utils.ImageCompressor.compressToWebp(bytes, maxDimension = 512, quality = 80)
        updateState { it.copy(profileImageBytes = compressed) }
    }

    override fun onPasswordVisibilityIconClick() {
        updateState { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    override fun onSignUpClick() {
        if (!validateFields()) return

        val state = screenState.value
        tryToCall(
            block = {
                userRepository.signUp(
                    name = state.name,
                    email = state.email,
                    password = state.password,
                    profilePictureUrl = null,
                    profileImageBytes = state.profileImageBytes
                )
            },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        viewModelScope.launch {
                            settingsRepository.setGuestState(false)
                        }
                        updateState { it.copy(error = null) }
                        sendEffect(SignUpEffect.NavigateAfterSignUpSuccessfully)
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

    override fun onLoginClick() {
        sendEffect(SignUpEffect.NavigateToLogin)
    }

    private fun handleError(throwable: Throwable) {
        val message = throwable.toUiMessage()
        updateState { it.copy(error = message) }
        sendEffect(SignUpEffect.ShowSnackbar(message))
    }

    private fun validateFields(): Boolean {
        val nameValid = validateName()
        val emailValid = validateEmail()
        val passwordValid = validatePassword()

        return nameValid && emailValid && passwordValid
    }

    private fun validateName(): Boolean {
        val name = screenState.value.name
        val nameRegex = "^[a-zA-Z\\u0600-\\u06FF\\s]+$".toRegex()
        return when {
            name.isEmpty() -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.NAME to SignUpScreenState.ValidationError.EMPTY_FIELD)) }
                false
            }
            name.length > 20 -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.NAME to SignUpScreenState.ValidationError.TOO_LONG_FIELD)) }
                false
            }
            !name.matches(nameRegex) -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.NAME to SignUpScreenState.ValidationError.INVALID_CHARACTERS)) }
                false
            }
            else -> {
                resetValidation(SignUpScreenState.FormField.NAME)
                true
            }
        }
    }

    private fun validateEmail(): Boolean {
        val email = screenState.value.email
        val gmailRegex = "^[a-zA-Z0-9._%+-]+@gmail\\.com$".toRegex()
        return when {
            email.isEmpty() -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.EMAIL to SignUpScreenState.ValidationError.EMPTY_FIELD)) }
                false
            }
            !email.matches(gmailRegex) -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.EMAIL to SignUpScreenState.ValidationError.INVALID_EMAIL)) }
                false
            }
            else -> {
                resetValidation(SignUpScreenState.FormField.EMAIL)
                true
            }
        }
    }

    private fun validatePassword(): Boolean {
        val password = screenState.value.password
        val passwordRegex = "^[a-zA-Z0-9@#$%^&+=_.-]{4,}$".toRegex()
        return when {
            password.isEmpty() -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.PASSWORD to SignUpScreenState.ValidationError.EMPTY_FIELD)) }
                false
            }
            password.length < 4 -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.PASSWORD to SignUpScreenState.ValidationError.TOO_SHORT_FIELD)) }
                false
            }
            !password.matches(passwordRegex) -> {
                updateState { it.copy(errors = it.errors + (SignUpScreenState.FormField.PASSWORD to SignUpScreenState.ValidationError.INVALID_CHARACTERS)) }
                false
            }
            else -> {
                resetValidation(SignUpScreenState.FormField.PASSWORD)
                true
            }
        }
    }

    private fun resetValidation(field: SignUpScreenState.FormField) {
        updateState { it.copy(errors = it.errors - field) }
    }
}
