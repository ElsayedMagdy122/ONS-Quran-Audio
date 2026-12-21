package dev.sayed.uns.presentation.screens.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.AuthHeader
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.signup.model.SignUpEffect
import dev.sayed.uns.presentation.screens.signup.model.SignUpScreenState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.getSignUpEmailError
import dev.sayed.uns.presentation.utils.getSignUpNameError
import dev.sayed.uns.presentation.utils.getSignUpPasswordError
import dev.sayed.uns.presentation.utils.rememberImagePickerLauncher
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun SignUpScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = koinViewModel()
) {
    val uiState by viewModel.screenState.collectAsState()
    var snackBarMessage by remember { mutableStateOf<String?>(null) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            SignUpEffect.NavigateAfterSignUpSuccessfully -> {
                navController.navigate(Route.AppRoute) {
                    popUpTo(Route.SignUpRoute) {
                        inclusive = true
                    }
                }
            }

            SignUpEffect.NavigateToLogin -> {
                navController.popBackStack()
            }

            is SignUpEffect.ShowSnackbar -> {
                snackBarMessage = org.jetbrains.compose.resources.getString(effect.message)
            }
        }
    }

    LaunchedEffect(snackBarMessage) {
        if (snackBarMessage != null) {
            kotlinx.coroutines.delay(3000L)
            snackBarMessage = null
        }
    }

    Scaffold(
        fullScreen = true,
        modifier = modifier,
        snackbar = {
            dev.sayed.uns.designsystem.components.Snackbar(
                message = snackBarMessage
            )
        }
    ) {
        SignUpScreenContent(
            uiState = uiState,
            interactionListener = viewModel
        )

        dev.sayed.uns.presentation.screens.signup.components.OtpVerificationBottomSheet(
            isVisible = uiState.isOtpVerificationVisible,
            email = uiState.email,
            otpCode = uiState.otpCode,
            isLoading = uiState.isOtpLoading,
            resendCountdown = uiState.resendCountdown,
            onOtpCodeChange = { viewModel.onOtpCodeChange(it) },
            onVerifyClick = { viewModel.onVerifyOtpClick() },
            onResendClick = { viewModel.onResendOtpClick() },
            onDismiss = { viewModel.onDismissOtpVerification() }
        )
    }
}

@Composable
fun SignUpScreenContent(
    uiState: SignUpScreenState,
    interactionListener: SignUpInteractionListener,
    modifier: Modifier = Modifier
) {
    val launchImagePicker = rememberImagePickerLauncher { bytes ->
        interactionListener.onProfileImagePicked(bytes)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Theme.color.surfaces.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // App Logo & Welcome Header (Matching LoginScreen)
        AuthHeader(title = stringResource(Res.string.app_welcome_title))

        val nameError = uiState.errors[SignUpScreenState.FormField.NAME]
        val nameErrorMsg = getSignUpNameError(nameError)

        InputField(
            value = uiState.name,
            onValueChange = { interactionListener.onNameChange(it) },
            placeholder = stringResource(Res.string.name),
            error = nameErrorMsg,
            isErrorMessageShown = true,
            isPasswordField = false,
            leadingIcon = Res.drawable.ic_user,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val emailError = uiState.errors[SignUpScreenState.FormField.EMAIL]
        val emailErrorMsg = getSignUpEmailError(emailError)

        InputField(
            value = uiState.email,
            onValueChange = { interactionListener.onEmailChange(it) },
            placeholder = stringResource(Res.string.email),
            error = emailErrorMsg,
            isErrorMessageShown = true,
            isPasswordField = false,
            leadingIcon = Res.drawable.ic_email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val passwordError = uiState.errors[SignUpScreenState.FormField.PASSWORD]
        val passwordErrorMsg = getSignUpPasswordError(passwordError)

        InputField(
            value = uiState.password,
            onValueChange = { interactionListener.onPasswordChange(it) },
            placeholder = stringResource(Res.string.password),
            error = passwordErrorMsg,
            isErrorMessageShown = false,
            isPasswordField = !uiState.isPasswordVisible,
            leadingIcon = Res.drawable.ic_lock,
            trailingIcon = if (uiState.isPasswordVisible) Res.drawable.ic_eye_not_visible else Res.drawable.ic_eye_visible,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            onTrailingIconClick = { interactionListener.onPasswordVisibilityIconClick() },
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Dashed Border Box for Profile Picture (Below fields)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .height(96.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Theme.color.surfaces.surfaceContainer)
                .dashedBorder(
                    strokeWidth = 1.5.dp,
                    color = Theme.color.brand.primary.copy(alpha = 0.6f),
                    cornerRadius = 14.dp
                )
                .clickable { launchImagePicker() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.profileImageBytes != null && uiState.profileImageBytes.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            model = uiState.profileImageBytes,
                            contentDescription = stringResource(Res.string.profile_image),
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = stringResource(Res.string.picture_selected_successfully),
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(Res.string.click_to_change_picture),
                                style = Theme.textStyle.label.smallRegular12,
                                color = Theme.color.brand.primary
                            )
                        }
                    }

                    Icon(
                        painter = painterResource(Res.drawable.ic_check_circle),
                        contentDescription = "تم",
                        tint = Theme.color.brand.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Theme.color.brand.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_image),
                            contentDescription = "اختيار صورة",
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(Res.string.profile_picture_optional),
                            style = Theme.textStyle.title.mediumMedium14,
                            color = Theme.color.surfaces.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(Res.string.click_to_choose_profile),
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Button(
            text = stringResource(Res.string.signup),
            onClick = { interactionListener.onSignUpClick() },
            modifier = Modifier.padding(bottom = 32.dp),
            isLoading = uiState.isLoading
        )

        Row(
            modifier = Modifier
                .wrapContentWidth()
                .padding(bottom = 32.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(Res.string.already_have_an_account),
                color = Theme.color.surfaces.onSurfaceVariant,
                style = Theme.textStyle.label.smallRegular14
            )
            Text(
                text = stringResource(Res.string.login),
                color = Theme.color.brand.primary,
                style = Theme.textStyle.label.mediumMedium14,
                modifier = Modifier.clickable { interactionListener.onLoginClick() }
            )
        }
    }
}

private fun Modifier.dashedBorder(
    strokeWidth: Dp,
    color: Color,
    cornerRadius: Dp,
    dashLength: Dp = 8.dp,
    gapLength: Dp = 6.dp
) = drawWithContent {
    drawContent()
    val strokeWidthPx = strokeWidth.toPx()
    val dashLengthPx = dashLength.toPx()
    val gapLengthPx = gapLength.toPx()
    val cornerRadiusPx = cornerRadius.toPx()

    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLengthPx, gapLengthPx), 0f)
    val stroke = Stroke(width = strokeWidthPx, pathEffect = pathEffect)

    val halfStroke = strokeWidthPx / 2f
    val rect = Rect(
        left = halfStroke,
        top = halfStroke,
        right = size.width - halfStroke,
        bottom = size.height - halfStroke
    )

    val path = Path().apply {
        addRoundRect(RoundRect(rect, cornerRadiusPx, cornerRadiusPx))
    }

    drawPath(path = path, color = color, style = stroke)
}
