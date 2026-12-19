package dev.sayed.uns.data.utils

import dev.sayed.uns.data.BuildKonfig

fun formatStorageUrl(path: String?, bucket: String): String {
    if (path.isNullOrBlank()) return ""
    val trimmed = path.trim()
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        return trimmed
    }
    val cleanPath = trimmed.trimStart('/')
    val baseUrl = BuildKonfig.SUPABASE_URL.trimEnd('/')
    return "$baseUrl/storage/v1/object/public/$bucket/$cleanPath"
}

/**
 * Extracts only the relative file path inside the given Supabase Storage [bucket]
 * so that only the last part (e.g. `userId_timestamp.webp`) is persisted in the DB/cache.
 * If the value is an external URL not belonging to this bucket, it is returned as-is.
 */
fun extractStorageFileName(pathOrUrl: String?, bucket: String): String? {
    val trimmed = pathOrUrl?.trim().orEmpty()
    if (trimmed.isBlank()) return null

    val marker = "/storage/v1/object/public/$bucket/"
    return when {
        trimmed.contains(marker) -> trimmed.substringAfter(marker).substringBefore("?").trimStart('/').ifBlank { null }
        trimmed.contains("/$bucket/") -> trimmed.substringAfter("/$bucket/").substringBefore("?").trimStart('/').ifBlank { null }
        else -> trimmed.trimStart('/').ifBlank { null }
    }
}

/**
 * Returns the relative storage object key if [pathOrUrl] points to a file inside [bucket]
 * (either already relative or a Supabase public URL for that bucket), otherwise null.
 */
fun extractBucketObjectKey(pathOrUrl: String?, bucket: String): String? {
    val trimmed = pathOrUrl?.trim().orEmpty()
    if (trimmed.isBlank()) return null

    val marker = "/storage/v1/object/public/$bucket/"
    return when {
        trimmed.contains(marker) -> trimmed.substringAfter(marker).substringBefore("?").trimStart('/').ifBlank { null }
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> null
        else -> trimmed.substringBefore("?").trimStart('/').ifBlank { null }
    }
}
