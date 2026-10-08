package dev.sayed.uns.presentation.screens.signup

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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Button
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

    Scaffold(
        fullScreen = true,
        modifier = modifier
    ) {
        SignUpScreenContent(
            uiState = uiState,
            interactionListener = viewModel
        )
    }
}

@Composable
fun SignUpScreenContent(
    uiState: SignUpScreenState,
    interactionListener: SignUpInteractionListener,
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
        AuthHeader(title = stringResource(Res.string.signup))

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
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Button(
            text = stringResource(Res.string.signup),
            onClick = { interactionListener.onSignUpClick() },
            modifier = Modifier.padding(bottom = 40.dp),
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
                text = stringResource(Res.string.dont_have_an_account),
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
