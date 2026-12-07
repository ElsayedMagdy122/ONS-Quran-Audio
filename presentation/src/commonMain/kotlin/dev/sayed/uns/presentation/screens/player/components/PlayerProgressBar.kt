package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.utils.formatTime

@Composable
fun PlayerProgressBar(
    currentPositionMs: Long,
    durationMs: Long,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    val elapsedText = formatTime(currentPositionMs)
    val durationText = formatTime(durationMs)

    val activeTrackColor = Theme.color.brand.primary
    val inactiveTrackColor = Theme.color.surfaces.surfaceVariant
    val thumbColor = Theme.color.surfaces.onSurface

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val newProgress = (offset.x / size.width).coerceIn(0f, 1f)
                        val actualProgress = if (isRtl) 1f - newProgress else newProgress
                        onProgressChange(actualProgress)
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val trackHeight = 4.dp.toPx()
            val thumbRadius = 6.dp.toPx()
            val centerY = height / 2f

            val clampedProgress = progress.coerceIn(0f, 1f)
            val activeWidth = if (isRtl) width * (1f - clampedProgress) else width * clampedProgress

            // Draw Inactive Track
            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(0f, centerY - trackHeight / 2f),
                size = Size(width, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // Draw Active Track
            if (isRtl) {
                drawRoundRect(
                    color = activeTrackColor,
                    topLeft = Offset(activeWidth, centerY - trackHeight / 2f),
                    size = Size(width - activeWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )
            } else {
                drawRoundRect(
                    color = activeTrackColor,
                    topLeft = Offset(0f, centerY - trackHeight / 2f),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )
            }

            // Draw Thumb Dot
            val thumbX = if (isRtl) activeWidth else activeWidth
            drawCircle(
                color = thumbColor,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Elapsed time on left (counting forward), total duration on right (static)
            val leftText = if (isRtl) durationText else elapsedText
            val rightText = if (isRtl) elapsedText else durationText

            Text(
                text = leftText,
                style = Theme.textStyle.label.smallRegular12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
            Text(
                text = rightText,
                style = Theme.textStyle.label.smallRegular12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun PlayerProgressBarPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerProgressBar(
            currentPositionMs = 19000L,
            durationMs = 29000L,
            progress = 0.65f,
            onProgressChange = {}
        )
    }
}
