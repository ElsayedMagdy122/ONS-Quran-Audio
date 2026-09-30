package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_more_horizantal

@Composable
fun TrackItem(
    title: String,
    subtitle: String,
    duration: String,
    trackNumber: String,
    albumName: String? = null,
    onClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "track_item_scale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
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
                Text(
                    text = trackNumber,
                    style = Theme.textStyle.label.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant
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
            val fullSubtitle = subtitle.takeIf { it.isNotEmpty() } ?: albumName ?: ""
            Text(
                text = fullSubtitle,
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

        Icon(
            painter = painterResource(Res.drawable.ic_more_horizantal),
            contentDescription = "More",
            tint = Theme.color.surfaces.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .noRippleClickable(onMoreClick)
        )
    }
}

@Preview
@Composable
private fun TrackItemPreview() {
    UNSTheme {
        TrackItem(
            title = "Surah Al-Baqarah",
            trackNumber = "2",
            subtitle = "Mishary Al-Afasy",
            albumName = "Complete Mushaf",
            duration = "20:00"
        )
    }
}
