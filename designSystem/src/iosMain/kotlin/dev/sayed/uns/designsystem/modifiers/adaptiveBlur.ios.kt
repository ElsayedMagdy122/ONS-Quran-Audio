package dev.sayed.uns.designsystem.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

actual fun Modifier.adaptiveBlur(
    radius: Dp,
    fallbackColor: Color
): Modifier {
    return this.blur(radius)
}