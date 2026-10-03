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
import dev.sayed.uns.presentation.screens.player.model.SleepTimerOption
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.confirm
import uns.presentation.generated.resources.end_of_surah
import uns.presentation.generated.resources.minutes_10
import uns.presentation.generated.resources.minutes_15
import uns.presentation.generated.resources.minutes_30
import uns.presentation.generated.resources.minutes_45
import uns.presentation.generated.resources.minutes_5
import uns.presentation.generated.resources.minutes_60
import uns.presentation.generated.resources.sleep_timer
import uns.presentation.generated.resources.timer_off

@Composable
fun SleepTimerBottomSheet(
    currentOption: SleepTimerOption,
    isBottomSheetOpen: Boolean,
    onOptionSelected: (SleepTimerOption) -> Unit,
    onDismiss: () -> Unit
) {
    val options = SleepTimerOption.entries
    var selectedOption by remember(currentOption) { mutableStateOf(currentOption) }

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
                text = stringResource(Res.string.sleep_timer),
                style = Theme.textStyle.body.mediumMedium14,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
            )

            options.forEach { option ->
                val text = when (option) {
                    SleepTimerOption.OFF -> stringResource(Res.string.timer_off)
                    SleepTimerOption.MIN_5 -> stringResource(Res.string.minutes_5)
                    SleepTimerOption.MIN_10 -> stringResource(Res.string.minutes_10)
                    SleepTimerOption.MIN_15 -> stringResource(Res.string.minutes_15)
                    SleepTimerOption.MIN_30 -> stringResource(Res.string.minutes_30)
                    SleepTimerOption.MIN_45 -> stringResource(Res.string.minutes_45)
                    SleepTimerOption.MIN_60 -> stringResource(Res.string.minutes_60)
                    SleepTimerOption.END_OF_SURAH -> stringResource(Res.string.end_of_surah)
                }

                BottomSheetItem(
                    isSelected = selectedOption == option,
                    text = text,
                    onClick = { selectedOption = option },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                text = stringResource(Res.string.confirm),
                onClick = {
                    onOptionSelected(selectedOption)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
