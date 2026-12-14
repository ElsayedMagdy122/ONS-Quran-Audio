package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.utils.getSurahImageResource
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.components.DownloadActionButton
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_more_horizantal

@Composable
fun TrackItem(
    title: String,
    duration: String,
    surahNumber: Int = 1,
    trackNumber: String = "",
    subtitle: String = "",
    albumName: String? = null,
    showReciterName: Boolean = false,
    onClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    downloadStatus: DownloadStatus? = null,
    downloadProgress: Int? = null,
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

    val validSurahNumber = surahNumber.takeIf { it in 1..114 }
        ?: trackNumber.toIntOrNull()
        ?: 1

    val displayTitle = if (title.isBlank() || title.toIntOrNull() != null) {
        dev.sayed.uns.presentation.utils.getSurahArabicName(validSurahNumber)
    } else {
        title
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Theme.color.surfaces.surfaceContainer)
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
                    if (isPlaying) Theme.color.brand.primary.copy(alpha = 0.15f)
                    else Theme.color.surfaces.surfaceVariant.copy(alpha = 0.3f)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                AudioWaveIndicator(modifier = Modifier.size(16.dp))
            } else {
                val surahDrawable = getSurahImageResource(validSurahNumber)
                Icon(
                    painter = painterResource(surahDrawable),
                    contentDescription = null,
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = displayTitle,
                style = Theme.textStyle.title.mediumMedium14,
                color = if (isPlaying) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val displaySubtitle = if (showReciterName && subtitle.isNotBlank()) subtitle else duration
            Text(
                text = displaySubtitle,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Action Icons: Download + More
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DownloadActionButton(
                status = downloadStatus,
                progressPercent = downloadProgress,
                onDownloadClick = onDownloadClick
            )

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
}

@Preview
@Composable
private fun TrackItemPreview() {
    UNSTheme {
        TrackItem(
            title = "الفاتحة",
            surahNumber = 1,
            duration = "0:51",
            subtitle = "محمود الحصري"
        )
    }
}
