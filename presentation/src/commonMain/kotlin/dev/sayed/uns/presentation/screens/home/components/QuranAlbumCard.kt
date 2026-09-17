package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

@Composable
fun QuranAlbumCard(
    albumTitle: String,
    reciterName: String,
    imageUrl: String,
    riwayaName: String,
    recitationType: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    println("QuranAlbumCard  ${recitationType}")
    println("QuranAlbumCard  ${riwayaName}")
    Column(
        modifier = modifier
            .width(140.dp)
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
                .padding(bottom = 8.dp)
        ) {
            Image(
                model = imageUrl,
                contentDescription = albumTitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(32.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = reciterName,
            style = Theme.textStyle.title.largeBold16,
            color = Theme.color.surfaces.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Text(
            text = "$recitationType - $riwayaName",
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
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
                recitationType = "مرتل",
                onClick = {}
            )
        }
    }
}
