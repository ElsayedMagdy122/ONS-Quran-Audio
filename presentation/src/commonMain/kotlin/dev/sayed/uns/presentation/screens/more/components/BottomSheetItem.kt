package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_check_circle


@Composable
fun BottomSheetItem(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    text: String,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) {
        Brush.linearGradient(
            listOf(
                Color(0xFFEBE6FE),
                Color(0xFF724CF8)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.Transparent,
                Color.Transparent
            )
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                brush = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .background(Theme.color.surfaces.surfaceContainer)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(24.dp),
                tint = Theme.color.surfaces.onSurface
            )
        }

        Text(
            text = text,
            style = Theme.textStyle.title.mediumMedium14,
            color = Theme.color.surfaces.onSurface
        )
        Spacer(Modifier.weight(1f))
        if (isSelected) {
            Icon(
                painter = painterResource(Res.drawable.ic_check_circle),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Theme.color.brand.primary
            )
        }
    }
}
