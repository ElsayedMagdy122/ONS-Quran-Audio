package dev.sayed.uns.presentation.screens.more.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.edit_profile
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.ic_edit_24
import uns.presentation.generated.resources.ic_no_profile_img
import uns.presentation.generated.resources.premium_member_badge
import uns.presentation.generated.resources.profile_image

@Composable
fun MoreHeaderSection(
    name: String,
    username: String,
    profileImageUrl: String? = null,
    isSubscribed: Boolean = false,
    showEditBadge: Boolean = false,
    onEditClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ringBrush = if (isSubscribed) {
        Brush.linearGradient(Theme.color.gradients.primary)
    } else {
        Brush.linearGradient(
            listOf(
                Theme.color.surfaces.onSurfaceAt3,
                Theme.color.surfaces.onSurfaceAt3
            )
        )
    }

    Column(
        modifier = modifier.padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSubscribed) 2.5.dp else 1.dp,
                        brush = ringBrush,
                        shape = CircleShape
                    )
                    .padding(if (isSubscribed) 4.dp else 0.dp)
                    .clip(CircleShape)
                    .then(
                        if (onEditClick != null) Modifier.clickable(onClick = onEditClick)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!profileImageUrl.isNullOrBlank()) {
                    Image(
                        model = profileImageUrl,
                        contentDescription = stringResource(Res.string.profile_image),
                        modifier = Modifier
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
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (showEditBadge && onEditClick != null) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Theme.color.brand.primary)
                        .border(2.dp, Theme.color.surfaces.surface, CircleShape)
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_edit_24),
                        contentDescription = stringResource(Res.string.edit_profile),
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else if (isSubscribed) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(Theme.color.gradients.primary))
                        .border(2.dp, Theme.color.surfaces.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_crown_24),
                        contentDescription = stringResource(Res.string.premium_member_badge),
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = name.takeIf { it.isNotBlank() } ?: username,
            style = Theme.textStyle.headline.largeBold18,
            color = Theme.color.surfaces.onSurface,
            textAlign = TextAlign.Center
        )

        if (username.isNotBlank() && username != name) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = username,
                style = Theme.textStyle.label.smallRegular12,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (isSubscribed) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Theme.color.surfaces.onSurfaceAt5)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(Theme.color.gradients.logo),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_crown_24),
                    contentDescription = null,
                    tint = Theme.color.brand.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(Res.string.premium_member_badge),
                    style = Theme.textStyle.label.mediumMedium12,
                    color = Theme.color.brand.primary
                )
            }
        }
    }
}
