package dev.sayed.uns.presentation.screens.reminders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.components.WheelTimePicker
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.reminders_save_time
import uns.presentation.generated.resources.reminders_time_label

@Composable
fun TimePickerDialog(
    isVisible: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHour24 by remember(initialHour, initialMinute) { mutableIntStateOf(initialHour) }
    var selectedMinuteVal by remember(initialHour, initialMinute) { mutableIntStateOf(initialMinute) }

    val initialHour12 = when {
        initialHour == 0 -> 12
        initialHour > 12 -> initialHour - 12
        else -> initialHour
    }
    val initialIsPm = initialHour >= 12

    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.reminders_time_label),
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center
            )

            WheelTimePicker(
                selectedHour12 = initialHour12,
                selectedMinute = initialMinute,
                isPm = initialIsPm,
                onTimeChanged = { hour12, minute, isPm ->
                    val hour24 = when {
                        isPm && hour12 < 12 -> hour12 + 12
                        !isPm && hour12 == 12 -> 0
                        else -> hour12
                    }
                    selectedHour24 = hour24
                    selectedMinuteVal = minute
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                text = stringResource(Res.string.reminders_save_time),
                onClick = {
                    onConfirm(selectedHour24, selectedMinuteVal)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
