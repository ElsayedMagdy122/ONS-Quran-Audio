package dev.sayed.uns.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.ListenerLevel
import dev.sayed.uns.model.ListenerLevelTier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.level_1_title
import uns.presentation.generated.resources.level_2_title
import uns.presentation.generated.resources.level_3_title
import uns.presentation.generated.resources.level_4_title
import uns.presentation.generated.resources.level_5_title
import uns.presentation.generated.resources.listener_level_badge
import uns.presentation.generated.resources.max_level_reached
import uns.presentation.generated.resources.next_level_remaining

@Composable
fun getTierTitleResource(tier: ListenerLevelTier) = when (tier) {
    ListenerLevelTier.TIER_1 -> stringResource(Res.string.level_1_title)
    ListenerLevelTier.TIER_2 -> stringResource(Res.string.level_2_title)
    ListenerLevelTier.TIER_3 -> stringResource(Res.string.level_3_title)
    ListenerLevelTier.TIER_4 -> stringResource(Res.string.level_4_title)
    ListenerLevelTier.TIER_5 -> stringResource(Res.string.level_5_title)
}

@Composable
fun ListenerLevelCard(
    listenerLevel: ListenerLevel,
    modifier: Modifier = Modifier
) {
    val currentTitle = getTierTitleResource(listenerLevel.currentTier)

    val nextTierNumber = (listenerLevel.currentTier.levelNumber + 1).coerceAtMost(5)
    val nextTierEnum = ListenerLevelTier.entries.find { it.levelNumber == nextTierNumber } ?: ListenerLevelTier.TIER_5
    val nextTitle = getTierTitleResource(nextTierEnum)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(Theme.color.gradients.primary),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Level Badge Row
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
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_crown_24),
                        contentDescription = null,
                        tint = Theme.color.brand.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(
                            Res.string.listener_level_badge,
                            listenerLevel.currentTier.levelNumber,
                            currentTitle
                        ),
                        style = Theme.textStyle.title.mediumMedium14,
                        color = Theme.color.brand.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Theme.color.surfaces.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(listenerLevel.progressFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(Theme.color.gradients.primary)
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Level remaining status
            val remainingText = if (listenerLevel.currentTier == ListenerLevelTier.TIER_5) {
                stringResource(Res.string.max_level_reached)
            } else {
                stringResource(
                    Res.string.next_level_remaining,
                    listenerLevel.nextLevelMinutesRemaining,
                    nextTierNumber,
                    nextTitle
                )
            }

            Text(
                text = remainingText,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
        }
    }
}
