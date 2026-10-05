package dev.sayed.uns.presentation.utils

import androidx.compose.ui.platform.UriHandler

actual fun openUrl(url: String, uriHandler: UriHandler) {
    // TODO: Implement platform-specific URL handling for iOS if needed
    try {
        uriHandler.openUri(url)
    } catch (e: Exception) {
    }
}
