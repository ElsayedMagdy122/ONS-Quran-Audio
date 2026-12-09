package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_history_24
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.profile_image
import uns.presentation.generated.resources.uns_app_icon
import uns.presentation.generated.resources.welcome_greeting
import uns.presentation.generated.resources.welcome_guest_greeting
import uns.presentation.generated.resources.welcome_user_greeting

@Composable
fun HomeHeader(
    isUserLoggedIn: Boolean = false,
    userName: String? = null,
    userProfileImage: String? = null,
    unreadNotificationsCount: Int = 0,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onStatsClick: () -> Unit = {}
) {
    val welcomeText = stringResource(Res.string.welcome_greeting)
    val titleText = if (isUserLoggedIn && !userName.isNullOrBlank()) {
        stringResource(Res.string.welcome_user_greeting, userName)
    } else {
        stringResource(Res.string.welcome_guest_greeting)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onProfileClick)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isUserLoggedIn && !userProfileImage.isNullOrBlank()) {
                    Image(
                        model = userProfileImage,
                        contentDescription = stringResource(Res.string.profile_image),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(Res.drawable.uns_app_icon),
                        error = painterResource(Res.drawable.uns_app_icon)
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.uns_app_icon),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = welcomeText,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
                Text(
                    text = titleText,
                    style = Theme.textStyle.display.largeBold18,
                    color = Theme.color.surfaces.onSurface
                )
            }
        }

        // Top Action Icons: Statistics & Notifications
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Statistics Icon Button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onStatsClick),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    painter = painterResource(Res.drawable.ic_history_24),
                    contentDescription = "Statistics",
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Notifications Icon Button with Solid High-Contrast Badge
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onNotificationsClick),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    painter = painterResource(Res.drawable.ic_notifications),
                    contentDescription = "Notifications",
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(22.dp)
                )

                if (unreadNotificationsCount > 0) {
                    val badgeText = if (unreadNotificationsCount > 15) "+15" else unreadNotificationsCount.toString()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935)) // Solid high-contrast red
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeText,
                            style = Theme.textStyle.label.smallRegular12.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeHeaderPreview() {
    UNSTheme {
        HomeHeader(
            isUserLoggedIn = true,
            userName = "محمد أحمد",
            userProfileImage = null,
            unreadNotificationsCount = 18
        )
    }
}
