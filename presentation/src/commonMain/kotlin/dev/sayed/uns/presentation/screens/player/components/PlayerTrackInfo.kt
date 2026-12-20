package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun PlayerTrackInfo(
    title: String,
    artist: String,
    imageUrl: String,
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    val titleColor = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface
    val artistColor = if (hasCustomBackground) Color.White.copy(alpha = 0.8f) else Theme.color.surfaces.onSurfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (isRtl) {
            // RTL (Arabic): Reciter avatar on right, Text aligned right
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = title,
                    style = Theme.textStyle.headline.largeBold18,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = artist,
                    style = Theme.textStyle.body.smallRegular16,
                    color = artistColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Image(
                model = imageUrl.takeIf { it.isNotEmpty() },
                contentDescription = artist,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Theme.color.surfaces.surfaceVariant),
                placeholder = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon)
            )
        } else {
            // LTR (English): Reciter avatar on left, Text aligned left
            Image(
                model = imageUrl.takeIf { it.isNotEmpty() },
                contentDescription = artist,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Theme.color.surfaces.surfaceVariant),
                placeholder = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    style = Theme.textStyle.headline.largeBold18,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = artist,
                    style = Theme.textStyle.body.smallRegular16,
                    color = artistColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview
@Composable
private fun PlayerTrackInfoPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTrackInfo(
            title = "سورة الفاتحة",
            artist = "ياسر الدوسري",
            imageUrl = ""
        )
    }
}
