package dev.sayed.uns.presentation.screens.album_detail.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.home.components.ReciterCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.download_album
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.recitation_mujawwad
import uns.presentation.generated.resources.recitation_murattal
import uns.presentation.generated.resources.surahs_label
import uns.presentation.generated.resources.uns_app_icon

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
    reciters: List<HeaderReciter> = emptyList(),
    isPlaying: Boolean = false,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onDownloadAlbumClick: () -> Unit = {},
    onReciterClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large Cover Image (Centered)
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Theme.color.surfaces.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                model = imageUrl.takeIf { it.isNotBlank() },
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp)),
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title (Below Image)
        Text(
            text = title,
            style = Theme.textStyle.display.largeBold20,
            color = Theme.color.surfaces.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Description / Subtitle (max 3 lines)
        if (description.isNotBlank()) {
            Text(
                text = description,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Badges Row (Recitation Type + Surah Count)
        val surahsLabel = stringResource(Res.string.surahs_label)
        val translatedRecitationType = when (recitationType.lowercase()) {
            "murattal", "مرتل" -> stringResource(Res.string.recitation_murattal)
            "mujawwad", "مجود" -> stringResource(Res.string.recitation_mujawwad)
            else -> recitationType.ifEmpty { stringResource(Res.string.recitation_murattal) }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = translatedRecitationType,
                    style = Theme.textStyle.label.mediumMedium12,
                    color = Theme.color.brand.primary
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Theme.color.surfaces.onSurface.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$surahsCount $surahsLabel",
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action Buttons Row (Shuffle + Center Play Button + Download)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Theme.color.surfaces.surfaceContainer)
                    .clickable(onClick = onShuffleClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_shuffle_24),
                    contentDescription = "خلط",
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Prominent Center Play / Pause Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary)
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

            // Download Button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Theme.color.surfaces.surfaceContainer)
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

        // Reciters Section ("قراء القائمة" / Playlist Reciters) if available
        if (reciters.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "قراء القائمة",
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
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
