package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable

@Composable
actual fun rememberTimePickerLauncher(onTimeSelected: (Long) -> Unit): () -> Unit {
    return {}
}
