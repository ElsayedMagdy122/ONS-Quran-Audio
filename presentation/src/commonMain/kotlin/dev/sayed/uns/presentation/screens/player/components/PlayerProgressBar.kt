package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Column(modifier = modifier.fillMaxWidth()) {
        WaveformProgress(
            progress = progress,
            onProgressChange = onProgressChange,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val leftText = if (isRtl) formatTime(durationMs) else formatTime(currentPositionMs)
            val rightText = if (isRtl) formatTime(currentPositionMs) else formatTime(durationMs)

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
            currentPositionMs = 15000L,
            durationMs = 60000L,
            progress = 0.25f,
            onProgressChange = {}
        )
    }
}
