package dev.sayed.uns.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.ic_fire


@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    titleIcon: DrawableResource? = null,
    titleColor:Color=Theme.color.surfaces.onSurface,
    titleIconTint: Color = Theme.color.surfaces.onSurface,
    trailingText: String? = null,
    trailingIcon: DrawableResource? = null,
    trailingIconTint: Color = Theme.color.surfaces.onSurfaceVariant,
    onTrailingClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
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
                        modifier = Modifier.padding(start = 4.dp),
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
fun SectionTitlePreview() {
    UNSTheme(isDarkTheme = true) {
        val recommendedColors = listOf(
            "Brand Primary" to Theme.color.brand.primary,
            "On Surface" to Theme.color.surfaces.onSurface,
            "On Surface Variant" to Theme.color.surfaces.onSurfaceVariant,
            "System Error (Fire)" to Theme.color.system.error,
            "System Warning (Hot)" to Theme.color.system.warning,
            "Outline (Muted)" to Theme.color.surfaces.outline
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Theme.color.surfaces.surface)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            recommendedColors.forEach { (label, color) ->
                Column {
                    Text(
                        text = "Option: $label",
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    SectionTitle(
                        title = "Featured Section",
                        titleIcon = Res.drawable.ic_fire,
                        titleIconTint = color,
                        trailingText = "see all",
                        trailingIcon = Res.drawable.ic_arrow,
                        onTrailingClick = {}
                    )
                }
            }
        }
    }
}
