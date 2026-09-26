package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.modifiers.smartBlur
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun PlayerBackgroundSection(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            model = imageUrl.takeIf { it.isNotEmpty() },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .smartBlur(80.dp),
            placeholder = painterResource(Res.drawable.uns_app_icon),
            fallback = painterResource(Res.drawable.uns_app_icon),
            error = painterResource(Res.drawable.uns_app_icon)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Theme.color.surfaces.surface.copy(alpha = 0.5f),
                            Theme.color.surfaces.surface.copy(alpha = 0.85f),
                            Theme.color.surfaces.surface
                        )
                    )
                )
        )
    }
}

@Preview
@Composable
private fun PlayerBackgroundSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerBackgroundSection(imageUrl = "")
    }
}
