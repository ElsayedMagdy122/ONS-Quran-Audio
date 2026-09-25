package dev.sayed.uns.presentation.utils

import java.util.Locale

actual fun setAppLocale(languageCode: String) {
    val locale = Locale.forLanguageTag(languageCode)
    Locale.setDefault(locale)
}
