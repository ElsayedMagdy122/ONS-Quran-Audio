package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.AppLanguage
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun LanguageSelectionBottomSheet(
    currentLanguage: AppLanguage,
    isBottomSheetOpen: Boolean,
    onConfirmClicked: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val languages = AppLanguage.entries
    var selectedLanguage by remember(currentLanguage) { mutableStateOf(currentLanguage) }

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
                text = stringResource(Res.string.choose_language),
                style = Theme.textStyle.body.mediumMedium14,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
            )

            languages.forEach { language ->
                val langName = when (language) {
                    AppLanguage.ARABIC -> "العربية"
                    AppLanguage.ENGLISH -> "English"
                }
                BottomSheetItem(
                    isSelected = selectedLanguage == language,
                    text = langName,
                    onClick = { selectedLanguage = language },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                text = stringResource(Res.string.confirm),
                onClick = { onConfirmClicked(selectedLanguage) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
