package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_no_profile_img
import uns.presentation.generated.resources.profile_image

@Composable
fun MoreHeaderSection(
    name: String,
    username: String,
    profileImageUrl: String? = null,
    isDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!profileImageUrl.isNullOrBlank()) {
        Image(
            model = profileImageUrl,
            contentDescription = stringResource(Res.string.profile_image),
            modifier = modifier
                .padding(bottom = 8.dp)
                .size(100.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.ic_no_profile_img),
            error = painterResource(Res.drawable.ic_no_profile_img)
        )
    } else {
        Image(
            painter = painterResource(Res.drawable.ic_no_profile_img),
            contentDescription = stringResource(Res.string.profile_image),
            modifier = modifier
                .padding(bottom = 8.dp)
                .size(100.dp)
                .clip(CircleShape)
        )
    }
    Text(
        text = name.takeIf { it.isNotBlank() } ?: username,
        style = Theme.textStyle.title.mediumMedium14,
        color = Theme.color.surfaces.onSurface,
        modifier = Modifier.padding(bottom = 24.dp)
    )
}
