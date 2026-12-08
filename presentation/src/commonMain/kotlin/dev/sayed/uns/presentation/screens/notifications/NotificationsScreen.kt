package dev.sayed.uns.presentation.screens.notifications

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.components.WheelTimePicker
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.rememberBatteryOptimizationLauncher
import dev.sayed.uns.presentation.utils.rememberNotificationPermissionLauncher
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val requestNotificationPermission = rememberNotificationPermissionLauncher {
        viewModel.onOpenAddBottomSheet()
    }
    val requestBatteryOptimization = rememberBatteryOptimizationLauncher()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is NotificationsUiEffect.ShowSnackbar -> {
                snackbarHostState.showSnackbar(effect.message)
            }
            NotificationsUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppBar(
                onBackClick = { viewModel.onBackClick() },
                title = stringResource(Res.string.notifications),
                actions = {
                    BatteryOptimizationAppBarAction {
                        viewModel.onOpenBatteryHelp()
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { requestNotificationPermission() },
                containerColor = Theme.color.brand.primary,
                contentColor = Theme.color.brand.onPrimary
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_plus_add),
                    contentDescription = "Add Notification",
                    tint = Theme.color.brand.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = Theme.color.surfaces.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Theme.color.surfaces.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.scheduled_notifications),
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )

            AnimatedContent(
                targetState = state.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "notifications_loading_transition"
            ) { isLoading ->
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Theme.color.brand.primary
                        )
                    }
                } else {
                    if (state.notifications.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            StateMessage(
                                imageDrawable = if (Theme.isDark) Res.drawable.img_scheduling_notifications_dark else Res.drawable.img_scheduling_notifications_light,
                                title = stringResource(Res.string.no_scheduled_notifications),
                                description = stringResource(Res.string.add_notification_hint)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.notifications, key = { it.id }) { notification ->
                                SwipeableNotificationItem(
                                    notification = notification,
                                    onToggle = { enabled -> viewModel.onToggleNotification(notification.id, enabled) },
                                    onDelete = { viewModel.onDeleteNotification(notification.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add Notification Bottom Sheet
        if (state.showAddBottomSheet) {
            BottomSheet(
                isVisible = state.showAddBottomSheet,
                onDismiss = { viewModel.onCloseAddBottomSheet() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.add_new_notification),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(Res.string.add_notification_desc),
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    InputField(
                        value = state.titleInput,
                        onValueChange = { viewModel.onTitleChange(it) },
                        placeholder = stringResource(Res.string.notification_title_placeholder),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    InputField(
                        value = state.descriptionInput,
                        onValueChange = { viewModel.onDescriptionChange(it) },
                        placeholder = stringResource(Res.string.notification_desc_placeholder),
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    Text(
                        text = stringResource(Res.string.select_alarm_time),
                        style = Theme.textStyle.title.largeBold14,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        textAlign = TextAlign.Start
                    )

                    WheelTimePicker(
                        selectedHour12 = state.selectedHour12,
                        selectedMinute = state.selectedMinute,
                        isPm = state.isPm,
                        amText = stringResource(Res.string.time_am),
                        pmText = stringResource(Res.string.time_pm),
                        onTimeChanged = { h, m, pm ->
                            viewModel.onTimeChanged(h, m, pm)
                        },
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Daily Repeat Switch Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(Res.string.daily_repeat_title),
                                style = Theme.textStyle.title.largeBold14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(Res.string.daily_repeat_desc),
                                style = Theme.textStyle.body.mediumMedium12,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isDaily,
                            onCheckedChange = { viewModel.onDailyChanged(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Theme.color.brand.onPrimary,
                                checkedTrackColor = Theme.color.brand.primary
                            )
                        )
                    }

                    Button(
                        text = stringResource(Res.string.save_and_schedule_notification),
                        onClick = { viewModel.onSaveNotification() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Battery Optimization Help Bottom Sheet
        if (state.showBatteryHelpBottomSheet) {
            BottomSheet(
                isVisible = state.showBatteryHelpBottomSheet,
                onDismiss = { viewModel.onCloseBatteryHelp() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.batteryHelpTitle,
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = state.batteryHelpMessage,
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Theme.color.surfaces.surfaceContainer)
                            .padding(16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.troubleshooting_steps),
                                style = Theme.textStyle.title.largeBold14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Text(
                                text = state.batteryHelpSteps.joinToString("\n"),
                                style = Theme.textStyle.body.mediumMedium12,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        text = stringResource(Res.string.open_battery_settings),
                        onClick = {
                            viewModel.onCloseBatteryHelp()
                            requestBatteryOptimization()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationItemCard(
    notification: dev.sayed.uns.entity.NotificationEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatted = remember(notification.triggerAtMillis) {
        val totalSecs = notification.triggerAtMillis / 1000
        val hours24 = ((totalSecs / 3600) % 24).toInt()
        val minutes = ((totalSecs / 60) % 60).toInt()
        val isPm = hours24 >= 12
        val hour12 = when {
            hours24 == 0 -> 12
            hours24 > 12 -> hours24 - 12
            else -> hours24
        }
        val period = if (isPm) "مساءً" else "صباحاً"
        "${hour12.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')} $period"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_calender),
                    contentDescription = null,
                    tint = Theme.color.brand.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = notification.title,
                        style = Theme.textStyle.title.mediumMedium16,
                        color = Theme.color.surfaces.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    if (notification.isDaily) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Theme.color.brand.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = stringResource(Res.string.daily_badge),
                                style = Theme.textStyle.label.smallRegular12,
                                color = Theme.color.brand.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (notification.description.isNotBlank()) {
                    Text(
                        text = notification.description,
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "⏰",
                        style = Theme.textStyle.label.smallRegular12
                    )
                    Text(
                        text = timeFormatted,
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.brand.primary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked = notification.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Theme.color.brand.onPrimary,
                        checkedTrackColor = Theme.color.brand.primary
                    )
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete_24),
                        contentDescription = "Delete",
                        tint = Theme.color.system.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SwipeableNotificationItem(
    notification: dev.sayed.uns.entity.NotificationEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val maxSwipePx = with(density) { 88.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.color.system.error.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_delete_24),
                contentDescription = "Delete",
                tint = Theme.color.brand.onPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { androidx.compose.ui.unit.IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(notification.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                if (offsetX.value < -maxSwipePx / 2) {
                                    offsetX.animateTo(-maxSwipePx)
                                    onDelete()
                                } else {
                                    offsetX.animateTo(0f)
                                }
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            coroutineScope.launch {
                                val newOffset = (offsetX.value + dragAmount).coerceIn(-maxSwipePx, 0f)
                                offsetX.snapTo(newOffset)
                            }
                        }
                    )
                }
        ) {
            NotificationItemCard(
                notification = notification,
                onToggle = onToggle,
                onDelete = onDelete
            )
        }
    }
}
