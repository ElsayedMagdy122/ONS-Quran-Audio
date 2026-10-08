package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable
import dev.sayed.uns.presentation.screens.login.model.LoginScreenState
import dev.sayed.uns.presentation.screens.signup.model.SignUpScreenState
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun getLoginEmailError(error: LoginScreenState.ValidationError?): String {
    return when (error) {
        LoginScreenState.ValidationError.EMPTY_FIELD -> stringResource(Res.string.validation_empty_email)
        LoginScreenState.ValidationError.INVALID_EMAIL -> stringResource(Res.string.validation_invalid_email_format)
        else -> if (error != null) stringResource(Res.string.validation_invalid_email) else ""
    }
}

@Composable
fun getLoginPasswordError(error: LoginScreenState.ValidationError?): String {
    return when (error) {
        LoginScreenState.ValidationError.EMPTY_FIELD -> stringResource(Res.string.validation_empty_password)
        LoginScreenState.ValidationError.TOO_SHORT_FIELD -> stringResource(Res.string.validation_password_too_short)
        LoginScreenState.ValidationError.INVALID_CHARACTERS -> stringResource(Res.string.validation_invalid_password_chars)
        else -> if (error != null) stringResource(Res.string.validation_invalid_password) else ""
    }
}

@Composable
fun getSignUpNameError(error: SignUpScreenState.ValidationError?): String {
    return when (error) {
        SignUpScreenState.ValidationError.EMPTY_FIELD -> stringResource(Res.string.validation_empty_name)
        SignUpScreenState.ValidationError.TOO_LONG_FIELD -> stringResource(Res.string.validation_name_too_long)
        SignUpScreenState.ValidationError.INVALID_CHARACTERS -> stringResource(Res.string.validation_invalid_characters)
        else -> if (error != null) stringResource(Res.string.validation_invalid_email) else ""
    }
}

@Composable
fun getSignUpEmailError(error: SignUpScreenState.ValidationError?): String {
    return when (error) {
        SignUpScreenState.ValidationError.EMPTY_FIELD -> stringResource(Res.string.validation_empty_email)
        SignUpScreenState.ValidationError.INVALID_EMAIL -> stringResource(Res.string.validation_invalid_email_format)
        else -> if (error != null) stringResource(Res.string.validation_invalid_email) else ""
    }
}

@Composable
fun getSignUpPasswordError(error: SignUpScreenState.ValidationError?): String {
    return when (error) {
        SignUpScreenState.ValidationError.EMPTY_FIELD -> stringResource(Res.string.validation_empty_password)
        SignUpScreenState.ValidationError.TOO_SHORT_FIELD -> stringResource(Res.string.validation_password_too_short)
        SignUpScreenState.ValidationError.INVALID_CHARACTERS -> stringResource(Res.string.validation_invalid_password_chars)
        else -> if (error != null) stringResource(Res.string.validation_invalid_password) else ""
    }
}
