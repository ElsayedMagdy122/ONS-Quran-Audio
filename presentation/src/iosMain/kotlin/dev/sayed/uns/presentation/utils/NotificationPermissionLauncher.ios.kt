package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberNotificationPermissionLauncher(onGranted: () -> Unit): () -> Unit {
    return remember(onGranted) {
        {
            onGranted()
        }
    }
}
