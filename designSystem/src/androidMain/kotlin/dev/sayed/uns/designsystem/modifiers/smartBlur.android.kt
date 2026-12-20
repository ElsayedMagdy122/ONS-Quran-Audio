package dev.sayed.uns.designsystem.modifiers

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.unit.Dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Professional Adaptive Blur Implementation.
 * 
 * - API 31+: Hardware-accelerated Gaussian Blur.
 * - Legacy: Jittered Golden Spiral Sampling (12-pass) with Alpha Blending.
 *   This technique provides a smooth, painterly blur by dispersing the content
 *   energy across multiple transparent layers, avoiding "ghosting".
 */
actual fun Modifier.smartBlur(
    radius: Dp
): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.graphicsLayer {
            val radiusPx = radius.toPx()
            if (radiusPx > 0f) {
                // Scale slightly to remove edge artifacts from blur
                scaleX = 1.05f
                scaleY = 1.05f
                renderEffect = RenderEffect.createBlurEffect(
                    radiusPx,
                    radiusPx,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }
        }
    } else {
        this.drawWithContent {
            val radiusPx = radius.toPx()
            if (radiusPx <= 2f) {
                drawContent()
                return@drawWithContent
            }

            val iterations = 12
            val goldenAngle = 2.39996f // Golden angle in radians
            val maxOffset = radiusPx / 3f
            
            // Paint with low alpha to allow smooth accumulation
            val alphaPaint = Paint().apply {
                this.alpha = 0.25f 
            }

            // Outer SaveLayer to ensure proper alpha accumulation and clipping
            drawContext.canvas.withSaveLayer(
                androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height), 
                Paint()
            ) {
                // 1. Center Pass (Sharper base)
                drawContent()

                // 2. Dispersion Passes (Creating the haze)
                for (i in 1..iterations) {
                    val r = maxOffset * (i.toFloat() / iterations)
                    val theta = i * goldenAngle
                    
                    val dx = r * cos(theta)
                    val dy = r * sin(theta)

                    drawContext.canvas.save()
                    drawContext.canvas.translate(dx, dy)
                    
                    // We use an inner layer to apply alpha to the complex content of drawContent
                    drawContext.canvas.withSaveLayer(
                        androidx.compose.ui.geometry.Rect(-maxOffset, -maxOffset, size.width + maxOffset, size.height + maxOffset),
                        alphaPaint
                    ) {
                        drawContent()
                    }
                    
                    drawContext.canvas.restore()
                }
            }
        }.graphicsLayer {
            // Anti-aliasing and edge cleanup
            scaleX = 1.1f
            scaleY = 1.1f
            clip = true
            // Slight dimming helps simulate the light absorption of a blur
            alpha = 0.96f
        }
    }
}
