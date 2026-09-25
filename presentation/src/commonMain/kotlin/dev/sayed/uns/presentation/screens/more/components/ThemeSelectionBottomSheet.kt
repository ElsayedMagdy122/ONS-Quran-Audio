package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun ThemeSelectionBottomSheet(
    theme: AppTheme,
    isThemeBottomSheetOpen: Boolean,
    onConfirmClicked: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTheme by remember(theme) { mutableStateOf(theme) }

    if (isThemeBottomSheetOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Theme.color.surfaces.surface)
                    .padding(24.dp)
                    .clickable(enabled = false) {}
            ) {
                Text(
                    text = stringResource(Res.string.choose_theme),
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth()
                )
                BottomSheetItem(
                    isSelected = selectedTheme == AppTheme.DARK,
                    icon = painterResource(Res.drawable.ic_night_mode_24),
                    text = stringResource(Res.string.dark_mode),
                    onClick = { selectedTheme = AppTheme.DARK },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                BottomSheetItem(
                    isSelected = selectedTheme == AppTheme.LIGHT,
                    icon = painterResource(Res.drawable.ic_light_mode_24),
                    text = stringResource(Res.string.light_mode),
                    onClick = { selectedTheme = AppTheme.LIGHT },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                BottomSheetItem(
                    isSelected = selectedTheme == AppTheme.SYSTEM,
                    icon = painterResource(Res.drawable.ic_theme_24),
                    text = stringResource(Res.string.system_mode),
                    onClick = { selectedTheme = AppTheme.SYSTEM },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    text = stringResource(Res.string.confirm),
                    onClick = { onConfirmClicked(selectedTheme) }
                )
            }
        }
    }
}
