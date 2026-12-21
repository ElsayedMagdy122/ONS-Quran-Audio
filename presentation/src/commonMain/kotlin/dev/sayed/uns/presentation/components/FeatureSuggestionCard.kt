package dev.sayed.uns.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.subscribe_now
import uns.presentation.generated.resources.suggestion_ambient_desc
import uns.presentation.generated.resources.suggestion_ambient_title
import uns.presentation.generated.resources.suggestion_downloads_desc
import uns.presentation.generated.resources.suggestion_downloads_title
import uns.presentation.generated.resources.suggestion_insights_desc
import uns.presentation.generated.resources.suggestion_insights_title
import uns.presentation.generated.resources.suggestion_playlists_desc
import uns.presentation.generated.resources.suggestion_playlists_title
import uns.presentation.generated.resources.suggestion_wallpapers_desc
import uns.presentation.generated.resources.suggestion_wallpapers_title

enum class FeatureSuggestionType {
    WALLPAPERS,
    OFFLINE_DOWNLOADS,
    INSIGHTS,
    AMBIENT_SOUNDS,
    CUSTOM_PLAYLISTS
}

data class FeatureSuggestionSpec(
    val type: FeatureSuggestionType,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val paywallReason: SubscriptionPaywallReason
)

fun getFeatureSuggestionSpec(type: FeatureSuggestionType): FeatureSuggestionSpec {
    return when (type) {
        FeatureSuggestionType.WALLPAPERS -> FeatureSuggestionSpec(
            type = type,
            titleRes = Res.string.suggestion_wallpapers_title,
            descriptionRes = Res.string.suggestion_wallpapers_desc,
            paywallReason = SubscriptionPaywallReason.WALLPAPERS
        )
        FeatureSuggestionType.OFFLINE_DOWNLOADS -> FeatureSuggestionSpec(
            type = type,
            titleRes = Res.string.suggestion_downloads_title,
            descriptionRes = Res.string.suggestion_downloads_desc,
            paywallReason = SubscriptionPaywallReason.ALBUM_DOWNLOAD
        )
        FeatureSuggestionType.INSIGHTS -> FeatureSuggestionSpec(
            type = type,
            titleRes = Res.string.suggestion_insights_title,
            descriptionRes = Res.string.suggestion_insights_desc,
            paywallReason = SubscriptionPaywallReason.INSIGHTS
        )
        FeatureSuggestionType.AMBIENT_SOUNDS -> FeatureSuggestionSpec(
            type = type,
            titleRes = Res.string.suggestion_ambient_title,
            descriptionRes = Res.string.suggestion_ambient_desc,
            paywallReason = SubscriptionPaywallReason.GENERAL
        )
        FeatureSuggestionType.CUSTOM_PLAYLISTS -> FeatureSuggestionSpec(
            type = type,
            titleRes = Res.string.suggestion_playlists_title,
            descriptionRes = Res.string.suggestion_playlists_desc,
            paywallReason = SubscriptionPaywallReason.PLAYLIST_LIMIT
        )
    }
}

@Composable
fun FeatureSuggestionCard(
    isVisible: Boolean,
    spec: FeatureSuggestionSpec,
    onSubscribeClick: (SubscriptionPaywallReason) -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        exit = fadeOut() + shrinkVertically(),
        enter = fadeIn(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Theme.color.surfaces.surfaceContainer)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Theme.color.brand.primary.copy(alpha = 0.6f),
                            Theme.color.brand.primary.copy(alpha = 0.15f)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Header Row: Crown Badge + Dismiss X Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Theme.color.brand.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_crown_24),
                            contentDescription = "ONS Premium",
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "ONS Premium",
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.brand.primary
                        )
                    }

                    // Close Button
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f))
                            .clickable(onClick = onDismissClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(spec.titleRes),
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(spec.descriptionRes),
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    text = stringResource(Res.string.subscribe_now),
                    onClick = { onSubscribeClick(spec.paywallReason) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
