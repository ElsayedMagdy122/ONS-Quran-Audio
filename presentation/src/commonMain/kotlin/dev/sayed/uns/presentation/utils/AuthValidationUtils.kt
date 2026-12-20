package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable
import dev.sayed.uns.presentation.screens.login.model.LoginScreenState
import dev.sayed.uns.presentation.screens.signup.model.SignUpScreenState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_NAME_LENGTH = 20
    const val OTP_LENGTH = 6

    private val EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    private val NAME_REGEX = "^[a-zA-Z\\u0600-\\u06FF\\s]+$".toRegex()
    private val PASSWORD_REGEX = "^[a-zA-Z0-9@#$%^&+=_.*!\\-]{6,}$".toRegex()

    fun isValidEmail(email: String): Boolean = email.trim().matches(EMAIL_REGEX)
    fun isValidName(name: String): Boolean = name.trim().matches(NAME_REGEX)
    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH && password.matches(PASSWORD_REGEX)
    fun isValidOtp(otp: String, length: Int = OTP_LENGTH): Boolean = otp.length == length && otp.all { it.isDigit() }

    fun validateEmail(email: String): StringResource? = when {
        email.isBlank() -> Res.string.validation_empty_email
        !isValidEmail(email) -> Res.string.validation_invalid_email_format
        else -> null
    }

    fun validateName(name: String): StringResource? = when {
        name.isBlank() -> Res.string.validation_empty_name
        name.trim().length > MAX_NAME_LENGTH -> Res.string.validation_name_too_long
        !isValidName(name) -> Res.string.validation_invalid_characters
        else -> null
    }

    fun validatePassword(password: String): StringResource? = when {
        password.isEmpty() -> Res.string.validation_empty_password
        password.length < MIN_PASSWORD_LENGTH -> Res.string.validation_password_too_short
        !password.matches(PASSWORD_REGEX) -> Res.string.validation_invalid_password_chars
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): StringResource? = when {
        confirmPassword.isEmpty() -> Res.string.validation_empty_password
        password != confirmPassword -> Res.string.validation_passwords_not_match
        else -> null
    }

    fun validateOtp(otp: String, length: Int = OTP_LENGTH): StringResource? = when {
        !isValidOtp(otp, length) -> Res.string.validation_invalid_otp
        else -> null
    }
}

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
