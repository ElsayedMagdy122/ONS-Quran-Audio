package dev.sayed.uns.designsystem.modifiers

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import dev.sayed.uns.designsystem.theme.Theme

fun Modifier.shimmer(
    visible: Boolean = true,
    shape: Shape? = null,
): Modifier = composed {
    if (!visible)return@composed this

    val resolvedBaseColor = Theme.color.surfaces.surfaceContainer
    val resolvedHighlightColor =  Theme.color.surfaces.surfaceVariant

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslation"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            resolvedBaseColor,
            resolvedHighlightColor,
            resolvedBaseColor,
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    if (shape != null) {
        this.background(brush, shape)
    } else {
        this.background(brush)
    }
}