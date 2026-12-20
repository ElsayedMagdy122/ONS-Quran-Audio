package dev.sayed.uns.presentation.screens.edit_profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Snackbar
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.DestructiveConfirmBottomSheet
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.edit_profile.model.EditProfileEffect
import dev.sayed.uns.presentation.screens.edit_profile.model.EditProfileUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.rememberImagePickerLauncher
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.cancel
import uns.presentation.generated.resources.change_password
import uns.presentation.generated.resources.change_password_desc
import uns.presentation.generated.resources.change_photo
import uns.presentation.generated.resources.confirm_new_password
import uns.presentation.generated.resources.current_password
import uns.presentation.generated.resources.delete
import uns.presentation.generated.resources.delete_account
import uns.presentation.generated.resources.delete_account_confirm_desc
import uns.presentation.generated.resources.delete_account_confirm_title
import uns.presentation.generated.resources.edit_profile
import uns.presentation.generated.resources.email
import uns.presentation.generated.resources.forgot_password
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.ic_edit_24
import uns.presentation.generated.resources.ic_email
import uns.presentation.generated.resources.ic_eye_not_visible
import uns.presentation.generated.resources.ic_eye_visible
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_no_profile_img
import uns.presentation.generated.resources.ic_trash
import uns.presentation.generated.resources.ic_user
import uns.presentation.generated.resources.name
import uns.presentation.generated.resources.new_password
import uns.presentation.generated.resources.personal_info
import uns.presentation.generated.resources.premium_member_badge
import uns.presentation.generated.resources.profile_image
import uns.presentation.generated.resources.remove_photo
import uns.presentation.generated.resources.save_changes
import uns.presentation.generated.resources.security
import uns.presentation.generated.resources.update_password

@Composable
fun EditProfileScreen(
    navController: NavController,
    rootNavController: NavController = navController,
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = koinViewModel()
) {
    val uiState by viewModel.screenState.collectAsState()
    var snackBarMessage by remember { mutableStateOf<String?>(null) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            EditProfileEffect.NavigateBack -> navController.popBackStack()
            EditProfileEffect.NavigateToLogin -> {
                rootNavController.navigate(Route.LoginRoute) {
                    popUpTo(Route.AppRoute) { inclusive = true }
                }
            }
            is EditProfileEffect.NavigateToForgotPassword -> {
                rootNavController.navigate(
                    Route.ForgotPasswordRoute(
                        initialEmail = effect.email,
                        fromProfile = true
                    )
                )
            }
            is EditProfileEffect.ShowSnackbar -> {
                snackBarMessage = getString(effect.message)
            }
        }
    }

    LaunchedEffect(snackBarMessage) {
        if (snackBarMessage != null) {
            delay(3000L)
            snackBarMessage = null
        }
    }

    Scaffold(
        fullScreen = true,
        modifier = modifier,
        snackbar = { Snackbar(message = snackBarMessage) }
    ) {
        EditProfileScreenContent(
            uiState = uiState,
            listener = viewModel
        )
    }
}

@Composable
fun EditProfileScreenContent(
    uiState: EditProfileUiState,
    listener: EditProfileInteractionListener,
    modifier: Modifier = Modifier
) {
    val launchImagePicker = rememberImagePickerLauncher { bytes ->
        listener.onProfileImagePicked(bytes)
    }
    val layoutDirection = LocalLayoutDirection.current
    val avatarRingBrush = if (uiState.isSubscribed) {
        Brush.linearGradient(Theme.color.gradients.primary)
    } else {
        Brush.linearGradient(
            listOf(
                Theme.color.surfaces.onSurfaceAt3,
                Theme.color.surfaces.onSurfaceAt3
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Theme.color.surfaces.surface)
            .navigationBarsPadding()
    ) {
        AppBar(
            title = stringResource(Res.string.edit_profile),
            onBackClick = { listener.onBackClick() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Avatar Header matching MoreHeaderSection
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (uiState.isSubscribed) 2.5.dp else 1.dp,
                            brush = avatarRingBrush,
                            shape = CircleShape
                        )
                        .padding(if (uiState.isSubscribed) 4.dp else 0.dp)
                        .clip(CircleShape)
                        .clickable { launchImagePicker() },
                    contentAlignment = Alignment.Center
                ) {
                    val imageModifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)

                    when {
                        uiState.pickedImageBytes != null -> {
                            Image(
                                model = uiState.pickedImageBytes,
                                contentDescription = stringResource(Res.string.profile_image),
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop
                            )
                        }
                        !uiState.isImageRemoved && !uiState.initialProfileImageUrl.isNullOrBlank() -> {
                            Image(
                                model = uiState.initialProfileImageUrl,
                                contentDescription = stringResource(Res.string.profile_image),
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(Res.drawable.ic_no_profile_img),
                                error = painterResource(Res.drawable.ic_no_profile_img)
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(Res.drawable.ic_no_profile_img),
                                contentDescription = stringResource(Res.string.profile_image),
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Theme.color.brand.primary)
                        .border(2.dp, Theme.color.surfaces.surface, CircleShape)
                        .clickable { launchImagePicker() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_edit_24),
                        contentDescription = stringResource(Res.string.change_photo),
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (uiState.isSubscribed) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Theme.color.surfaces.onSurfaceAt5)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(Theme.color.gradients.logo),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_crown_24),
                        contentDescription = null,
                        tint = Theme.color.brand.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(Res.string.premium_member_badge),
                        style = Theme.textStyle.label.mediumMedium12,
                        color = Theme.color.brand.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.change_photo),
                    style = Theme.textStyle.label.mediumMedium14,
                    color = Theme.color.brand.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Theme.color.surfaces.onSurfaceAt5)
                        .clickable { launchImagePicker() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
                if (uiState.hasAnyAvatar) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Theme.color.system.error)
                            .clickable { listener.onRemovePhotoClick() }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_trash),
                            contentDescription = null,
                            tint = Theme.color.system.errorContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(Res.string.remove_photo),
                            style = Theme.textStyle.label.mediumMedium14,
                            color = Theme.color.system.errorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Personal Information section
            Text(
                text = stringResource(Res.string.personal_info),
                style = Theme.textStyle.label.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .padding(bottom = 8.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurfaceAt3,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InputField(
                    value = uiState.name,
                    onValueChange = { listener.onNameChange(it) },
                    placeholder = stringResource(Res.string.name),
                    error = uiState.nameError?.let { stringResource(it) }.orEmpty(),
                    isErrorMessageShown = true,
                    leadingIcon = Res.drawable.ic_user,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )

                InputField(
                    value = uiState.email,
                    onValueChange = {},
                    placeholder = stringResource(Res.string.email),
                    readOnly = true,
                    isFocusEnabled = false,
                    leadingIcon = Res.drawable.ic_email
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    text = stringResource(Res.string.save_changes),
                    onClick = { listener.onSaveProfileClick() },
                    isEnabled = uiState.hasProfileChanges && !uiState.isSavingProfile,
                    isLoading = uiState.isSavingProfile
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Security / Change Password section
            Text(
                text = stringResource(Res.string.security),
                style = Theme.textStyle.label.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .padding(bottom = 8.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurfaceAt3,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { listener.onToggleChangePasswordSection() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_lock),
                            contentDescription = null,
                            tint = Theme.color.surfaces.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(Res.string.change_password),
                            style = Theme.textStyle.title.mediumMedium16,
                            color = Theme.color.surfaces.onSurface
                        )
                    }

                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow),
                        contentDescription = null,
                        tint = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                rotationZ = if (uiState.isChangePasswordExpanded) 90f else 0f
                                if (!uiState.isChangePasswordExpanded && layoutDirection == LayoutDirection.Rtl) {
                                    scaleX = -1f
                                }
                            }
                    )
                }

                AnimatedVisibility(visible = uiState.isChangePasswordExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.change_password_desc),
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )

                        InputField(
                            value = uiState.currentPassword,
                            onValueChange = { listener.onCurrentPasswordChange(it) },
                            placeholder = stringResource(Res.string.current_password),
                            error = uiState.currentPasswordError?.let { stringResource(it) }.orEmpty(),
                            isErrorMessageShown = true,
                            isPasswordField = !uiState.isCurrentPasswordVisible,
                            leadingIcon = Res.drawable.ic_lock,
                            trailingIcon = if (uiState.isCurrentPasswordVisible) Res.drawable.ic_eye_not_visible else Res.drawable.ic_eye_visible,
                            onTrailingIconClick = { listener.onToggleCurrentPasswordVisibility() },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            )
                        )

                        InputField(
                            value = uiState.newPassword,
                            onValueChange = { listener.onNewPasswordChange(it) },
                            placeholder = stringResource(Res.string.new_password),
                            error = uiState.newPasswordError?.let { stringResource(it) }.orEmpty(),
                            isErrorMessageShown = true,
                            isPasswordField = !uiState.isNewPasswordVisible,
                            leadingIcon = Res.drawable.ic_lock,
                            trailingIcon = if (uiState.isNewPasswordVisible) Res.drawable.ic_eye_not_visible else Res.drawable.ic_eye_visible,
                            onTrailingIconClick = { listener.onToggleNewPasswordVisibility() },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            )
                        )

                        InputField(
                            value = uiState.confirmNewPassword,
                            onValueChange = { listener.onConfirmNewPasswordChange(it) },
                            placeholder = stringResource(Res.string.confirm_new_password),
                            error = uiState.confirmPasswordError?.let { stringResource(it) }.orEmpty(),
                            isErrorMessageShown = true,
                            isPasswordField = !uiState.isConfirmPasswordVisible,
                            leadingIcon = Res.drawable.ic_lock,
                            trailingIcon = if (uiState.isConfirmPasswordVisible) Res.drawable.ic_eye_not_visible else Res.drawable.ic_eye_visible,
                            onTrailingIconClick = { listener.onToggleConfirmPasswordVisibility() },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = stringResource(Res.string.forgot_password),
                                style = Theme.textStyle.label.mediumMedium12,
                                color = Theme.color.brand.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { listener.onForgotPasswordClick() }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        Button(
                            text = stringResource(Res.string.update_password),
                            onClick = { listener.onUpdatePasswordClick() },
                            isEnabled = !uiState.isUpdatingPassword,
                            isLoading = uiState.isUpdatingPassword
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Delete Account section
            val destructiveColor = Theme.color.system.onErrorContainer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = destructiveColor.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { listener.onDeleteAccountClick() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_trash),
                        contentDescription = null,
                        tint = destructiveColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(Res.string.delete_account),
                        style = Theme.textStyle.title.mediumMedium16,
                        color = destructiveColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Delete Account confirmation Bottom Sheet
        if (uiState.showDeleteAccountDialog) {
            DestructiveConfirmBottomSheet(
                title = stringResource(Res.string.delete_account_confirm_title),
                description = stringResource(Res.string.delete_account_confirm_desc),
                confirmText = stringResource(Res.string.delete),
                cancelText = stringResource(Res.string.cancel),
                destructiveColor = Theme.color.system.onErrorContainer,
                isConfirmLoading = uiState.isDeletingAccount,
                onConfirm = { listener.onDeleteAccountConfirm() },
                onDismiss = { listener.onDeleteAccountDismiss() }
            )
        }
    }
}

