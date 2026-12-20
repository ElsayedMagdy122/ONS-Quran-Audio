package dev.sayed.uns.presentation.utils

import dev.sayed.uns.exception.AppException
import dev.sayed.uns.exception.NetworkException
import org.jetbrains.compose.resources.StringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

fun Throwable.toUiMessage(): StringResource {
    return when (this) {
        is AppException.AuthException.InvalidCredentialsException -> Res.string.error_invalid_credentials
        is AppException.AuthException.EmailAlreadyExistsException -> Res.string.error_email_already_exists
        is AppException.AuthException.WeakPasswordException -> Res.string.error_weak_password
        is AppException.AuthException.UserNotFoundException -> Res.string.error_user_not_found
        is AppException.AuthException.InvalidOtpException -> Res.string.error_invalid_otp
        is AppException.AuthException.TooManyRequestsException -> Res.string.error_too_many_requests
        is AppException.AuthException.SamePasswordException -> Res.string.error_same_password
        is AppException.AuthException.WrongCurrentPasswordException -> Res.string.error_wrong_current_password
        is NetworkException.NoInternetException -> Res.string.error_no_internet
        is NetworkException.TimeoutException -> Res.string.error_timeout
        is NetworkException.ServerUnreachableException -> Res.string.error_server_unreachable
        is AppException -> Res.string.error_generic
        else -> Res.string.error_unexpected
    }
}
