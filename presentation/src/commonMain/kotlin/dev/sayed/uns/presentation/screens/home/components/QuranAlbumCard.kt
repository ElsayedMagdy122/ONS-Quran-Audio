package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.recitation_mujawwad
import uns.presentation.generated.resources.recitation_murattal
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun QuranAlbumCard(
    albumTitle: String,
    reciterName: String,
    imageUrl: String,
    riwayaName: String,
    recitationType: String = "",
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 124.dp,
    imageHeight: Dp = 150.dp,
    onClick: () -> Unit = {}
) {
    val primaryText = albumTitle.ifBlank { reciterName }
    val secondaryText = if (albumTitle.isNotBlank() && albumTitle != reciterName && reciterName.isNotBlank()) {
        if (riwayaName.isNotBlank()) "$reciterName • $riwayaName" else reciterName
    } else {
        riwayaName.ifEmpty { reciterName }
    }

    Column(
        modifier = modifier
            .let { m ->
                if (cardWidth != null) m.width(cardWidth) else m
            }
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                model = imageUrl.takeIf { it.isNotBlank() },
                contentDescription = primaryText,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )

            // Linear gradient overlay matching the Figma design (from 74% black to transparent)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.74f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Recitation Type text (e.g. "مجود" or "مرتل" translated according to current language)
            if (recitationType.isNotBlank()) {
                val translatedRecitationType = when (recitationType.lowercase()) {
                    "murattal", "مرتل" -> stringResource(Res.string.recitation_murattal)
                    "mujawwad", "مجود" -> stringResource(Res.string.recitation_mujawwad)
                    else -> recitationType
                }

                Text(
                    text = translatedRecitationType,
                    style = Theme.textStyle.body.smallRegular10,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = primaryText,
            style = Theme.textStyle.title.largeBold14,
            color = Theme.color.surfaces.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        if (secondaryText.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = secondaryText,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Preview
@Composable
private fun QuranAlbumCardPreview() {
    UNSTheme {
        Box(modifier = Modifier.padding(20.dp)) {
            QuranAlbumCard(
                albumTitle = "المصحف المرتل",
                reciterName = "مشاري راشد العفاسي",
                imageUrl = "",
                riwayaName = "حفص عن عاصم",
                onClick = {}
            )
        }
    }
}

