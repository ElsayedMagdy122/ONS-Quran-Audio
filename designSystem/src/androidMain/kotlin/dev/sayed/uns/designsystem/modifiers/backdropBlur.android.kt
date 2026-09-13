package dev.sayed.uns.designsystem.modifiers

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

actual fun Modifier.backdropBlur(radius: Dp): Modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    this.graphicsLayer {
        val blurPx = radius.toPx()
        if (blurPx > 0) {
            renderEffect = RenderEffect.createBlurEffect(
                blurPx, blurPx, Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
    }
} else {
    // Improved fallback for Android < 12:
    this.drawWithContent {
        drawContent()
        
        drawRect(
            color = Color.Black.copy(alpha = 0.2f)
        )
        
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.3f),
                0.5f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.3f)
            )
        )
        
        drawRect(
            brush = Brush.horizontalGradient(
                0.0f to Color.Black.copy(alpha = 0.3f),
                0.5f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.3f)
            )
        )
    }
}
