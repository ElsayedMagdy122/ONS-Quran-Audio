package dev.sayed.uns.presentation.screens.album_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import uns.presentation.generated.resources.download_album
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_more_horizantal
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_share_24
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.recitation_mujawwad
import uns.presentation.generated.resources.recitation_murattal
import uns.presentation.generated.resources.surahs_label
import uns.presentation.generated.resources.uns_app_icon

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
                    .size(136.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
            ) {
                Image(
                    model = imageUrl.takeIf { it.isNotBlank() },
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp)),
                    placeholder = painterResource(Res.drawable.uns_app_icon),
                    error = painterResource(Res.drawable.uns_app_icon),
                    fallback = painterResource(Res.drawable.uns_app_icon)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Category & Meta Badges Row
                val surahsLabel = stringResource(Res.string.surahs_label)
                val translatedRecitationType = when (recitationType.lowercase()) {
                    "murattal", "مرتل" -> stringResource(Res.string.recitation_murattal)
                    "mujawwad", "مجود" -> stringResource(Res.string.recitation_mujawwad)
                    else -> recitationType.ifEmpty { stringResource(Res.string.recitation_murattal) }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Recitation Type Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = translatedRecitationType,
                            style = Theme.textStyle.label.mediumMedium12,
                            color = Theme.color.brand.primary
                        )
                    }

                    // Surahs Count Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Theme.color.surfaces.onSurface.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$surahsCount $surahsLabel",
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Album Title
                Text(
                    text = title,
                    style = Theme.textStyle.display.largeBold20,
                    color = Theme.color.surfaces.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Reciter & Riwaya Name
                val displaySub = if (reciterName.isNotBlank() && riwayaName.isNotBlank() && reciterName != riwayaName) {
                    "$reciterName • $riwayaName"
                } else {
                    riwayaName.ifEmpty { reciterName }
                }

                Text(
                    text = displaySub,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Actions (Share, More)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_share_24),
                        contentDescription = "Share",
                        tint = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { }
                    )

                    Icon(
                        painter = painterResource(Res.drawable.ic_more_horizantal),
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { }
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
            // Play / Pause Button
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

