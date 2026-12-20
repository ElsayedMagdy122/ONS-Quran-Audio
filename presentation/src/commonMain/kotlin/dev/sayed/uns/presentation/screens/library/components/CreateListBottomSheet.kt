package dev.sayed.uns.presentation.screens.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun CreateListBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    listName: String,
    onValueChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.create_new_list),
    description: String = stringResource(Res.string.create_list_desc)
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = Theme.textStyle.headline.mediumMedium18,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = description,
                style = Theme.textStyle.body.mediumMedium14,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            InputField(
                value = listName,
                onValueChange = onValueChange,
                placeholder = stringResource(Res.string.list_name_placeholder),
                leadingIcon = Res.drawable.ic_playlist_24,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.create),
                onClick = onSubmitClick
            )
        }
    }
}
