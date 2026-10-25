package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberBatteryOptimizationLauncher(): () -> Unit {
    val context = LocalContext.current
    return {
        requestIgnoreBatteryOptimizations(context)
    }
}
