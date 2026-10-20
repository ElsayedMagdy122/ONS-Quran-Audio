package dev.sayed.uns.presentation.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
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
                title = "الإشعارات والتنبيهات",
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
            // Action button for quick test notification
            Button(
                text = "إرسال إشعار فوري للتجربة",
                onClick = { viewModel.onTriggerRandomNotification() },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "الإشعارات المجدولة",
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (state.notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    StateMessage(
                        imageDrawable = if (Theme.isDark) Res.drawable.img_scheduling_notifications_dark else Res.drawable.img_scheduling_notifications_light,
                        title = "لا توجد إشعارات مجدولة",
                        description = "اضغط على زر الإضافة (+) لإنشاء إشعار جديد"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.notifications, key = { it.id }) { notification ->
                        NotificationItemCard(
                            notification = notification,
                            onToggle = { enabled -> viewModel.onToggleNotification(notification.id, enabled) },
                            onDelete = { viewModel.onDeleteNotification(notification.id) }
                        )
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
                        text = "إضافة إشعار جديد",
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "قم بكتابة العنوان ووصف الإشعار وتحديد الوقت ونوع التكرار",
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    InputField(
                        value = state.titleInput,
                        onValueChange = { viewModel.onTitleChange(it) },
                        placeholder = "عنوان الإشعار",
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    InputField(
                        value = state.descriptionInput,
                        onValueChange = { viewModel.onDescriptionChange(it) },
                        placeholder = "وصف الإشعار",
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Clickable Time Display Trigger
                    val timeString = buildString {
                        append(state.selectedHour12.toString().padStart(2, '0'))
                        append(":")
                        append(state.selectedMinute.toString().padStart(2, '0'))
                        append(" ")
                        append(if (state.isPm) "مساءً" else "صباحاً")
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Theme.color.surfaces.surfaceContainer)
                            .clickable { viewModel.onToggleTimePicker() }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اختر وقت التنبيه:",
                                style = Theme.textStyle.title.largeBold14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Text(
                                text = timeString,
                                style = Theme.textStyle.headline.largeBold18,
                                color = Theme.color.brand.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.showTimePickerWheel) {
                        WheelTimePicker(
                            selectedHour12 = state.selectedHour12,
                            selectedMinute = state.selectedMinute,
                            isPm = state.isPm,
                            onTimeChanged = { h, m, pm ->
                                viewModel.onTimeChanged(h, m, pm)
                            },
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                    }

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
                                text = "تنبيه يومي متكرر",
                                style = Theme.textStyle.title.largeBold14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "يتكرر هذا الإشعار كل يوم في نفس الوقت",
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
                        text = "حفظ وجدولة الإشعار",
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
                        text = "تعليمات استمرار الإشعارات",
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "لماذا تتأخر الإشعارات أو لا تظهر؟\nبعض هواتف أندرويد تقوم بإغلاق التطبيقات في الخلفية لتوفير البطارية.",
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
                                text = "خطوات حل المشكلة:",
                                style = Theme.textStyle.title.largeBold14,
                                color = Theme.color.surfaces.onSurface
                            )
                            Text(
                                text = "1. اضغط على الزر أدناه لفتح إعدادات تحسين البطارية.\n2. ابحث عن تطبيق (UNS) أو اختر جميع التطبيقات.\n3. قم بتعطيل تحسين البطارية أو اختر (عدم التحسين / غير مقيد).",
                                style = Theme.textStyle.body.mediumMedium12,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        text = "فتح إعدادات البطارية",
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_calender),
                    contentDescription = null,
                    tint = Theme.color.brand.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = notification.title,
                        style = Theme.textStyle.title.mediumMedium14,
                        color = Theme.color.surfaces.onSurface,
                        maxLines = 1
                    )
                    if (notification.isDaily) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Theme.color.brand.primary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "يومي",
                                style = Theme.textStyle.label.smallRegular12,
                                color = Theme.color.brand.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notification.description,
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⏰ $timeFormatted",
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.brand.primary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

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
                IconButton(onClick = onDelete) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete_24),
                        contentDescription = "Delete",
                        tint = Theme.color.system.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
