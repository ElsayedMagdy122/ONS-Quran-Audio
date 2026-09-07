package dev.sayed.uns.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sayed.uns.designsystem.color.LocalUNSColors
import dev.sayed.uns.designsystem.color.darkThemeColors
import dev.sayed.uns.designsystem.color.lightThemeColors
import dev.sayed.uns.designsystem.text_style.LocalUNSTextStyle
import dev.sayed.uns.designsystem.text_style.defaultTextStyle

@Composable
fun UNSTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val theme = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(
        LocalUNSColors provides theme,
        LocalUNSTextStyle provides defaultTextStyle,
        LocalIsDark provides isDarkTheme
    ) {
        UpdateStatusBarIconsForTheme(isDarkTheme)
        content()
    }
}

internal val LocalIsDark = staticCompositionLocalOf { true }

@Composable
expect fun UpdateStatusBarIconsForTheme(isDark: Boolean)
