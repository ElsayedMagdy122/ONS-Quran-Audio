package dev.sayed.uns.designsystem.modifiers

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

actual fun Modifier.backdropBlur(radius: Dp): Modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    this.graphicsLayer {
        val blurPx = radius.toPx()
        renderEffect = RenderEffect.createBlurEffect(
            blurPx, blurPx, Shader.TileMode.CLAMP
        ).asComposeRenderEffect()
    }
} else {
    this
}
