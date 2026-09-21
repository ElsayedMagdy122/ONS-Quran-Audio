package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import kotlin.random.Random

@Composable
fun WaveformProgress(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    trackId: String = "default"
) {
    val barCount = 50
    val waveData = remember(trackId) {
        val random = Random(trackId.hashCode())
        List(barCount) { random.nextFloat().coerceIn(0.2f, 1f) }
    }

    val activeColor = Theme.color.brand.primary
    val inactiveColor = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.3f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp) // Increased height to ensure centering is visible
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onProgressChange(offset.x / size.width)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    onProgressChange((change.position.x / size.width).coerceIn(0f, 1f))
                }
            }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = (canvasWidth / barCount) * 0.6f
        val gap = (canvasWidth / barCount) * 0.4f
        
        // Draw bars
        waveData.forEachIndexed { index, heightFraction ->
            val isPlayed = (index.toFloat() / barCount) < progress
            val color = if (isPlayed) activeColor else inactiveColor
            
            val barHeight = canvasHeight * 0.6f * heightFraction // Use 60% of canvas height for bars
            val x = index * (barWidth + gap)
            val y = (canvasHeight - barHeight) / 2
            
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
        
        // Draw circle thumb at current progress
        val thumbX = progress * canvasWidth
        val thumbY = canvasHeight / 2
        val thumbRadius = 6.dp.toPx()
        
        // Outer glow/shadow for thumb
        drawCircle(
            color = activeColor.copy(alpha = 0.2f),
            radius = thumbRadius * 2,
            center = Offset(thumbX, thumbY)
        )
        
        // Thumb circle
        drawCircle(
            color = activeColor,
            radius = thumbRadius,
            center = Offset(thumbX, thumbY)
        )
        
        // Inner white dot
        drawCircle(
            color = Color.White,
            radius = thumbRadius * 0.4f,
            center = Offset(thumbX, thumbY)
        )
    }
}

@Preview
@Composable
private fun WaveformProgressPreview() {
    UNSTheme {
        WaveformProgress(
            progress = 0.5f,
            onProgressChange = {}
        )
    }
}
