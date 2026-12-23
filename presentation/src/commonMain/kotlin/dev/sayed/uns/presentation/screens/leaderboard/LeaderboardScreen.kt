package dev.sayed.uns.presentation.screens.leaderboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.shimmer
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.components.NoInternetContainer
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiEffect
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiState
import dev.sayed.uns.presentation.screens.leaderboard.model.ListenerTier
import dev.sayed.uns.presentation.screens.leaderboard.model.UserLeaderboardItemUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.toLocalizedNumber
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_activity
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.ic_no_profile_img
import uns.presentation.generated.resources.img_happy_listen_dark
import uns.presentation.generated.resources.img_happy_listen_light
import uns.presentation.generated.resources.leaderboard_active_listeners
import uns.presentation.generated.resources.leaderboard_community_label
import uns.presentation.generated.resources.leaderboard_empty_desc
import uns.presentation.generated.resources.leaderboard_empty_title
import uns.presentation.generated.resources.leaderboard_error_desc
import uns.presentation.generated.resources.leaderboard_error_title
import uns.presentation.generated.resources.leaderboard_rankings
import uns.presentation.generated.resources.leaderboard_title
import uns.presentation.generated.resources.leaderboard_top_listeners
import uns.presentation.generated.resources.leaderboard_total_listening
import uns.presentation.generated.resources.leaderboard_you_badge
import uns.presentation.generated.resources.leaderboard_your_rank
import uns.presentation.generated.resources.tier_beginner
import uns.presentation.generated.resources.tier_bronze
import uns.presentation.generated.resources.tier_gold
import uns.presentation.generated.resources.tier_regular
import uns.presentation.generated.resources.tier_silver
import uns.presentation.generated.resources.unit_hours
import uns.presentation.generated.resources.unit_minutes

private enum class LeaderboardContentState {
    LOADING,
    ERROR,
    EMPTY,
    CONTENT
}

@Composable
fun LeaderboardScreen(
    navController: NavController,
    viewModel: LeaderboardViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LeaderboardUiEffect.NavigateBack -> navController.popBackStack()
        }
    }

    LeaderboardScreenContent(
        state = state,
        onBackClick = { viewModel.onBackClick() },
        onRefresh = { viewModel.refresh() }
    )
}

@Composable
fun LeaderboardScreenContent(
    state: LeaderboardUiState,
    onBackClick: () -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    val isArabic = state.isArabic
    val contentState = when {
        (state.isLoading || state.isRefreshing) && state.leaderboardUsers.isEmpty() -> LeaderboardContentState.LOADING
        state.error != null && state.leaderboardUsers.isEmpty() -> LeaderboardContentState.ERROR
        state.leaderboardUsers.isEmpty() -> LeaderboardContentState.EMPTY
        else -> LeaderboardContentState.CONTENT
    }

    Scaffold(
        fullScreen = true,
        backgroundColor = Theme.color.surfaces.surface,
        topBar = {
            AppBar(
                title = stringResource(Res.string.leaderboard_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        RefreshBox(
            isRefreshing = state.isRefreshing && state.leaderboardUsers.isNotEmpty(),
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = contentState,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "LeaderboardContentTransition"
            ) { target ->
                when (target) {
                    LeaderboardContentState.LOADING -> {
                        LeaderboardShimmer()
                    }

                    LeaderboardContentState.ERROR -> {
                        NoInternetContainer(
                            onRetry = onRefresh,
                            title = stringResource(Res.string.leaderboard_error_title),
                            description = stringResource(Res.string.leaderboard_error_desc)
                        )
                    }

                    LeaderboardContentState.EMPTY -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            StateMessage(
                                imageDrawable = if (Theme.isDark) {
                                    Res.drawable.img_happy_listen_dark
                                } else {
                                    Res.drawable.img_happy_listen_light
                                },
                                title = stringResource(Res.string.leaderboard_empty_title),
                                description = stringResource(Res.string.leaderboard_empty_desc)
                            )
                        }
                    }

                    LeaderboardContentState.CONTENT -> {
                        val top3 = state.leaderboardUsers.take(3)
                        val remainingUsers = state.leaderboardUsers.drop(3)
                        val totalMinutesCommunity = state.leaderboardUsers.sumOf { it.totalListenMinutes }
                        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = navBarBottom + 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item(key = "community_summary") {
                                CommunitySummaryCard(
                                    totalMinutes = totalMinutesCommunity,
                                    activeUsersCount = state.leaderboardUsers.size,
                                    currentUserRank = state.currentUserRank,
                                    isArabic = isArabic
                                )
                            }

                            if (top3.isNotEmpty()) {
                                item(key = "top_listeners_header") {
                                    SectionHeaderLabel(
                                        text = stringResource(Res.string.leaderboard_top_listeners),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }

                                item(key = "podium_section") {
                                    LeaderboardPodiumSection(
                                        top3Users = top3,
                                        isArabic = isArabic
                                    )
                                }
                            }

                            if (remainingUsers.isNotEmpty()) {
                                item(key = "rankings_header") {
                                    SectionHeaderLabel(
                                        text = stringResource(Res.string.leaderboard_rankings),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }

                                items(
                                    items = remainingUsers,
                                    key = { it.userId }
                                ) { user ->
                                    LeaderboardUserRow(
                                        user = user,
                                        isArabic = isArabic
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = Theme.textStyle.title.largeBold14,
        color = Theme.color.surfaces.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun CommunitySummaryCard(
    totalMinutes: Int,
    activeUsersCount: Int,
    currentUserRank: Int?,
    isArabic: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .border(
                width = 1.dp,
                color = Theme.color.surfaces.onSurfaceAt3,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_activity),
                    contentDescription = null,
                    tint = Theme.color.brand.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = stringResource(Res.string.leaderboard_community_label),
                style = Theme.textStyle.title.mediumMedium16,
                color = Theme.color.surfaces.onSurface
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryStatItem(
                value = activeUsersCount.toLocalizedNumber(isArabic),
                label = stringResource(Res.string.leaderboard_active_listeners),
                valueColor = Theme.color.surfaces.onSurface,
                modifier = Modifier.weight(1f)
            )

            SummaryStatDivider()

            val totalValue = if (totalMinutes >= 60) {
                "${(totalMinutes / 60).toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_hours)}"
            } else {
                "${totalMinutes.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_minutes)}"
            }
            SummaryStatItem(
                value = totalValue,
                label = stringResource(Res.string.leaderboard_total_listening),
                valueColor = Theme.color.surfaces.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (currentUserRank != null) {
                SummaryStatDivider()

                SummaryStatItem(
                    value = "#${currentUserRank.toLocalizedNumber(isArabic)}",
                    label = stringResource(Res.string.leaderboard_your_rank),
                    valueColor = Theme.color.brand.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryStatItem(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = Theme.textStyle.title.largeBold16,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = Theme.textStyle.label.smallRegular12,
            color = Theme.color.surfaces.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(Theme.color.surfaces.onSurfaceAt3)
    )
}

@Composable
private fun LeaderboardPodiumSection(
    top3Users: List<UserLeaderboardItemUiState>,
    isArabic: Boolean
) {
    val rank1 = top3Users.getOrNull(0)
    val rank2 = top3Users.getOrNull(1)
    val rank3 = top3Users.getOrNull(2)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        if (rank2 != null) {
            PodiumCard(
                user = rank2,
                rank = 2,
                avatarSize = 48.dp,
                cardHeight = 166.dp,
                isArabic = isArabic,
                isTopRank = false,
                ringBrush = Brush.linearGradient(
                    listOf(
                        Theme.color.surfaces.onSurfaceVariant,
                        Theme.color.surfaces.onSurfaceVariant
                    )
                ),
                badgeBackgroundColor = Theme.color.surfaces.surfaceVariant,
                badgeContentColor = Theme.color.surfaces.onSurface,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (rank1 != null) {
            PodiumCard(
                user = rank1,
                rank = 1,
                avatarSize = 58.dp,
                cardHeight = 200.dp,
                isArabic = isArabic,
                isTopRank = true,
                ringBrush = Brush.linearGradient(Theme.color.gradients.primary),
                badgeBackgroundColor = Theme.color.brand.primary,
                badgeContentColor = Theme.color.brand.onPrimary,
                modifier = Modifier.weight(1.12f)
            )
        }

        if (rank3 != null) {
            PodiumCard(
                user = rank3,
                rank = 3,
                avatarSize = 44.dp,
                cardHeight = 154.dp,
                isArabic = isArabic,
                isTopRank = false,
                ringBrush = Brush.linearGradient(
                    listOf(
                        Theme.color.brand.primary.copy(alpha = 0.5f),
                        Theme.color.brand.primary.copy(alpha = 0.5f)
                    )
                ),
                badgeBackgroundColor = Theme.color.surfaces.surfaceVariant,
                badgeContentColor = Theme.color.surfaces.onSurface,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun PodiumCard(
    user: UserLeaderboardItemUiState,
    rank: Int,
    avatarSize: Dp,
    cardHeight: Dp,
    isArabic: Boolean,
    isTopRank: Boolean,
    ringBrush: Brush,
    badgeBackgroundColor: Color,
    badgeContentColor: Color,
    modifier: Modifier = Modifier
) {
    val cardBackground = Theme.color.surfaces.surfaceContainer
    val cardBorderBrush = if (isTopRank || user.isCurrentUser) {
        Brush.linearGradient(Theme.color.gradients.primary)
    } else {
        Brush.linearGradient(
            listOf(
                Theme.color.surfaces.onSurfaceAt3,
                Theme.color.surfaces.onSurfaceAt3
            )
        )
    }

    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(cardBackground)
            .border(
                width = if (isTopRank || user.isCurrentUser) 1.5.dp else 1.dp,
                brush = cardBorderBrush,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isTopRank) {
                Icon(
                    painter = painterResource(Res.drawable.ic_crown_24),
                    contentDescription = null,
                    tint = Theme.color.warning.warning,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                LeaderboardAvatar(
                    name = user.name,
                    profilePictureUrl = user.profilePictureUrl,
                    size = avatarSize,
                    ringBrush = ringBrush,
                    ringWidth = if (isTopRank) 2.dp else 1.5.dp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(badgeBackgroundColor)
                        .border(1.5.dp, cardBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rank.toLocalizedNumber(isArabic),
                        style = Theme.textStyle.label.mediumMedium12,
                        color = badgeContentColor
                    )
                }
            }

            Text(
                text = user.name,
                style = if (isTopRank) {
                    Theme.textStyle.title.largeBold14
                } else {
                    Theme.textStyle.title.mediumMedium14
                },
                color = Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${user.totalListenMinutes.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_minutes)}",
                style = Theme.textStyle.label.mediumMedium12,
                color = if (isTopRank) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (user.isCurrentUser) {
                Spacer(modifier = Modifier.height(6.dp))
                CurrentUserBadge()
            }
        }
    }
}

@Composable
private fun LeaderboardUserRow(
    user: UserLeaderboardItemUiState,
    isArabic: Boolean
) {
    val cardBackground = Theme.color.surfaces.surfaceContainer
    val cardBorderBrush = if (user.isCurrentUser) {
        Brush.linearGradient(Theme.color.gradients.primary)
    } else {
        Brush.linearGradient(
            listOf(
                Theme.color.surfaces.onSurfaceAt3,
                Theme.color.surfaces.onSurfaceAt3
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground)
            .border(
                width = if (user.isCurrentUser) 1.5.dp else 1.dp,
                brush = cardBorderBrush,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (user.isCurrentUser) Theme.color.brand.primary
                    else Theme.color.surfaces.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.rank.toLocalizedNumber(isArabic),
                style = Theme.textStyle.title.mediumMedium14,
                color = if (user.isCurrentUser) Theme.color.brand.onPrimary
                else Theme.color.surfaces.onSurface
            )
        }

        LeaderboardAvatar(
            name = user.name,
            profilePictureUrl = user.profilePictureUrl,
            size = 44.dp,
            ringBrush = if (user.isCurrentUser) {
                Brush.linearGradient(Theme.color.gradients.primary)
            } else {
                Brush.linearGradient(
                    listOf(
                        Theme.color.surfaces.onSurfaceAt3,
                        Theme.color.surfaces.onSurfaceAt3
                    )
                )
            },
            ringWidth = if (user.isCurrentUser) 1.5.dp else 1.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = user.name,
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (user.isCurrentUser) {
                    CurrentUserBadge()
                }
            }

            TierBadge(tier = user.tier)
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = user.totalListenMinutes.toLocalizedNumber(isArabic),
                style = Theme.textStyle.title.largeBold14,
                color = if (user.isCurrentUser) {
                    Theme.color.brand.primary
                } else {
                    Theme.color.surfaces.onSurface
                }
            )
            Text(
                text = stringResource(Res.string.unit_minutes),
                style = Theme.textStyle.label.smallRegular12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TierBadge(tier: ListenerTier) {
    val (bgColor, textColor, textRes) = when (tier) {
        ListenerTier.GOLD -> Triple(
            Theme.color.warning.warning.copy(alpha = 0.14f),
            Theme.color.warning.warning,
            Res.string.tier_gold
        )
        ListenerTier.SILVER -> Triple(
            Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.14f),
            Theme.color.surfaces.onSurfaceVariant,
            Res.string.tier_silver
        )
        ListenerTier.BRONZE -> Triple(
            Theme.color.brand.primary.copy(alpha = 0.14f),
            Theme.color.brand.primary,
            Res.string.tier_bronze
        )
        ListenerTier.REGULAR -> Triple(
            Theme.color.surfaces.surfaceVariant,
            Theme.color.surfaces.onSurfaceVariant,
            Res.string.tier_regular
        )
        ListenerTier.BEGINNER -> Triple(
            Theme.color.surfaces.surfaceVariant,
            Theme.color.surfaces.onSurfaceVariant,
            Res.string.tier_beginner
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(textRes),
            style = Theme.textStyle.label.smallRegular12,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LeaderboardAvatar(
    name: String,
    profilePictureUrl: String?,
    size: Dp,
    ringBrush: Brush,
    ringWidth: Dp,
    modifier: Modifier = Modifier
) {
    val innerSize = size - (ringWidth * 2) - 2.dp
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = ringWidth,
                brush = ringBrush,
                shape = CircleShape
            )
            .padding(ringWidth + 1.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!profilePictureUrl.isNullOrBlank()) {
            Image(
                model = profilePictureUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.ic_no_profile_img),
                error = painterResource(Res.drawable.ic_no_profile_img),
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.trim().take(1).uppercase(),
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.brand.primary
                )
            }
        }
    }
}

@Composable
private fun CurrentUserBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(Theme.color.brand.primary)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(Res.string.leaderboard_you_badge),
            style = Theme.textStyle.body.smallRegular10,
            color = Theme.color.brand.onPrimary
        )
    }
}

@Composable
private fun LeaderboardShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer(shape = RoundedCornerShape(20.dp))
        )

        Box(
            modifier = Modifier
                .width(100.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(50.dp))
                .shimmer(shape = RoundedCornerShape(50.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmer(shape = RoundedCornerShape(20.dp))
            )
            Box(
                modifier = Modifier
                    .weight(1.12f)
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmer(shape = RoundedCornerShape(20.dp))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(154.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmer(shape = RoundedCornerShape(20.dp))
            )
        }

        Box(
            modifier = Modifier
                .width(90.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(50.dp))
                .shimmer(shape = RoundedCornerShape(50.dp))
        )

        repeat(4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .shimmer(shape = RoundedCornerShape(16.dp))
            )
        }
    }
}

private val previewLeaderboardUsers = listOf(
    UserLeaderboardItemUiState(
        userId = "1",
        name = "أحمد محمد",
        profilePictureUrl = null,
        totalListenMinutes = 6420,
        totalPlayCount = 240,
        rank = 1
    ),
    UserLeaderboardItemUiState(
        userId = "2",
        name = "عمر خالد",
        profilePictureUrl = null,
        totalListenMinutes = 3510,
        totalPlayCount = 152,
        rank = 2
    ),
    UserLeaderboardItemUiState(
        userId = "3",
        name = "يوسف علي",
        profilePictureUrl = null,
        totalListenMinutes = 1280,
        totalPlayCount = 87,
        rank = 3
    ),
    UserLeaderboardItemUiState(
        userId = "4",
        name = "السيد مجدي",
        profilePictureUrl = null,
        totalListenMinutes = 745,
        totalPlayCount = 46,
        rank = 4,
        isCurrentUser = true
    ),
    UserLeaderboardItemUiState(
        userId = "5",
        name = "محمود حسن",
        profilePictureUrl = null,
        totalListenMinutes = 290,
        totalPlayCount = 21,
        rank = 5
    )
)

@Preview
@Composable
private fun LeaderboardScreenDarkPreview() {
    UNSTheme(isDarkTheme = true) {
        LeaderboardScreenContent(
            state = LeaderboardUiState(
                isArabic = true,
                leaderboardUsers = previewLeaderboardUsers,
                currentUserId = "4",
                isLoading = false
            )
        )
    }
}

@Preview
@Composable
private fun LeaderboardScreenLightPreview() {
    UNSTheme(isDarkTheme = false) {
        LeaderboardScreenContent(
            state = LeaderboardUiState(
                isArabic = false,
                leaderboardUsers = previewLeaderboardUsers,
                currentUserId = "4",
                isLoading = false
            )
        )
    }
}
