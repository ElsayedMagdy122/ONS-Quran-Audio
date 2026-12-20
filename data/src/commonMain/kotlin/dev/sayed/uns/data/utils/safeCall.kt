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
        println("UNS_DEBUG: safeCall exception: ${e.message}")
        e.printStackTrace()
        throw e.toAppException()
    }
}

suspend fun <T, R> offlineFirstCall(
    fetchRemote: suspend () -> T,
    saveCache: suspend (T) -> Unit = {},
    fetchCache: suspend () -> R,
    mapRemote: (T) -> R,
    isCacheEnabled: Boolean = true
): R {
    if (!isCacheEnabled) {
        val remoteData = fetchRemote()
        return mapRemote(remoteData)
    }
    return try {
        val remoteData = fetchRemote()
        try {
            saveCache(remoteData)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("UNS_DEBUG: saveCache exception: ${e.message}")
            e.printStackTrace()
        }
        mapRemote(remoteData)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        println("UNS_DEBUG: offlineFirstCall remote fetch failed, falling back to cache. Error: ${e.message}")
        e.printStackTrace()
        fetchCache()
    }
}

fun <T> Flow<T>.safeFlow(): Flow<T> =
    catch { e ->
        println("UNS_DEBUG: safeFlow exception: ${e.message}")
        e.printStackTrace()
        throw e.toAppException()
    }
