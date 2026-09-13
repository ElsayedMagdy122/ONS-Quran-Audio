package dev.sayed.uns.data.utils

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

suspend fun <T> safeCall(block: suspend () -> T): T {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        throw e.toAppException()
    }
}

fun <T> Flow<T>.safeFlow(): Flow<T> =
    catch { e ->
        throw e.toAppException()
    }