package dev.sayed.uns.presentation.utils

import androidx.compose.runtime.Composable
import platform.Foundation.NSUserDefaults

@Composable
actual fun UpdateLocale(languageCode: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(languageCode), forKey = "AppleLanguages")
    NSUserDefaults.standardUserDefaults.synchronize()
}
