package dev.sayed.uns.designsystem.components

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Theme.color.brand.primary,
    strokeWidth: Dp = 2.dp,
    trackColor: Color = Color.Transparent,
) {
    CircularProgressIndicator(
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth,
        trackColor = trackColor
    )
}

@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Theme.color.brand.primary,
    strokeWidth: Dp = 2.dp,
    trackColor: Color = Color.Transparent,
) {
    CircularProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth,
        trackColor = trackColor
    )
}

@Preview
@Composable
fun CircularProgressIndicatorPreview() {
    UNSTheme {
        CircularProgressIndicator()
    }
}
