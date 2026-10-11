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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun QuranAlbumCard(
    albumTitle: String,
    reciterName: String,
    imageUrl: String,
    riwayaName: String,
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 124.dp,
    imageHeight: Dp = 160.dp,
    onClick: () -> Unit = {}
) {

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
            Image(
                model = imageUrl.takeIf { it.isNotBlank() },
                contentDescription = albumTitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )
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
            text = riwayaName,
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
                onClick = {}
            )
        }
    }
}
