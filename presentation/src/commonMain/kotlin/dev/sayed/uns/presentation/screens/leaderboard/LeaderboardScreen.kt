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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiEffect
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiState
import dev.sayed.uns.presentation.screens.leaderboard.model.UserLeaderboardItemUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.toLocalizedNumber
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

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
    val title = if (isArabic) "متصدرو الاستماع 🏆" else "Listeners Leaderboard 🏆"

    Scaffold(
        topBar = {
            AppBar(
                title = title,
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        RefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = state.isLoading && state.leaderboardUsers.isEmpty(),
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "LeaderboardContentTransition"
            ) { loading ->
                if (loading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "جاري جلب جدول المتصدرين..." else "Loading leaderboard...",
                            style = Theme.textStyle.body.mediumMedium14,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                } else if (state.leaderboardUsers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "لا توجد إحصائيات متصدرين حالياً" else "No leaderboard records found",
                            style = Theme.textStyle.title.mediumMedium16,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                } else {
                    val top3 = state.leaderboardUsers.take(3)
                    val remainingUsers = state.leaderboardUsers.drop(3)
                    val totalMinutesCommunity = state.leaderboardUsers.sumOf { it.totalListenMinutes }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Community Stats Summary Card
                        item {
                            CommunitySummaryCard(
                                totalMinutes = totalMinutesCommunity,
                                activeUsersCount = state.leaderboardUsers.size,
                                isArabic = isArabic
                            )
                        }

                        // Top 3 Podium
                        if (top3.isNotEmpty()) {
                            item {
                                LeaderboardPodiumSection(
                                    top3Users = top3,
                                    isArabic = isArabic
                                )
                            }
                        }

                        // Remaining Ranked Users List
                        items(remainingUsers) { user ->
                            LeaderboardUserRow(
                                user = user,
                                isArabic = isArabic
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunitySummaryCard(
    totalMinutes: Int,
    activeUsersCount: Int,
    isArabic: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Theme.color.brand.primary.copy(alpha = 0.25f),
                        Theme.color.surfaces.surfaceContainer
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Theme.color.brand.primary.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isArabic) "مجتمع قراء UNS 🌟" else "UNS Readers Community 🌟",
                    style = Theme.textStyle.body.smallRegular10,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isArabic) "${activeUsersCount.toLocalizedNumber(true)} مستمع نشط" else "$activeUsersCount Active Listeners",
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isArabic) "إجمالي الاستماع" else "Total Listen Time",
                    style = Theme.textStyle.body.smallRegular10,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                val totalHours = (totalMinutes / 60).coerceAtLeast(1)
                Text(
                    text = if (isArabic) "${totalHours.toLocalizedNumber(true)} ساعة" else "$totalHours Hours",
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.brand.primary
                )
            }
        }
    }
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom
    ) {
        // Rank 2 (Silver - Left)
        if (rank2 != null) {
            PodiumCard(
                user = rank2,
                badge = "🥈",
                badgeBorderColor = Color(0xFFC0C0C0),
                cardHeight = 165.dp,
                isArabic = isArabic,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Rank 1 (Gold - Center/Tallest)
        if (rank1 != null) {
            PodiumCard(
                user = rank1,
                badge = "🥇",
                badgeBorderColor = Color(0xFFFFD700),
                cardHeight = 198.dp,
                isArabic = isArabic,
                isTopRank = true,
                modifier = Modifier.weight(1.15f)
            )
        }

        // Rank 3 (Bronze - Right)
        if (rank3 != null) {
            PodiumCard(
                user = rank3,
                badge = "🥉",
                badgeBorderColor = Color(0xFFCD7F32),
                cardHeight = 150.dp,
                isArabic = isArabic,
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
    badge: String,
    badgeBorderColor: Color,
    cardHeight: androidx.compose.ui.unit.Dp,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    isTopRank: Boolean = false
) {
    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (isTopRank) Theme.color.brand.primary.copy(alpha = 0.18f)
                else Theme.color.surfaces.surfaceContainer
            )
            .border(
                width = if (isTopRank) 2.dp else 1.dp,
                color = if (isTopRank) Color(0xFFFFD700) else badgeBorderColor.copy(alpha = 0.6f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isTopRank) {
                Text(text = "👑 🥇", style = Theme.textStyle.title.mediumMedium16)
            } else {
                Text(text = badge, style = Theme.textStyle.title.mediumMedium16)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(contentAlignment = Alignment.Center) {
                if (!user.profilePictureUrl.isNullOrEmpty()) {
                    Image(
                        model = user.profilePictureUrl,
                        contentDescription = user.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, badgeBorderColor, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Theme.color.brand.primary.copy(alpha = 0.3f))
                            .border(1.5.dp, badgeBorderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = user.name,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (isArabic) "${user.totalListenMinutes.toLocalizedNumber(true)} دقيقة" else "${user.totalListenMinutes.toLocalizedNumber(false)} min",
                style = Theme.textStyle.body.smallRegular10,
                color = Theme.color.brand.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LeaderboardUserRow(
    user: UserLeaderboardItemUiState,
    isArabic: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (user.isCurrentUser) Theme.color.brand.primary.copy(alpha = 0.15f)
                else Theme.color.surfaces.surfaceContainer
            )
            .border(
                width = if (user.isCurrentUser) 2.dp else 1.dp,
                color = if (user.isCurrentUser) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${user.rank.toLocalizedNumber(isArabic)}",
                        style = Theme.textStyle.body.smallRegular10.copy(fontWeight = FontWeight.Bold),
                        color = Theme.color.surfaces.onSurface
                    )
                }

                if (!user.profilePictureUrl.isNullOrEmpty()) {
                    Image(
                        model = user.profilePictureUrl,
                        contentDescription = user.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Theme.color.brand.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface
                        )
                    }
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            style = Theme.textStyle.title.mediumMedium14,
                            color = Theme.color.surfaces.onSurface
                        )
                        if (user.isCurrentUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Theme.color.brand.primary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "أنت" else "You",
                                    style = Theme.textStyle.body.smallRegular10,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.tierTitle,
                        style = Theme.textStyle.body.smallRegular10,
                        color = Theme.color.brand.primary
                    )
                }
            }

            Text(
                text = if (isArabic) "${user.totalListenMinutes.toLocalizedNumber(true)} دقيقة" else "${user.totalListenMinutes.toLocalizedNumber(false)} min",
                style = Theme.textStyle.label.mediumMedium12,
                color = Theme.color.surfaces.onSurface
            )
        }
    }
}
