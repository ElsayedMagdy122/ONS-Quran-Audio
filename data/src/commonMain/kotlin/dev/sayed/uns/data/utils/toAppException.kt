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

    return when (this) {

        is NetworkException.UnknownNetworkException ->
            NetworkException.NoInternetException()

        is SocketTimeoutException ->
            NetworkException.TimeoutException()

        is IOException ->
            NetworkException.ServerUnreachableException()

        is ClientRequestException ->
            NetworkException.HttpException(
                code = response.status.value,
                body = response.bodyAsText()
            )

        is ServerResponseException ->
            NetworkException.HttpException(
                code = response.status.value,
                body = response.bodyAsText()
            )

        else ->
            AppException.UnknownException(this)
    }
}