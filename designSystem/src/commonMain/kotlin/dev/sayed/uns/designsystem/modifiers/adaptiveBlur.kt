package dev.sayed.uns.designsystem.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

expect fun Modifier.adaptiveBlur(
    radius: Dp = 20.dp,
    fallbackColor: Color = Color.Black.copy(alpha = 0.50f)
): Modifier