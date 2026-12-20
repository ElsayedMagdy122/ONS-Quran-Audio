package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.new_badge
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun ReciterCard(
    reciterImageUrl: String,
    reciterName: String,
    modifier: Modifier = Modifier,
    isNew: Boolean = false,
    newBadgeText: String = "",
    onClick: () -> Unit = {}
) {
    val resolvedBadgeText = newBadgeText.ifBlank { stringResource(Res.string.new_badge) }

    Column(
        modifier = modifier
            .width(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(84.dp)) {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                model = reciterImageUrl.takeIf { it.isNotBlank() },
                contentDescription = reciterName,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )

            if (isNew) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Theme.color.system.success)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = resolvedBadgeText,
                        style = Theme.textStyle.body.smallRegular10.copy(fontSize = 9.sp),
                        color = Theme.color.system.onSuccess
                    )
                }
            }
        }

        Text(
            modifier = Modifier.padding(top = 8.dp),
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurface,
            text = reciterName,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun ReciterCardPreview() {
    UNSTheme {
        ReciterCard(
            reciterName = "مشاري العفاسي",
            reciterImageUrl = "",
            isNew = true
        )
    }
}
