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

suspend fun <T, R> offlineFirstCall(
    fetchRemote: suspend () -> T,
    saveCache: suspend (T) -> Unit = {},
    fetchCache: suspend () -> R,
    mapRemote: (T) -> R
): R {
    return try {
        val remoteData = fetchRemote()
        try {
            saveCache(remoteData)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {}
        mapRemote(remoteData)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        fetchCache()
    }
}

fun <T> Flow<T>.safeFlow(): Flow<T> =
    catch { e ->
        throw e.toAppException()
    }