package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_eye_not_visible
import uns.presentation.generated.resources.ic_eye_visible
import uns.presentation.generated.resources.ic_image
import uns.presentation.generated.resources.ic_playlist_24
import uns.presentation.generated.resources.ic_sleep_timer
import uns.presentation.generated.resources.ic_sound

@Composable
fun PlayerSecondaryControlsRow(
    onQueueClick: () -> Unit,
    onToggleTextsClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
    onBackgroundThemeClick: () -> Unit,
    onWallpaperClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false,
    isTextsVisible: Boolean = true
) {
    val contentColor = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. السور (Queue)
        ToolBarItem(
            icon = Res.drawable.ic_playlist_24,
            label = "السور",
            onClick = onQueueClick,
            color = contentColor
        )

        // 2. النصوص (Texts Visibility)
        ToolBarItem(
            icon = if (isTextsVisible) Res.drawable.ic_eye_visible else Res.drawable.ic_eye_not_visible,
            label = "النصوص",
            onClick = onToggleTextsClick,
            color = contentColor
        )

        // 3. مؤقت النوم (Sleep Timer)
        ToolBarItem(
            icon = Res.drawable.ic_sleep_timer,
            label = "مؤقت النوم",
            onClick = onSleepTimerClick,
            color = contentColor
        )

        // 4. الأجواء (Background Sounds)
        ToolBarItem(
            icon = Res.drawable.ic_sound,
            label = "الأجواء",
            onClick = onBackgroundThemeClick,
            color = contentColor
        )

        // 5. الخلفية (Wallpaper / Background)
        ToolBarItem(
            icon = Res.drawable.ic_image,
            label = "الخلفية",
            onClick = onWallpaperClick,
            color = contentColor
        )
    }
}

@Composable
private fun ToolBarItem(
    icon: org.jetbrains.compose.resources.DrawableResource,
    label: String,
    onClick: () -> Unit,
    color: Color = Theme.color.surfaces.onSurface
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = Theme.textStyle.label.smallRegular12,
            color = color
        )
    }
}
