package dev.sayed.uns.presentation.screens.album_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.shimmer
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.home.components.ReciterCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.a11y_download
import uns.presentation.generated.resources.action_shuffle
import uns.presentation.generated.resources.download_album
import uns.presentation.generated.resources.downloading_progress
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.playlist_reciters
import uns.presentation.generated.resources.recitation_mujawwad
import uns.presentation.generated.resources.recitation_murattal
import uns.presentation.generated.resources.surahs_label

data class HeaderReciter(
    val id: String,
    val name: String,
    val imageUrl: String
)

@Composable
fun AlbumHeaderSection(
    imageUrl: String,
    title: String,
    description: String,
    surahsCount: Int,
    recitationType: String,
    riwayaName: String = "",
    reciters: List<HeaderReciter> = emptyList(),
    isPlaying: Boolean = false,
    onBackClick: () -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onDownloadAlbumClick: () -> Unit = {},
    onReciterClick: (String) -> Unit = {},
    isSubscribed: Boolean = true,
    isDownloading: Boolean = false,
    modifier: Modifier = Modifier,
    headerHeight: Dp = 260.dp
) {
    val backgroundColor = Theme.color.surfaces.surface

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Immersive Header Background with Blurred Image & Back Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
        ) {
            Image(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = 24.dp)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    backgroundColor
                                )
                            )
                        )
                    },
                contentScale = ContentScale.Crop
            )

            AppBar(
                onBackClick = onBackClick,
                contentColor = Theme.color.surfaces.onSurface,
                modifier = Modifier.align(Alignment.TopStart)
            )
        }

        // 2. Content below header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Title (Name)
            Text(
                text = title,
                style = Theme.textStyle.display.largeBold20,
                color = Theme.color.surfaces.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Badges / Chips Row & Subtitle Translations
            val surahsLabel = stringResource(Res.string.surahs_label)
            val translatedRecitationType = when (recitationType.lowercase()) {
                "murattal", "مرتل" -> stringResource(Res.string.recitation_murattal)
                "mujawwad", "مجود" -> stringResource(Res.string.recitation_mujawwad)
                else -> recitationType
            }

            // Subtitle / Categories (Show Riwaya if available, otherwise translated recitation type)
            val subText = if (riwayaName.isNotBlank()) riwayaName else translatedRecitationType
            if (subText.isNotBlank()) {
                Text(
                    text = subText,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOfNotNull(
                    "$surahsCount $surahsLabel",
                    translatedRecitationType.takeIf { it.isNotBlank() && it != subText },
                    riwayaName.takeIf { it.isNotBlank() && it != subText }
                ).distinct()

                chips.forEach { chipText ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Theme.color.surfaces.surfaceContainer)
                            .border(
                                width = 1.dp,
                                color = Theme.color.surfaces.onSurface.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chipText,
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3 Action Buttons Row (Shuffle + Center Play Button + Download)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle Button (Icon 24x24 + Label)
                Column(
                    modifier = Modifier
                        .clickable(onClick = onShuffleClick)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_shuffle_24),
                        contentDescription = stringResource(Res.string.action_shuffle),
                        tint = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.action_shuffle),
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                }

                // Prominent Center Play / Pause Button with Primary Gradient
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(Theme.color.gradients.primary)
                        )
                        .clickable(onClick = onPlayAllClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(if (isPlaying) Res.drawable.ic_pause_24 else Res.drawable.ic_play_24),
                        contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل الكل",
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Download Button (Icon 24x24 + Label) with notification-style badge lock icon
                Column(
                    modifier = Modifier
                        .clickable(onClick = onDownloadAlbumClick)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_download_24),
                            contentDescription = stringResource(Res.string.download_album),
                            tint = if (isDownloading) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant,
                            modifier = Modifier
                                .size(24.dp)
                                .then(if (isDownloading) Modifier.shimmer(visible = true, shape = CircleShape) else Modifier)
                        )

                        if (!isSubscribed && !isDownloading) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 5.dp, y = (-3).dp)
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(Theme.color.brand.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_lock),
                                    contentDescription = "Locked",
                                    tint = Theme.color.brand.onPrimary,
                                    modifier = Modifier.size(8.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isDownloading) stringResource(Res.string.downloading_progress) else stringResource(Res.string.a11y_download),
                        style = Theme.textStyle.label.smallRegular12,
                        color = if (isDownloading) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant
                    )
                }
            }

            // Description (الوصف) positioned BELOW the 3 action buttons
            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = description,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.9f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Reciters Section ("قراء القائمة" / Playlist Reciters) if available
            if (reciters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(Res.string.playlist_reciters),
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(reciters, key = { it.id }) { reciter ->
                            ReciterCard(
                                reciterName = reciter.name,
                                reciterImageUrl = reciter.imageUrl,
                                onClick = { onReciterClick(reciter.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
