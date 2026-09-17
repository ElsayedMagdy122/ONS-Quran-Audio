package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_play

@Composable
fun PlayButton(
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    backgroundColor: Color = Color.Transparent,
    iconColor: Color = Theme.color.brand.onPrimary,
    iconSize: Dp = 14.dp,
    isDropShadowEnabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (isDropShadowEnabled) {
                    Modifier.dropShadow(
                        shape = CircleShape,
                        color = Color(0x61FFFFFF),
                        blur = 28.dp,
                        spread = 2.dp,
                        alpha = 0.80f,
                        offsetX = 0.dp,
                        offsetY = 0.dp
                    )
                } else {
                    Modifier
                }
            )
            .background(backgroundColor)
            .clickable(
                onClick = onPlayClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_play),
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview
@Composable
private fun PlayButtonPreview() {
    UNSTheme {
        PlayButton(onPlayClick = {})
    }
}
