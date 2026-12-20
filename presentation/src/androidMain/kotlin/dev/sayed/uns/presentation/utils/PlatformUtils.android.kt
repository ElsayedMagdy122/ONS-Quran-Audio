package dev.sayed.uns.presentation.utils

import androidx.compose.ui.platform.UriHandler

actual fun openUrl(url: String, uriHandler: UriHandler) {
    try {
        uriHandler.openUri(url)
    } catch (e: Exception) {
    }
}
