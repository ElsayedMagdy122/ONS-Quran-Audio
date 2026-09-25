package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    titleIcon: DrawableResource? = null,
    titleColor: Color = Theme.color.surfaces.onSurface,
    titleIconTint: Color = Theme.color.surfaces.onSurface,
    trailingText: String? = null,
    trailingIcon: DrawableResource? = null,
    trailingIconTint: Color = Theme.color.surfaces.onSurfaceVariant,
    onTrailingClick: (() -> Unit)? = null
) {
    val layoutDirection = LocalLayoutDirection.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = Theme.textStyle.title.mediumMedium16,
                color = titleColor
            )
            if (titleIcon != null) {
                Icon(
                    modifier = Modifier.padding(start = 8.dp),
                    painter = painterResource(titleIcon),
                    contentDescription = null,
                    tint = titleIconTint
                )
            }
        }

        if (trailingText != null || trailingIcon != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(
                        enabled = onTrailingClick != null,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTrailingClick?.invoke() }
            ) {
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = Theme.textStyle.label.smallRegular14,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                }
                if (trailingIcon != null) {
                    Icon(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .graphicsLayer {
                                if (layoutDirection == LayoutDirection.Rtl) {
                                    scaleX = -1f
                                }
                            },
                        painter = painterResource(trailingIcon),
                        contentDescription = null,
                        tint = trailingIconTint
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SectionTitlePreview() {
    UNSTheme {
        SectionTitle(
            title = "Section Title",
            trailingText = "See all"
        )
    }
}
