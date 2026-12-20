package dev.sayed.uns.presentation.screens.edit_profile

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.exception.AppException
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.edit_profile.model.EditProfileEffect
import dev.sayed.uns.presentation.screens.edit_profile.model.EditProfileUiState
import dev.sayed.uns.presentation.utils.AuthValidator
import dev.sayed.uns.presentation.utils.ImageCompressor
import dev.sayed.uns.presentation.utils.toUiMessage
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.SubscriptionRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.account_deleted_success
import uns.presentation.generated.resources.delete_account_failed
import uns.presentation.generated.resources.password_updated_success
import uns.presentation.generated.resources.profile_updated_success
import uns.presentation.generated.resources.validation_empty_password
import uns.presentation.generated.resources.validation_same_password

class EditProfileViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val subscriptionRepository: SubscriptionRepository
) : BaseViewModel<EditProfileUiState, EditProfileEffect>(EditProfileUiState()),
    EditProfileInteractionListener {

    init {
        subscriptionRepository.isSubscribed
            .onEach { isSubscribed ->
                updateState { it.copy(isSubscribed = isSubscribed) }
            }
            .launchIn(viewModelScope)

        userRepository.currentUserFlow
            .onEach { user ->
                if (user != null) {
                    updateState { state ->
                        if (state.email.isEmpty()) {
                            state.copy(
                                initialName = user.name,
                                name = user.name,
                                email = user.email,
                                initialProfileImageUrl = user.profilePictureUrl
                            )
                        } else {
                            state.copy(
                                initialName = user.name,
                                email = user.email,
                                initialProfileImageUrl = user.profilePictureUrl
                            )
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onBackClick() {
        sendEffect(EditProfileEffect.NavigateBack)
    }

    override fun onNameChange(name: String) {
        updateState { it.copy(name = name, nameError = null) }
    }

    override fun onProfileImagePicked(bytes: ByteArray) {
        if (bytes.isEmpty()) return
        val compressed = ImageCompressor.compressToWebp(bytes, maxDimension = 512, quality = 80)
        updateState {
            it.copy(
                pickedImageBytes = compressed,
                isImageRemoved = false
            )
        }
    }

    override fun onRemovePhotoClick() {
        updateState {
            it.copy(
                pickedImageBytes = null,
                isImageRemoved = !it.initialProfileImageUrl.isNullOrBlank()
            )
        }
    }

    override fun onSaveProfileClick() {
        val state = screenState.value
        if (state.isSavingProfile || !state.hasProfileChanges) return

        val trimmedName = state.name.trim()
        val nameErr = AuthValidator.validateName(trimmedName)
        if (nameErr != null) {
            updateState { it.copy(nameError = nameErr) }
            return
        }

        tryToCall(
            block = {
                userRepository.updateProfile(
                    name = trimmedName,
                    profileImageBytes = state.pickedImageBytes,
                    removeProfileImage = state.isImageRemoved && state.pickedImageBytes == null
                )
            },
            onSuccess = { result ->
                result.fold(
                    onSuccess = { updatedUser ->
                        updateState {
                            it.copy(
                                initialName = updatedUser.name,
                                name = updatedUser.name,
                                initialProfileImageUrl = updatedUser.profilePictureUrl,
                                pickedImageBytes = null,
                                isImageRemoved = false,
                                nameError = null
                            )
                        }
                        sendEffect(EditProfileEffect.ShowSnackbar(Res.string.profile_updated_success))
                    },
                    onFailure = { error ->
                        sendEffect(EditProfileEffect.ShowSnackbar(error.toUiMessage()))
                    }
                )
            },
            onError = { throwable ->
                sendEffect(EditProfileEffect.ShowSnackbar(throwable.toUiMessage()))
            },
            onStart = { updateState { it.copy(isSavingProfile = true) } },
            onEnd = { updateState { it.copy(isSavingProfile = false) } }
        )
    }

    override fun onToggleChangePasswordSection() {
        updateState {
            it.copy(
                isChangePasswordExpanded = !it.isChangePasswordExpanded,
                currentPasswordError = null,
                newPasswordError = null,
                confirmPasswordError = null
            )
        }
    }

    override fun onCurrentPasswordChange(value: String) {
        updateState { it.copy(currentPassword = value, currentPasswordError = null) }
    }

    override fun onNewPasswordChange(value: String) {
        updateState { it.copy(newPassword = value, newPasswordError = null, confirmPasswordError = null) }
    }

    override fun onConfirmNewPasswordChange(value: String) {
        updateState { it.copy(confirmNewPassword = value, confirmPasswordError = null) }
    }

    override fun onToggleCurrentPasswordVisibility() {
        updateState { it.copy(isCurrentPasswordVisible = !it.isCurrentPasswordVisible) }
    }

    override fun onToggleNewPasswordVisibility() {
        updateState { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    override fun onToggleConfirmPasswordVisibility() {
        updateState { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    override fun onForgotPasswordClick() {
        sendEffect(EditProfileEffect.NavigateToForgotPassword(screenState.value.email))
    }

    override fun onUpdatePasswordClick() {
        val state = screenState.value
        if (state.isUpdatingPassword) return

        val currentErr = if (state.currentPassword.isEmpty()) Res.string.validation_empty_password else null
        val newErr = when {
            AuthValidator.validatePassword(state.newPassword) != null -> AuthValidator.validatePassword(state.newPassword)
            state.currentPassword.isNotEmpty() && state.currentPassword == state.newPassword -> Res.string.validation_same_password
            else -> null
        }
        val confirmErr = AuthValidator.validateConfirmPassword(state.newPassword, state.confirmNewPassword)

        if (currentErr != null || newErr != null || confirmErr != null) {
            updateState {
                it.copy(
                    currentPasswordError = currentErr,
                    newPasswordError = newErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        tryToCall(
            block = {
                userRepository.changePassword(
                    currentPassword = state.currentPassword,
                    newPassword = state.newPassword
                )
            },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        updateState {
                            it.copy(
                                currentPassword = "",
                                newPassword = "",
                                confirmNewPassword = "",
                                currentPasswordError = null,
                                newPasswordError = null,
                                confirmPasswordError = null,
                                isChangePasswordExpanded = false
                            )
                        }
                        sendEffect(EditProfileEffect.ShowSnackbar(Res.string.password_updated_success))
                    },
                    onFailure = { error ->
                        val uiMsg = error.toUiMessage()
                        when (error) {
                            is AppException.AuthException.WrongCurrentPasswordException -> {
                                updateState { it.copy(currentPasswordError = uiMsg) }
                            }
                            is AppException.AuthException.SamePasswordException -> {
                                updateState { it.copy(newPasswordError = uiMsg) }
                            }
                            else -> Unit
                        }
                        sendEffect(EditProfileEffect.ShowSnackbar(uiMsg))
                    }
                )
            },
            onError = { throwable ->
                sendEffect(EditProfileEffect.ShowSnackbar(throwable.toUiMessage()))
            },
            onStart = { updateState { it.copy(isUpdatingPassword = true) } },
            onEnd = { updateState { it.copy(isUpdatingPassword = false) } }
        )
    }

    override fun onDeleteAccountClick() {
        updateState { it.copy(showDeleteAccountDialog = true) }
    }

    override fun onDeleteAccountDismiss() {
        if (screenState.value.isDeletingAccount) return
        updateState { it.copy(showDeleteAccountDialog = false) }
    }

    override fun onDeleteAccountConfirm() {
        val state = screenState.value
        if (state.isDeletingAccount) return

        tryToCall(
            block = { userRepository.deleteAccount() },
            onSuccess = { result ->
                result.fold(
                    onSuccess = {
                        viewModelScope.launch {
                            try {
                                settingsRepository.setGuestState(false)
                            } catch (_: Throwable) {}
                        }
                        updateState { it.copy(showDeleteAccountDialog = false) }
                        sendEffect(EditProfileEffect.ShowSnackbar(Res.string.account_deleted_success))
                        sendEffect(EditProfileEffect.NavigateToLogin)
                    },
                    onFailure = {
                        updateState { it.copy(showDeleteAccountDialog = false) }
                        sendEffect(EditProfileEffect.ShowSnackbar(Res.string.delete_account_failed))
                    }
                )
            },
            onError = {
                updateState { it.copy(showDeleteAccountDialog = false) }
                sendEffect(EditProfileEffect.ShowSnackbar(Res.string.delete_account_failed))
            },
            onStart = { updateState { it.copy(isDeletingAccount = true) } },
            onEnd = { updateState { it.copy(isDeletingAccount = false) } }
        )
    }
}

