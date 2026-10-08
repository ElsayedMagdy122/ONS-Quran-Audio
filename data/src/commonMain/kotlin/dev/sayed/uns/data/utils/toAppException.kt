package dev.sayed.uns.data.utils

import dev.sayed.uns.exception.AppException
import dev.sayed.uns.exception.NetworkException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun Throwable.toAppException(): AppException {

    if (this is CancellationException || this.cause is CancellationException) throw this

    if (this is AppException) return this

    // Check message on generic throwable
    mapMessageToAppException(message)?.let { return it }

    return when (this) {

        is NetworkException.UnknownNetworkException ->
            NetworkException.NoInternetException()

        is SocketTimeoutException ->
            NetworkException.TimeoutException()

        is IOException ->
            NetworkException.ServerUnreachableException()

        is ClientRequestException -> {
            val body = response.bodyAsText()
            mapMessageToAppException(body) ?: NetworkException.HttpException(
                code = response.status.value,
                body = body
            )
        }

        is ServerResponseException ->
            NetworkException.HttpException(
                code = response.status.value,
                body = response.bodyAsText()
            )

        else ->
            AppException.UnknownException(this)
    }
}

private fun mapMessageToAppException(rawMessage: String?): AppException.AuthException? {
    val msg = rawMessage?.lowercase().orEmpty()
    return when {
        msg.contains("invalid login credentials") || msg.contains("invalid_grant") || msg.contains("invalid password") ->
            AppException.AuthException.InvalidCredentialsException()

        msg.contains("already registered") || msg.contains("user already exists") ->
            AppException.AuthException.EmailAlreadyExistsException()

        msg.contains("password") && (msg.contains("weak") || msg.contains("short") || msg.contains("characters")) ->
            AppException.AuthException.WeakPasswordException()

        msg.contains("user not found") || msg.contains("not found") ->
            AppException.AuthException.UserNotFoundException()

        else -> null
    }
}
