package dev.sayed.uns.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sayed.uns.designsystem.components.CircularProgressIndicator

@Composable
fun LoadingContainer(
    modifier: Modifier = Modifier
) {
    CircularProgressIndicator(modifier = modifier)
}
