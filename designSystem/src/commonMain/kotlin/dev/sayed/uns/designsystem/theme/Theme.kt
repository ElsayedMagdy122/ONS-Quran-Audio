package dev.sayed.uns.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.sayed.uns.designsystem.color.LocalUNSColors
import dev.sayed.uns.designsystem.color.UNSColors
import dev.sayed.uns.designsystem.text_style.LocalUNSTextStyle
import dev.sayed.uns.designsystem.text_style.UNSTextStyle

object Theme {
    val color: UNSColors
        @Composable @ReadOnlyComposable get() = LocalUNSColors.current

    val textStyle: UNSTextStyle
        @Composable @ReadOnlyComposable get() = LocalUNSTextStyle.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalIsDark.current
}
