package dev.sayed.uns.presentation.screens.edit_profile.model

import org.jetbrains.compose.resources.StringResource

data class EditProfileUiState(
    val initialName: String = "",
    val name: String = "",
    val email: String = "",
    val initialProfileImageUrl: String? = null,
    val pickedImageBytes: ByteArray? = null,
    val isImageRemoved: Boolean = false,
    val isSubscribed: Boolean = false,
    val nameError: StringResource? = null,
    val isSavingProfile: Boolean = false,

    // Change Password section
    val isChangePasswordExpanded: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val isCurrentPasswordVisible: Boolean = false,
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val currentPasswordError: StringResource? = null,
    val newPasswordError: StringResource? = null,
    val confirmPasswordError: StringResource? = null,
    val isUpdatingPassword: Boolean = false,

    // Delete Account
    val showDeleteAccountDialog: Boolean = false,
    val isDeletingAccount: Boolean = false
) {
    val hasProfileChanges: Boolean
        get() = name.trim() != initialName.trim() ||
            pickedImageBytes != null ||
            (isImageRemoved && !initialProfileImageUrl.isNullOrBlank())

    val hasAnyAvatar: Boolean
        get() = pickedImageBytes != null || (!isImageRemoved && !initialProfileImageUrl.isNullOrBlank())
}
