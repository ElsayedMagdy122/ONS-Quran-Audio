package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable

@Composable
expect fun rememberTimePickerLauncher(onTimeSelected: (Long) -> Unit): () -> Unit
