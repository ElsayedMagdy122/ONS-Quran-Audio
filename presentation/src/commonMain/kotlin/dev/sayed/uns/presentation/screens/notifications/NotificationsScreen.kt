package dev.sayed.uns.presentation.screens.notifications

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.components.WheelTimePicker
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.notifications.model.NotificationFilter
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.rememberBatteryOptimizationLauncher
import dev.sayed.uns.presentation.utils.rememberNotificationPermissionLauncher
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.add_new_notification
import uns.presentation.generated.resources.add_notification_desc
import uns.presentation.generated.resources.add_notification_hint
import uns.presentation.generated.resources.daily_badge
import uns.presentation.generated.resources.daily_repeat_desc
import uns.presentation.generated.resources.daily_repeat_title
import uns.presentation.generated.resources.ic_delete_24
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.ic_plus_add
import uns.presentation.generated.resources.img_scheduling_notifications_dark
import uns.presentation.generated.resources.img_scheduling_notifications_light
import uns.presentation.generated.resources.no_scheduled_notifications
import uns.presentation.generated.resources.notification_desc_placeholder
import uns.presentation.generated.resources.notification_title_placeholder
import uns.presentation.generated.resources.notifications
import uns.presentation.generated.resources.open_battery_settings
import uns.presentation.generated.resources.save_and_schedule_notification
import uns.presentation.generated.resources.select_alarm_time
import uns.presentation.generated.resources.time_am
import uns.presentation.generated.resources.time_pm
import uns.presentation.generated.resources.troubleshooting_steps

@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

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
            is NotificationsUiEffect.NavigateToReciter -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }
            NotificationsUiEffect.NavigateToRadio -> {
                navController.navigate(Route.Library)
            }
            is NotificationsUiEffect.NavigateToUrl -> {
                try {
                    uriHandler.openUri(effect.url)
                } catch (_: Throwable) {
                }
            }
        }
    }

    var pendingDeleteNotification by remember { mutableStateOf<NotificationEntity?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipItem(
                    text = "الكل (${state.notifications.size})",
                    isSelected = state.filter == NotificationFilter.ALL,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.ALL) }
                )
                FilterChipItem(
                    text = "غير مقروء (${state.unreadCount})",
                    isSelected = state.filter == NotificationFilter.UNREAD,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.UNREAD) }
                )
                FilterChipItem(
                    text = "المجدولة (${state.notifications.count { it.isEnabled }})",
                    isSelected = state.filter == NotificationFilter.SCHEDULED,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.SCHEDULED) }
                )
            }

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
                } else if (state.filteredNotifications.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.filteredNotifications, key = { it.id }) { notification ->
                            SwipeableNotificationItem(
                                notification = notification,
                                onClick = { viewModel.onNotificationClick(notification) },
                                onToggle = { enabled -> viewModel.onToggleNotification(notification.id, enabled) },
                                onDelete = { pendingDeleteNotification = notification }
                            )
                        }
                    }
                }
            }

            // Bottom Action Buttons
            if (state.notifications.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.unreadCount > 0) {
                        Button(
                            text = "تحديد الكل كمقروء",
                            onClick = { viewModel.onMarkAllAsReadClick() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Theme.color.system.error.copy(alpha = 0.12f))
                            .clickable { showClearAllDialog = true }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "مسح جميع الإشعارات",
                            style = Theme.textStyle.title.mediumMedium14,
                            color = Theme.color.system.error
                        )
                    }
                }
            }
        }

        // Delete item confirmation Bottom Sheet
        val itemToDelete = pendingDeleteNotification
        if (itemToDelete != null) {
            BottomSheet(
                isVisible = true,
                onDismiss = { pendingDeleteNotification = null }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "حذف الإشعار",
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "هل أنت متأكد من رغبتك في حذف هذا الإشعار؟",
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .clickable { pendingDeleteNotification = null }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "إلغاء",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .clickable {
                                    viewModel.onDeleteNotification(itemToDelete.id)
                                    pendingDeleteNotification = null
                                }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "حذف",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.brand.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Clear all confirmation Bottom Sheet
        if (showClearAllDialog) {
            BottomSheet(
                isVisible = true,
                onDismiss = { showClearAllDialog = false }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "مسح جميع الإشعارات",
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "هل أنت متأكد من رغبتك في حذف جميع الإشعارات؟ لا يمكن التراجع عن هذا الإجراء.",
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .clickable { showClearAllDialog = false }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "إلغاء",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .clickable {
                                    viewModel.onClearAllClick()
                                    showClearAllDialog = false
                                }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مسح الكل",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.brand.onPrimary
                            )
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
fun FilterChipItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = Theme.textStyle.body.mediumMedium12,
            color = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
        )
    }
}

@Composable
fun NotificationItemCard(
    notification: NotificationEntity,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatted = remember(notification.triggerAtMillis) {
        if (notification.triggerAtMillis <= 0L) ""
        else {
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
    }

    val cardBg = if (!notification.isRead) Theme.color.surfaces.surfaceContainer else Theme.color.surfaces.surfaceVariant.copy(alpha = 0.4f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_notifications),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = notification.title,
                        style = Theme.textStyle.title.mediumMedium16,
                        color = Theme.color.surfaces.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Theme.color.brand.primary)
                        )
                    }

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
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (timeFormatted.isNotBlank()) {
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
    notification: NotificationEntity,
    onClick: () -> Unit,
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
                .offset { IntOffset(offsetX.value.toInt(), 0) }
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
                onClick = onClick,
                onToggle = onToggle,
                onDelete = onDelete
            )
        }
    }
}
