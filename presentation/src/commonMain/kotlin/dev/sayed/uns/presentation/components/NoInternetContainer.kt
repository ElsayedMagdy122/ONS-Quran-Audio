package dev.sayed.uns.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.img_no_internet_dark
import uns.presentation.generated.resources.img_no_internet_light
import uns.presentation.generated.resources.internet_not_available
import uns.presentation.generated.resources.internet_not_available_description
import uns.presentation.generated.resources.retry

@Composable
fun NoInternetContainer(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.internet_not_available),
    description: String = stringResource(Res.string.internet_not_available_description)
) {
    val isDark = Theme.isDark
    val illustration = if (isDark) {
        Res.drawable.img_no_internet_dark
    } else {
        Res.drawable.img_no_internet_light
    }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StateMessage(
                imageDrawable = illustration,
                title = title,
                description = description,
                width = 220.dp,
                height = 180.dp
            )
            Button(
                text = stringResource(Res.string.retry),
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
