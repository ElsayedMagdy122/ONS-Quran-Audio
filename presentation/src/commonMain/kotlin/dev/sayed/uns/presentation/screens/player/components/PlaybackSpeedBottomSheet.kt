package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.more.components.BottomSheetItem
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.confirm
import uns.presentation.generated.resources.playback_speed
import uns.presentation.generated.resources.speed_normal

@Composable
fun PlaybackSpeedBottomSheet(
    currentSpeed: Float,
    isBottomSheetOpen: Boolean,
    onSpeedSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    var selectedSpeed by remember(currentSpeed) { mutableStateOf(currentSpeed) }

    BottomSheet(
        isVisible = isBottomSheetOpen,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(Res.string.playback_speed),
                style = Theme.textStyle.body.mediumMedium14,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
            )

            speeds.forEach { speed ->
                val text = if (speed == 1.0f) {
                    stringResource(Res.string.speed_normal)
                } else {
                    "${speed}x"
                }

                BottomSheetItem(
                    isSelected = selectedSpeed == speed,
                    text = text,
                    onClick = { selectedSpeed = speed },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                text = stringResource(Res.string.confirm),
                onClick = {
                    onSpeedSelected(selectedSpeed)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
