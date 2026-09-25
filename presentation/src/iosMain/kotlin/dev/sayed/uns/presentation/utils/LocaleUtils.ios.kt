package dev.sayed.uns.presentation.utils

import platform.Foundation.NSUserDefaults

actual fun setAppLocale(languageCode: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(languageCode), forKey = "AppleLanguages")
    NSUserDefaults.standardUserDefaults.synchronize()
}
