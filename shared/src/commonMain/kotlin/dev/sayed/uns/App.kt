package dev.sayed.uns

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.presentation.navigation.AppNavigation
import dev.sayed.uns.presentation.utils.setAppLocale
import dev.sayed.uns.repository.SettingsRepository
import org.koin.compose.koinInject

@Composable
@Preview
fun App(
    isSystemDarkTheme: Boolean = isSystemInDarkTheme()
) {
    val settingsRepository: SettingsRepository = koinInject()
    val themeStr by settingsRepository.themeFlow.collectAsState(initial = "system")
    val langCode by settingsRepository.languageFlow.collectAsState(initial = "ar")

    val appTheme = AppTheme.fromValue(themeStr)
    val isAppDark = when (appTheme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> isSystemDarkTheme
    }

    LaunchedEffect(langCode) {
        setAppLocale(langCode)
    }

    key(langCode, themeStr, isSystemDarkTheme) {
        UNSTheme(isDarkTheme = isAppDark) {
            AppNavigation()
        }
    }
}
