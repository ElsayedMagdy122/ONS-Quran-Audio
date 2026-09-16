package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_play

@Composable
fun TrackItem(
    title: String,
    subtitle: String,
    duration: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (isPlaying) Theme.color.brand.primary.copy(alpha = 0.1f)
                    else Theme.color.surfaces.surfaceVariant.copy(alpha = 0.2f)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                AudioWaveIndicator(modifier = Modifier.size(16.dp))
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_play),
                    contentDescription = "Play",
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = Theme.textStyle.title.mediumMedium14,
                color = if (isPlaying) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = duration,
            style = Theme.textStyle.label.smallRegular12,
            color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        var isFavourite by remember { mutableStateOf(false) }
        Icon(
            painter = painterResource(if (isFavourite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
            contentDescription = "Favorite",
            tint = if (isFavourite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .clickable { isFavourite = !isFavourite }
        )
    }
}

@Preview
@Composable
private fun TrackItemPreview() {
    UNSTheme {
        TrackItem(
            title = "1. Surah Al-Baqarah",
            subtitle = "Mishary Al-Afasy",
            duration = "20:00"
        )
    }
}
