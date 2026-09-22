package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Row
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_quran_24

@Composable
fun AlbumPosterCard(
    imageUrl: String,
    title: String,
    recitationType: String = "مرتل",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 124.dp
) {
    Column(
        modifier = modifier
            .width(cardWidth)
            .noRippleClickable { onClick() }
    ) {
        // Poster Image Container
        Box(
            modifier = Modifier
                .width(cardWidth)
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Image(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
            )

            if (recitationType.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Theme.color.surfaces.surfaceContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(14.dp),
                        painter = painterResource(Res.drawable.ic_quran_24),
                        tint = Theme.color.warning.warning
                    )
                    Text(
                        text = recitationType,
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.warning.onWarning
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Title below poster
        Text(
            text = title,
            style = Theme.textStyle.title.mediumMedium14,
            color = Theme.color.surfaces.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun AlbumPosterCardPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        AlbumPosterCard(
            imageUrl = "",
            title = "المصحف المرتل",
            recitationType = "مرتل",
            onClick = {}
        )
    }
}
