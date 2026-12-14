package dev.sayed.uns.data.utils

import dev.sayed.uns.data.BuildKonfig

fun formatStorageUrl(path: String?, bucket: String): String {
    if (path.isNullOrBlank()) return ""
    if (path.startsWith("http://") || path.startsWith("https://")) {
        return path
    }
    val cleanPath = path.trimStart('/')
    val baseUrl = BuildKonfig.SUPABASE_URL.trimEnd('/')
    return "$baseUrl/storage/v1/object/public/$bucket/$cleanPath"
}
