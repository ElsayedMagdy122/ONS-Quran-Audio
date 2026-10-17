package dev.sayed.uns.presentation.screens.album_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_more_horizantal
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.recitation_murattal
import uns.presentation.generated.resources.recitation_mujawwad
import uns.presentation.generated.resources.album_label
import uns.presentation.generated.resources.download_album
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.surahs_label

@Composable
fun AlbumHeaderSection(
    imageUrl: String,
    title: String,
    reciterName: String,
    riwayaName: String,
    surahsCount: Int,
    recitationType: String,
    isPlaying: Boolean = false,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onDownloadAlbumClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top Info Row (Cover Image + Details)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Cover Image
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
            ) {
                Image(
                    model = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Category / Subtitle
                val albumLabel = stringResource(Res.string.album_label)
                val surahsLabel = stringResource(Res.string.surahs_label)
                val translatedRecitationType = when (recitationType.lowercase()) {
                    "murattal", "مرتل" -> stringResource(Res.string.recitation_murattal)
                    "mujawwad", "مجود" -> stringResource(Res.string.recitation_mujawwad)
                    else -> recitationType.ifEmpty { stringResource(Res.string.recitation_murattal) }
                }
                val categoryText = "$albumLabel • $surahsCount $surahsLabel • $translatedRecitationType"
                Text(
                    text = categoryText,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Album Title
                Text(
                    text = title,
                    style = Theme.textStyle.display.largeBold20,
                    color = Theme.color.surfaces.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Riwaya / Reciter Name
                Text(
                    text = riwayaName.ifEmpty { reciterName },
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Action Icons Row (+, ↓, ...)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_more_horizantal),
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Play & Shuffle Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Play Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Theme.color.brand.primary)
                    .clickable(onClick = onPlayAllClick),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(if (isPlaying) Res.drawable.ic_pause_24 else Res.drawable.ic_play_24),
                        contentDescription = "Play",
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                        style = Theme.textStyle.title.largeBold14,
                        color = Theme.color.brand.onPrimary
                    )
                }
            }

            // Shuffle Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Theme.color.surfaces.onSurface.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurface.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable(onClick = onShuffleClick),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_shuffle_24),
                        contentDescription = "Shuffle",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "خلط",
                        style = Theme.textStyle.title.largeBold14,
                        color = Theme.color.surfaces.onSurface
                    )
                }
            }

            // Download Album Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Theme.color.surfaces.onSurface.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurface.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable(onClick = onDownloadAlbumClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_download_24),
                    contentDescription = stringResource(Res.string.download_album),
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun AlbumHeaderSectionPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        AlbumHeaderSection(
            imageUrl = "",
            title = "المصحف المرتل",
            reciterName = "الشيخ محمود خليل الحصري",
            riwayaName = "حفص عن عاصم",
            surahsCount = 114,
            recitationType = "مرتل",
            onPlayAllClick = {},
            onShuffleClick = {}
        )
    }
}
