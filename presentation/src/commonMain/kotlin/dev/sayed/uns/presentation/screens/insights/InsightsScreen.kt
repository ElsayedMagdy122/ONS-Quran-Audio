package dev.sayed.uns.presentation.screens.insights

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.toLocalizedNumber
import dev.sayed.uns.presentation.utils.toLocalizedPercentage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.best_listening_time
import uns.presentation.generated.resources.best_streak
import uns.presentation.generated.resources.best_time_desc
import uns.presentation.generated.resources.current_streak
import uns.presentation.generated.resources.daily_goal
import uns.presentation.generated.resources.day_friday
import uns.presentation.generated.resources.day_monday
import uns.presentation.generated.resources.day_saturday
import uns.presentation.generated.resources.day_sunday
import uns.presentation.generated.resources.day_thursday
import uns.presentation.generated.resources.day_tuesday
import uns.presentation.generated.resources.day_wednesday
import uns.presentation.generated.resources.edit_daily_goal_subtitle
import uns.presentation.generated.resources.edit_daily_goal_title
import uns.presentation.generated.resources.edit_goal
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.insights_empty_reciter
import uns.presentation.generated.resources.insights_empty_surahs
import uns.presentation.generated.resources.insights_title
import uns.presentation.generated.resources.listen_now
import uns.presentation.generated.resources.longest_session
import uns.presentation.generated.resources.range_7_days
import uns.presentation.generated.resources.range_month
import uns.presentation.generated.resources.range_year
import uns.presentation.generated.resources.reciter_stats_subtext
import uns.presentation.generated.resources.surahs_listened
import uns.presentation.generated.resources.today_listening
import uns.presentation.generated.resources.top_reciter
import uns.presentation.generated.resources.total_listening_time
import uns.presentation.generated.resources.unit_days
import uns.presentation.generated.resources.unit_minutes
import uns.presentation.generated.resources.unit_seconds
import uns.presentation.generated.resources.uns_app_icon
import uns.presentation.generated.resources.year_overview

import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import uns.presentation.generated.resources.insights_upsell_action
import uns.presentation.generated.resources.insights_upsell_desc
import uns.presentation.generated.resources.insights_upsell_title

@Composable
fun InsightsScreen(
    navController: NavController,
    rootNavController: NavController = navController,
    viewModel: InsightsViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    var isSubscriptionSheetOpen by remember { mutableStateOf(false) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            InsightsUiEffect.NavigateBack -> navController.popBackStack()
            is InsightsUiEffect.NavigateToReciterDetail -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }
            InsightsUiEffect.OpenSubscriptionPaywall -> {
                isSubscriptionSheetOpen = true
            }
        }
    }

    InsightsContent(
        state = state,
        isSubscribed = isSubscribed,
        onBackClick = viewModel::onBackClick,
        onRefresh = viewModel::refresh,
        onTimeRangeSelected = viewModel::onTimeRangeSelected,
        onTopReciterClick = { reciterId -> viewModel.onTopReciterClick(reciterId) },
        onOpenEditGoal = viewModel::onOpenEditGoalBottomSheet,
        onCloseEditGoal = viewModel::onCloseEditGoalBottomSheet,
        onSaveDailyGoal = viewModel::onSaveDailyGoal,
        onOpenSubscription = { isSubscriptionSheetOpen = true }
    )

    SubscriptionBottomSheet(
        isOpen = isSubscriptionSheetOpen,
        onDismiss = { isSubscriptionSheetOpen = false },
        viewModel = subscriptionViewModel,
        reason = SubscriptionPaywallReason.INSIGHTS,
        onNavigateToLogin = { rootNavController.navigate(Route.LoginRoute) },
        onNavigateToSignUp = { rootNavController.navigate(Route.SignUpRoute) }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsContent(
    state: InsightsUiState,
    isSubscribed: Boolean = false,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onTimeRangeSelected: (String) -> Unit,
    onTopReciterClick: (String) -> Unit,
    onOpenEditGoal: () -> Unit,
    onCloseEditGoal: () -> Unit,
    onSaveDailyGoal: (Int) -> Unit,
    onOpenSubscription: () -> Unit = {}
) {
    var tempGoalMinutes by remember(state.dailyGoalMinutes) { mutableIntStateOf(state.dailyGoalMinutes) }
    val isArabic = state.isArabic

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(Res.string.insights_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Theme.color.surfaces.surface)
        ) {
            if (state.isLoading) {
                InsightsScreenShimmer(modifier = Modifier.fillMaxSize())
                return@Scaffold
            }

            RefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = navBarBottom + 24.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Time Range Filter Chips (Design System aligned)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val ranges = listOf(
                            stringResource(Res.string.range_7_days),
                            stringResource(Res.string.range_month),
                            stringResource(Res.string.range_year)
                        )
                        ranges.forEachIndexed { index, range ->
                            val isSelected = state.selectedTimeRange == range
                            val isRangeLocked = index > 0 && !isSubscribed
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer)
                                    .clickable {
                                        if (isRangeLocked) {
                                            onOpenSubscription()
                                        } else {
                                            onTimeRangeSelected(range)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isRangeLocked) {
                                        dev.sayed.uns.designsystem.components.Icon(
                                            painter = painterResource(Res.drawable.ic_lock),
                                            contentDescription = "Locked",
                                            tint = if (isSelected) Theme.color.brand.onPrimary else Theme.color.brand.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = range,
                                        style = Theme.textStyle.title.mediumMedium14,
                                        color = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Listener Level & Gamification Card
                    val listenerLevel = dev.sayed.uns.model.calculateListenerLevel(state.totalListeningMinutes)
                    dev.sayed.uns.presentation.components.ListenerLevelCard(
                        listenerLevel = listenerLevel
                    )

                    // Animated Content for Insights Cards Transition
                    AnimatedContent(
                        targetState = state.selectedTimeRange,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.98f, animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.02f, animationSpec = tween(300))
                        },
                        label = "InsightsTransition"
                    ) { _ ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Main Metric Highlight Card (Total Listening Time)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .padding(20.dp)
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.total_listening_time),
                                        style = Theme.textStyle.body.mediumMedium14,
                                        color = Theme.color.surfaces.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val displayVal = if (state.totalListeningMinutes > 0) {
                                            state.totalListeningMinutes.toLocalizedNumber(isArabic)
                                        } else {
                                            state.totalListeningSeconds.toLocalizedNumber(isArabic)
                                        }
                                        val unitText = if (state.totalListeningMinutes > 0) stringResource(Res.string.unit_minutes) else stringResource(Res.string.unit_seconds)
                                        Text(
                                            text = displayVal,
                                            style = Theme.textStyle.display.largeBold24.copy(fontSize = 36.sp),
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        Text(
                                            text = unitText,
                                            style = Theme.textStyle.title.mediumMedium16,
                                            color = Theme.color.surfaces.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // 3 Sub Stats Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        StatMiniBadge(
                                            label = stringResource(Res.string.current_streak),
                                            value = "${state.currentStreakDays.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_days)}"
                                        )
                                        StatMiniBadge(
                                            label = stringResource(Res.string.best_streak),
                                            value = "${state.bestStreakDays.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_days)}"
                                        )
                                        val longestVal = if (state.longestSessionMinutes > 0) {
                                            "${state.longestSessionMinutes.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_minutes)}"
                                        } else if (state.longestSessionSeconds > 0) {
                                            "${state.longestSessionSeconds.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_seconds)}"
                                        } else {
                                            "0".toLocalizedNumber(isArabic) + " " + stringResource(Res.string.unit_minutes)
                                        }
                                        StatMiniBadge(
                                            label = stringResource(Res.string.longest_session),
                                            value = longestVal
                                        )
                                    }
                                }
                            }

                            // Top Reciter Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.top_reciter),
                                        style = Theme.textStyle.title.mediumMedium16,
                                        color = Theme.color.surfaces.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val reciter = state.topReciter
                                    if (reciter != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Image(
                                                model = reciter.imageUrl.takeIf { it.isNotBlank() },
                                                contentDescription = reciter.name,
                                                modifier = Modifier
                                                    .size(70.dp)
                                                    .clip(CircleShape),
                                                contentScale = ContentScale.Crop,
                                                placeholder = painterResource(Res.drawable.uns_app_icon),
                                                error = painterResource(Res.drawable.uns_app_icon)
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = reciter.name,
                                                    style = Theme.textStyle.title.largeBold16,
                                                    color = Theme.color.surfaces.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                val listenMinsText = state.topReciterListenMinutes.toLocalizedNumber(isArabic)
                                                val surahsCountText = state.topReciterSurahsCount.toLocalizedNumber(isArabic)
                                                Text(
                                                    text = stringResource(Res.string.reciter_stats_subtext, listenMinsText, surahsCountText),
                                                    style = Theme.textStyle.body.mediumMedium12,
                                                    color = Theme.color.surfaces.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50.dp))
                                                        .background(Brush.linearGradient(Theme.color.gradients.primary))
                                                        .clickable { onTopReciterClick(reciter.id) }
                                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = stringResource(Res.string.listen_now),
                                                        style = Theme.textStyle.label.smallRegular12.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(Res.string.insights_empty_reciter),
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            // Daily Goal Progress Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.daily_goal),
                                            style = Theme.textStyle.title.mediumMedium16,
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        Text(
                                            text = stringResource(Res.string.edit_goal),
                                            style = Theme.textStyle.label.mediumMedium14,
                                            color = Theme.color.brand.primary,
                                            modifier = Modifier.clickable(onClick = onOpenEditGoal)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Progress Representation
                                    val todayMins = state.todayListenedSeconds / 60
                                    val todaySecs = state.todayListenedSeconds % 60
                                    val formattedToday = "${todayMins.toLocalizedNumber(isArabic)}:${todaySecs.toString().padStart(2, '0').toLocalizedNumber(isArabic)}"

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.today_listening),
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = formattedToday,
                                            style = Theme.textStyle.display.largeBold24.copy(fontSize = 32.sp),
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        val fromGoalText = if (isArabic) {
                                            "من هدف ${state.dailyGoalMinutes.toLocalizedNumber(isArabic)} دقائق اليومي"
                                        } else {
                                            "of ${state.dailyGoalMinutes.toLocalizedNumber(isArabic)} min daily goal"
                                        }
                                        Text(
                                            text = fromGoalText,
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Days of week checklist
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        val days = listOf(
                                            stringResource(Res.string.day_monday),
                                            stringResource(Res.string.day_tuesday),
                                            stringResource(Res.string.day_wednesday),
                                            stringResource(Res.string.day_thursday),
                                            stringResource(Res.string.day_friday),
                                            stringResource(Res.string.day_saturday),
                                            stringResource(Res.string.day_sunday)
                                        )
                                        days.forEachIndexed { idx, dayName ->
                                            val isDone = state.weekDaysCompleted.getOrElse(idx) { false }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isDone) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isDone) "✓" else "◦",
                                                        style = Theme.textStyle.label.smallRegular12,
                                                        color = if (isDone) Color.White else Theme.color.surfaces.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = dayName,
                                                    style = Theme.textStyle.body.smallRegular10,
                                                    color = Theme.color.surfaces.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Top Surahs List Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.surahs_listened),
                                        style = Theme.textStyle.title.mediumMedium16,
                                        color = Theme.color.surfaces.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (state.topSurahs.isNotEmpty()) {
                                        state.topSurahs.forEach { surah ->
                                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = surah.name,
                                                        style = Theme.textStyle.title.largeBold14,
                                                        color = Theme.color.surfaces.onSurface
                                                    )
                                                    Text(
                                                        text = "${surah.durationMinutes.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_minutes)} • ${surah.percentage.toLocalizedPercentage(isArabic)}",
                                                        style = Theme.textStyle.body.mediumMedium12,
                                                        color = Theme.color.surfaces.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50.dp))
                                                        .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(surah.percentage / 100f)
                                                            .height(6.dp)
                                                            .clip(RoundedCornerShape(50.dp))
                                                            .background(Theme.color.brand.primary)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(Res.string.insights_empty_surahs),
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            if (!isSubscribed) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                                        .border(1.dp, Theme.color.brand.primary, RoundedCornerShape(20.dp))
                                        .clickable { onOpenSubscription() }
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "👑",
                                                style = Theme.textStyle.display.largeBold18
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(Res.string.insights_upsell_title),
                                                    style = Theme.textStyle.title.largeBold16,
                                                    color = Theme.color.surfaces.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = stringResource(Res.string.insights_upsell_desc),
                                                    style = Theme.textStyle.body.smallRegular10,
                                                    color = Theme.color.surfaces.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(Theme.color.brand.primary)
                                                .clickable { onOpenSubscription() }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                dev.sayed.uns.designsystem.components.Icon(
                                                    painter = painterResource(Res.drawable.ic_lock),
                                                    contentDescription = "Lock",
                                                    tint = Theme.color.brand.onPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = stringResource(Res.string.insights_upsell_action),
                                                    style = Theme.textStyle.label.mediumMedium12,
                                                    color = Theme.color.brand.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Year Overview Activity Grid (blurred + locked for free users)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .then(
                                        if (!isSubscribed) Modifier.clickable { onOpenSubscription() }
                                        else Modifier
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (!isSubscribed) Modifier.blur(6.dp) else Modifier)
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.year_overview),
                                            style = Theme.textStyle.title.mediumMedium16,
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        Text(
                                            text = 2026.toLocalizedNumber(isArabic),
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // GitHub style contribution heatmap grid (13 columns x 7 rows = 91 days)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        repeat(13) { col ->
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                repeat(7) { row ->
                                                    val levelIndex = col * 7 + row
                                                    val level = state.dailyActivityLevels.getOrElse(levelIndex) { 0 }
                                                    val color = when (level) {
                                                        1 -> Theme.color.brand.primary.copy(alpha = 0.35f)
                                                        2 -> Theme.color.brand.primary.copy(alpha = 0.60f)
                                                        3 -> Theme.color.brand.primary.copy(alpha = 0.85f)
                                                        4 -> Theme.color.brand.primary
                                                        else -> Theme.color.surfaces.onSurface.copy(alpha = 0.08f)
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(color)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    val activeDaysCount = state.dailyActivityLevels.count { it > 0 }
                                    val achievementText = if (isArabic) {
                                        "تحقيق الهدف: ${activeDaysCount.toLocalizedNumber(true)}/٣٦٥ يوم"
                                    } else {
                                        "Goal reached: ${activeDaysCount.toLocalizedNumber(false)}/365 days"
                                    }
                                    Text(
                                        text = achievementText,
                                        style = Theme.textStyle.body.smallRegular10,
                                        color = Theme.color.surfaces.onSurfaceVariant
                                    )
                                }

                                if (!isSubscribed) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(Theme.color.surfaces.surfaceContainer.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(Theme.color.surfaces.surface)
                                                .border(1.dp, Theme.color.brand.primary, RoundedCornerShape(50.dp))
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            dev.sayed.uns.designsystem.components.Icon(
                                                painter = painterResource(Res.drawable.ic_lock),
                                                contentDescription = null,
                                                tint = Theme.color.brand.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = stringResource(Res.string.insights_upsell_action),
                                                style = Theme.textStyle.label.mediumMedium12,
                                                color = Theme.color.brand.primary
                                            )
                                        }
                                    }
                                }
                            }

                            // Best Listening Time Peak Hour Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.best_listening_time),
                                        style = Theme.textStyle.title.mediumMedium16,
                                        color = Theme.color.surfaces.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val peakHourFormatted = if (state.peakHourOfDay >= 0) {
                                        val h = state.peakHourOfDay
                                        val hour12 = when {
                                            h == 0 -> 12
                                            h > 12 -> h - 12
                                            else -> h
                                        }
                                        val period = if (h >= 12) {
                                            if (isArabic) "م" else "PM"
                                        } else {
                                            if (isArabic) "ص" else "AM"
                                        }
                                        if (isArabic) {
                                            "${hour12.toLocalizedNumber(true)}:٠٠ $period"
                                        } else {
                                            "$hour12:00 $period"
                                        }
                                    } else {
                                        "-"
                                    }
                                    Text(
                                        text = peakHourFormatted,
                                        style = Theme.textStyle.display.largeBold24,
                                        color = Theme.color.surfaces.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(Res.string.best_time_desc),
                                        style = Theme.textStyle.body.mediumMedium12,
                                        color = Theme.color.surfaces.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Goal Edit Bottom Sheet
        if (state.isEditingGoalBottomSheetOpen) {
            BottomSheet(
                isVisible = true,
                onDismiss = onCloseEditGoal
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.edit_daily_goal_title),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(Res.string.edit_daily_goal_subtitle),
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Goal Selector Pills (FlowRow for responsive wrapping without overflow)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val goals = listOf(5, 10, 15, 20, 30, 45, 60)
                        goals.forEach { minutes ->
                            val isSelected = tempGoalMinutes == minutes
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer)
                                    .clickable { tempGoalMinutes = minutes }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${minutes.toLocalizedNumber(isArabic)} ${stringResource(Res.string.unit_minutes)}",
                                    style = Theme.textStyle.body.mediumMedium12,
                                    color = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
                                )
                            }
                        }
                    }

                    val saveGoalText = if (isArabic) {
                        "حفظ الهدف (${tempGoalMinutes.toLocalizedNumber(true)} دقيقة/يوم)"
                    } else {
                        "Save Goal (${tempGoalMinutes.toLocalizedNumber(false)} min/day)"
                    }

                    Button(
                        text = saveGoalText,
                        onClick = { onSaveDailyGoal(tempGoalMinutes) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = Theme.textStyle.body.smallRegular10,
            color = Theme.color.surfaces.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = Theme.textStyle.title.mediumMedium16.copy(fontWeight = FontWeight.Bold),
            color = Theme.color.surfaces.onSurface
        )
    }
}
