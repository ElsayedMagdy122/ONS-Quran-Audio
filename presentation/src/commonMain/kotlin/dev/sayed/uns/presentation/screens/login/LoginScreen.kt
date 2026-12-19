package dev.sayed.uns.presentation.screens.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.OutlinedButton
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.AuthHeader
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.login.model.LoginEffect
import dev.sayed.uns.presentation.screens.login.model.LoginScreenState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.getLoginEmailError
import dev.sayed.uns.presentation.utils.getLoginPasswordError
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*


@Composable
fun LoginScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState by viewModel.screenState.collectAsState()
    var snackBarMessage by remember { mutableStateOf<String?>(null) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LoginEffect.NavigateToForgetPassword -> {
                navController.navigate(Route.ForgotPasswordRoute(initialEmail = uiState.username))
            }

            LoginEffect.NavigateAfterLoginSuccessfully -> {
                navController.navigate(Route.AppRoute) {
                    popUpTo(Route.LoginRoute) {
                        inclusive = true
                    }
                }
            }

            LoginEffect.NavigateToGuestHome -> {
                navController.navigate(Route.AppRoute) {
                    popUpTo(Route.LoginRoute) {
                        inclusive = true
                    }
                }
            }

            LoginEffect.NavigateToSignUp -> navController.navigate(
                Route.SignUpRoute
            )

            is LoginEffect.ShowSnackbar -> {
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
        LoginScreenContent(
            uiState = uiState,
            interactionListener = viewModel
        )
    }
}

@Composable
fun LoginScreenContent(
    uiState: LoginScreenState,
    interactionListener: LoginInteractionListener,
    modifier: Modifier = Modifier
) {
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
        AuthHeader(title = stringResource(Res.string.app_welcome_title))

        val usernameError = uiState.errors[LoginScreenState.FormField.USERNAME]
        val usernameErrorMsg = getLoginEmailError(usernameError)

        InputField(
            value = uiState.username,
            onValueChange = { interactionListener.onUsernameChange(it) },
            placeholder = stringResource(Res.string.user_name),
            error = usernameErrorMsg.ifEmpty { uiState.error?.let { stringResource(it) }.orEmpty() },
            isErrorMessageShown = usernameErrorMsg.isNotEmpty(),
            isPasswordField = false,
            leadingIcon = Res.drawable.ic_email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val passwordError = uiState.errors[LoginScreenState.FormField.PASSWORD]
        val passwordErrorMsg = getLoginPasswordError(passwordError)

        InputField(
            value = uiState.password,
            onValueChange = { interactionListener.onPasswordChange(it) },
            placeholder = stringResource(Res.string.password),
            error = passwordErrorMsg.ifEmpty { uiState.error?.let { stringResource(it) }.orEmpty() },
            isErrorMessageShown = passwordErrorMsg.isNotEmpty(),
            isPasswordField = !uiState.isPasswordVisible,
            leadingIcon = Res.drawable.ic_lock,
            trailingIcon = if (uiState.isPasswordVisible) Res.drawable.ic_eye_not_visible else Res.drawable.ic_eye_visible,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            onTrailingIconClick = { interactionListener.onPasswordVisibilityIconClick() },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(bottom = 24.dp, top = 12.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .weight(1f)
            ) {
                AnimatedVisibility(
                    visible = passwordErrorMsg.isNotEmpty() || uiState.error != null,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_warning),
                            contentDescription = null,
                            tint = Theme.color.system.errorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = passwordErrorMsg.ifEmpty { uiState.error?.let { stringResource(it) }.orEmpty() },
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.system.errorContainer,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2
                        )
                    }
                }
            }

            Text(
                text = stringResource(Res.string.forgot_password),
                modifier = Modifier
                    .clickable { interactionListener.onForgetPasswordClick() },
                style = Theme.textStyle.label.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }

        Button(
            text = stringResource(Res.string.login),
            onClick = { interactionListener.onLoginClick() },
            modifier = Modifier.padding(bottom = 24.dp),
            isLoading = uiState.isLoading
        )

        Row(
            modifier = Modifier.padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(color = Theme.color.surfaces.onSurfaceAt3)
            )
            Text(
                text = stringResource(Res.string.or),
                color = Theme.color.surfaces.onSurfaceVariant,
                style = Theme.textStyle.label.smallRegular12
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(color = Theme.color.surfaces.onSurfaceAt3)
            )
        }
        OutlinedButton(
            text = stringResource(Res.string.continue_as_a_guest),
            onClick = { interactionListener.onContinueAsAGuestClick() },
            modifier = Modifier
        )
        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .padding(bottom = 32.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(Res.string.dont_have_an_account),
                color = Theme.color.surfaces.onSurfaceVariant,
                style = Theme.textStyle.label.smallRegular14
            )
            Text(
                text = stringResource(Res.string.signup),
                color = Theme.color.brand.primary,
                style = Theme.textStyle.label.mediumMedium14,
                modifier = Modifier.clickable { interactionListener.onSignUpClick() }
            )
        }
    }
}
