package dev.sayed.uns.designsystem.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp

actual fun Modifier.blurEffect(radius: Dp): Modifier = this.blur(radius)
