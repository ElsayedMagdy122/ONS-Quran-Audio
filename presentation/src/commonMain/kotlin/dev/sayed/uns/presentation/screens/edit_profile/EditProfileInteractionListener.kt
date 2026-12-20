package dev.sayed.uns.presentation.screens.edit_profile

interface EditProfileInteractionListener {
    fun onBackClick()
    fun onNameChange(name: String)
    fun onProfileImagePicked(bytes: ByteArray)
    fun onRemovePhotoClick()
    fun onSaveProfileClick()

    fun onToggleChangePasswordSection()
    fun onCurrentPasswordChange(value: String)
    fun onNewPasswordChange(value: String)
    fun onConfirmNewPasswordChange(value: String)
    fun onToggleCurrentPasswordVisibility()
    fun onToggleNewPasswordVisibility()
    fun onToggleConfirmPasswordVisibility()
    fun onForgotPasswordClick()
    fun onUpdatePasswordClick()

    fun onDeleteAccountClick()
    fun onDeleteAccountConfirm()
    fun onDeleteAccountDismiss()
}
