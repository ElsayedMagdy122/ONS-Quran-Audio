package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme

@Composable
fun SettingsItem(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    trailingIcon: Painter? = null,
    onClick: () -> Unit
) {
    val layoutDirections = LocalLayoutDirection.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier
                .padding(end = 12.dp)
                .size(24.dp),
            tint = Theme.color.surfaces.onSurface
        )
        Text(
            text = title,
            style = Theme.textStyle.title.mediumMedium16,
            color = Theme.color.surfaces.onSurface
        )
        Spacer(Modifier.weight(1f))
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = Theme.textStyle.label.smallRegular14,
                color = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier.padding(end = if (trailingIcon == null) 0.dp else 4.dp)
            )
        }
        if (trailingIcon != null) {
            Icon(
                painter = trailingIcon,
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        if (layoutDirections == LayoutDirection.Rtl) {
                            scaleX = -1f
                        }
                    },
                tint = Theme.color.surfaces.onSurfaceVariant
            )
        }
    }
}
