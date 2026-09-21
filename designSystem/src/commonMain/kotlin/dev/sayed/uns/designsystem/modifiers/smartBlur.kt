package dev.sayed.uns.designsystem.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A smart blur modifier that provides native high-quality blur on supported platforms
 * and a performant simulation on legacy platforms.
 *
 * @param radius The blur radius.
 */
expect fun Modifier.smartBlur(
    radius: Dp = 20.dp
): Modifier
