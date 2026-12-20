package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun PlayerArtworkSection(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    Image(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp)),
        model = imageUrl.takeIf { it.isNotEmpty() },
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = painterResource(Res.drawable.uns_app_icon),
        fallback = painterResource(Res.drawable.uns_app_icon),
        error = painterResource(Res.drawable.uns_app_icon)
    )
}

@Preview
@Composable
private fun PlayerArtworkSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerArtworkSection(imageUrl = "")
    }
}
