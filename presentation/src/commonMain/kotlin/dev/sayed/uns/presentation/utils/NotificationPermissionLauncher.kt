package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable

/**
 * Platform-independent hook to request notification permission only when needed.
 * - On Android 13+, it checks POST_NOTIFICATIONS permission and requests it if missing before running [onGranted].
 * - On older Android or other platforms, it executes [onGranted] immediately.
 */
@Composable
expect fun rememberNotificationPermissionLauncher(onGranted: () -> Unit): () -> Unit
