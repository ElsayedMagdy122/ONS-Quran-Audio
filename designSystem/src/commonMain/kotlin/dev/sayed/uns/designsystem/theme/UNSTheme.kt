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
import androidx.compose.ui.text.font.FontFamily
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.hafs

@Composable
fun UNSTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val theme = if (isDarkTheme) darkThemeColors else lightThemeColors
    val quranFontFamily = FontFamily(org.jetbrains.compose.resources.Font(uns.designsystem.generated.resources.Res.font.hafs))
    val typography = defaultTextStyle.copy(
        quran = defaultTextStyle.quran.copy(fontFamily = quranFontFamily)
    )

    CompositionLocalProvider(
        LocalUNSColors provides theme,
        LocalUNSTextStyle provides typography,
        LocalIsDark provides isDarkTheme
    ) {
        UpdateStatusBarIconsForTheme(isDarkTheme)
        content()
    }
}

internal val LocalIsDark = staticCompositionLocalOf { true }

@Composable
expect fun UpdateStatusBarIconsForTheme(isDark: Boolean)
