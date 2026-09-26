package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow_left_24
import uns.presentation.generated.resources.ic_more_horizantal

@Composable
fun PlayerTopBar(
    title: String,
    swipeFraction: Float,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppBar(
        modifier = modifier,
        onBackClick = onBackClick,
        backIcon = Res.drawable.ic_arrow_left_24,
        titleContent = {
            Text(
                text = title,
                style = Theme.textStyle.title.largeBold16,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.graphicsLayer(
                    alpha = (swipeFraction * 2f - 1f).coerceIn(0f, 1f),
                    translationY = (1f - swipeFraction) * 20f
                )
            )
        },
        actions = {
            Icon(
                painter = painterResource(Res.drawable.ic_more_horizantal),
                contentDescription = "More",
                tint = Theme.color.surfaces.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    )
}

@Preview
@Composable
private fun PlayerTopBarPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTopBar(
            title = "سورة الفاتحة",
            swipeFraction = 1f,
            onBackClick = {}
        )
    }
}
