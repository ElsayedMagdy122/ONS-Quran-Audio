package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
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
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = Theme.textStyle.headline.largeBold16,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        if (trailingText != null || trailingIcon != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(
                        enabled = onTrailingClick != null,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTrailingClick?.invoke() }
                    .padding(start = 12.dp)
            ) {
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = Theme.textStyle.label.mediumMedium12,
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
