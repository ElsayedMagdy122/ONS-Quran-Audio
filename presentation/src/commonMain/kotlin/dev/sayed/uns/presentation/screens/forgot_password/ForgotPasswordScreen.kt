package dev.sayed.uns.presentation.screens.forgot_password

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BackHandler
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Snackbar
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.OtpInputField
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.forgot_password.model.ForgotPasswordEffect
import dev.sayed.uns.presentation.screens.forgot_password.model.ForgotPasswordUiState
import dev.sayed.uns.presentation.utils.AuthValidator
import dev.sayed.uns.presentation.utils.CollectEffect
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.change_email
import uns.presentation.generated.resources.confirm_new_password
import uns.presentation.generated.resources.email
import uns.presentation.generated.resources.forgot_password_desc
import uns.presentation.generated.resources.forgot_password_title
import uns.presentation.generated.resources.ic_email
import uns.presentation.generated.resources.ic_eye_not_visible
import uns.presentation.generated.resources.ic_eye_visible
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_warning
import uns.presentation.generated.resources.new_password
import uns.presentation.generated.resources.resend_code
import uns.presentation.generated.resources.resend_code_in
import uns.presentation.generated.resources.reset_password_desc
import uns.presentation.generated.resources.reset_password_title
import uns.presentation.generated.resources.save_new_password
import uns.presentation.generated.resources.send_verification_code
import uns.presentation.generated.resources.verify_code
import uns.presentation.generated.resources.verify_otp_desc
import uns.presentation.generated.resources.verify_otp_title

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    initialEmail: String = "",
    fromProfile: Boolean = false,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    LaunchedEffect(initialEmail, fromProfile) {
        viewModel.init(initialEmail = initialEmail, fromProfile = fromProfile)
    }

    val uiState by viewModel.screenState.collectAsState()
    var snackBarMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = true) {
        viewModel.onBackClick()
    }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            ForgotPasswordEffect.NavigateBack -> navController.popBackStack()
            ForgotPasswordEffect.NavigateToHomeAfterReset -> {
                navController.navigate(Route.AppRoute) {
                    popUpTo(0) { inclusive = true }
                }
            }
            is ForgotPasswordEffect.ShowSnackbar -> {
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
        ForgotPasswordScreenContent(
            uiState = uiState,
            listener = viewModel
        )
    }
}

@Composable
fun ForgotPasswordScreenContent(
    uiState: ForgotPasswordUiState,
    listener: ForgotPasswordInteractionListener,
    modifier: Modifier = Modifier
) {
    val stepIndex = uiState.step.ordinal
    val appBarTitle = when (uiState.step) {
        ForgotPasswordUiState.Step.ENTER_EMAIL -> stringResource(Res.string.forgot_password_title)
        ForgotPasswordUiState.Step.VERIFY_OTP -> stringResource(Res.string.verify_otp_title)
        ForgotPasswordUiState.Step.RESET_PASSWORD -> stringResource(Res.string.reset_password_title)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Theme.color.surfaces.surface)
            .navigationBarsPadding()
    ) {
        AppBar(
            title = appBarTitle,
            onBackClick = { listener.onBackClick() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 3-step indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { index ->
                    val color by animateColorAsState(
                        if (index <= stepIndex) Theme.color.brand.primary
                        else Theme.color.surfaces.onSurfaceAt3
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            val headerIcon = when (uiState.step) {
                ForgotPasswordUiState.Step.ENTER_EMAIL -> Res.drawable.ic_email
                ForgotPasswordUiState.Step.VERIFY_OTP -> Res.drawable.ic_lock
                ForgotPasswordUiState.Step.RESET_PASSWORD -> Res.drawable.ic_lock
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(headerIcon),
                    contentDescription = null,
                    tint = Theme.color.brand.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = uiState.step,
                modifier = Modifier.fillMaxWidth()
            ) { step ->
                when (step) {
                    ForgotPasswordUiState.Step.ENTER_EMAIL -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(Res.string.forgot_password_title),
                                style = Theme.textStyle.headline.largeBold18,
                                color = Theme.color.surfaces.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.forgot_password_desc),
                                style = Theme.textStyle.label.smallRegular14,
                                color = Theme.color.surfaces.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(28.dp))

                            InputField(
                                value = uiState.email,
                                onValueChange = { listener.onEmailChange(it) },
                                placeholder = stringResource(Res.string.email),
                                error = uiState.emailError?.let { stringResource(it) }.orEmpty(),
                                isErrorMessageShown = true,
                                leadingIcon = Res.drawable.ic_email,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Done
                                ),
                                modifier = Modifier.padding(bottom = 24.dp)
                            )

                            Button(
                                text = stringResource(Res.string.send_verification_code),
                                onClick = { listener.onSendOtpClick() },
                                isEnabled = !uiState.isLoading,
                                isLoading = uiState.isLoading
                            )
                        }
                    }

                    ForgotPasswordUiState.Step.VERIFY_OTP -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(Res.string.verify_otp_title),
                                style = Theme.textStyle.headline.largeBold18,
                                color = Theme.color.surfaces.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.verify_otp_desc, uiState.email),
                                style = Theme.textStyle.label.smallRegular14,
                                color = Theme.color.surfaces.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.change_email),
                                style = Theme.textStyle.label.mediumMedium14,
                                color = Theme.color.brand.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { listener.onChangeEmailClick() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            OtpInputField(
                                value = uiState.otp,
                                onValueChange = { listener.onOtpChange(it) },
                                length = AuthValidator.OTP_LENGTH,
                                isError = uiState.otpError != null,
                                onDone = { listener.onVerifyOtpClick() }
                            )

                            AnimatedVisibility(visible = uiState.otpError != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_warning),
                                        contentDescription = null,
                                        tint = Theme.color.system.errorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = uiState.otpError?.let { stringResource(it) }.orEmpty(),
                                        style = Theme.textStyle.label.smallRegular12,
                                        color = Theme.color.system.errorContainer,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                text = stringResource(Res.string.verify_code),
                                onClick = { listener.onVerifyOtpClick() },
                                isEnabled = uiState.otp.length == AuthValidator.OTP_LENGTH && !uiState.isLoading,
                                isLoading = uiState.isLoading
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            if (uiState.resendCountdownSeconds > 0) {
                                Text(
                                    text = stringResource(Res.string.resend_code_in, uiState.resendCountdownSeconds),
                                    style = Theme.textStyle.label.smallRegular14,
                                    color = Theme.color.surfaces.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = stringResource(Res.string.resend_code),
                                    style = Theme.textStyle.label.mediumMedium14,
                                    color = if (uiState.canResendOtp) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = uiState.canResendOtp) {
                                            listener.onResendOtpClick()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    ForgotPasswordUiState.Step.RESET_PASSWORD -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(Res.string.reset_password_title),
                                style = Theme.textStyle.headline.largeBold18,
                                color = Theme.color.surfaces.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.reset_password_desc),
                                style = Theme.textStyle.label.smallRegular14,
                                color = Theme.color.surfaces.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(28.dp))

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
                                ),
                                modifier = Modifier.padding(bottom = 12.dp)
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
                                ),
                                modifier = Modifier.padding(bottom = 24.dp)
                            )

                            Button(
                                text = stringResource(Res.string.save_new_password),
                                onClick = { listener.onResetPasswordClick() },
                                isEnabled = !uiState.isLoading,
                                isLoading = uiState.isLoading
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
