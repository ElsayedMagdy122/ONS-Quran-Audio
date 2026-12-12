package dev.sayed.uns.presentation.screens.notifications

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.entity.NotificationType
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.notifications.model.NotificationFilter
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_delete_24
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_quran_24
import uns.presentation.generated.resources.img_scheduling_notifications_dark
import uns.presentation.generated.resources.img_scheduling_notifications_light
import uns.presentation.generated.resources.notifications

@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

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
                title = stringResource(Res.string.notifications)
            )
        },
        containerColor = Theme.color.surfaces.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Theme.color.surfaces.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filter Buttons Row (using button style like guest / outlined button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NotificationFilterButton(
                    text = "الكل (${state.notifications.size})",
                    isSelected = state.filter == NotificationFilter.ALL,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.ALL) },
                    modifier = Modifier.weight(1f)
                )
                NotificationFilterButton(
                    text = "غير مقروء (${state.unreadCount})",
                    isSelected = state.filter == NotificationFilter.UNREAD,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.UNREAD) },
                    modifier = Modifier.weight(1f)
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
                            title = "لا توجد إشعارات حالياً",
                            description = "ستصلك الإشعارات الجديدة فور إضافتها"
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.filteredNotifications, key = { it.id }) { notification ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { dismissValue ->
                                    if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                        pendingDeleteNotification = notification
                                        false
                                    } else false
                                }
                            )

                            SwipeToDismissBox(
                                modifier = Modifier.animateItem(),
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                enableDismissFromEndToStart = true,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Theme.color.system.error)
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_delete_24),
                                            contentDescription = "حذف",
                                            tint = Color.White
                                        )
                                    }
                                }
                            ) {
                                NotificationItemCard(
                                    notification = notification,
                                    onClick = { viewModel.onNotificationClick(notification) },
                                    onDelete = { pendingDeleteNotification = notification }
                                )
                            }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.unreadCount > 0) {
                        Button(
                            text = "تحديد الكل كمقروء",
                            onClick = { viewModel.onMarkAllAsReadClick() },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = Theme.color.brand.primary,
                            contentColor = Theme.color.brand.onPrimary
                        )
                    }

                    // Outlined button style for clearing all notifications
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(width = 1.dp, color = Theme.color.system.error.copy(alpha = 0.5f), shape = RoundedCornerShape(24.dp))
                            .background(Color.Transparent)
                            .clickable { showClearAllDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "مسح جميع الإشعارات",
                            style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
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
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .clickable { pendingDeleteNotification = null },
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
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .clickable {
                                    viewModel.onDeleteNotification(itemToDelete.id)
                                    pendingDeleteNotification = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "حذف",
                                style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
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
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .clickable { showClearAllDialog = false },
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
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .clickable {
                                    viewModel.onClearAllClick()
                                    showClearAllDialog = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مسح الكل",
                                style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationFilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) Theme.color.brand.primary else Color.Transparent
    val borderColor = if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.onSurface.copy(alpha = 0.12f)
    val textColor = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(22.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = Theme.textStyle.title.mediumMedium14,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun NotificationItemCard(
    notification: NotificationEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val typeIconColor = when (notification.type) {
        NotificationType.NEW_RECITER -> Color(0xFF10B981) // Green
        NotificationType.NEW_RADIO -> Color(0xFF3B82F6)   // Blue
        NotificationType.APP_UPDATE -> Color(0xFFF59E0B)  // Orange
        NotificationType.GENERAL -> Theme.color.brand.primary
    }

    val iconResource = when (notification.type) {
        NotificationType.NEW_RECITER -> Res.drawable.ic_quran_24
        NotificationType.NEW_RADIO -> Res.drawable.ic_play_24
        NotificationType.APP_UPDATE -> Res.drawable.ic_download_24
        NotificationType.GENERAL -> Res.drawable.ic_notifications
    }

    val backgroundColor = if (!notification.isRead) {
        Theme.color.surfaces.surfaceContainer
    } else {
        Theme.color.surfaces.surfaceVariant.copy(alpha = 0.3f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Type Icon Container
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(typeIconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconResource),
                    contentDescription = null,
                    tint = typeIconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = Theme.textStyle.title.mediumMedium14,
                        fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.SemiBold,
                        color = Theme.color.surfaces.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Theme.color.brand.primary)
                        )
                    }
                }

                if (notification.description.isNotBlank()) {
                    Text(
                        text = notification.description,
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = formatTimeAgo(notification.createdAt),
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val now = getCurrentTimeMillis()
    val diffInSeconds = (now - timestamp) / 1000L
    return when {
        diffInSeconds < 60L -> "الآن"
        diffInSeconds < 3600L -> "منذ ${diffInSeconds / 60L} دقيقة"
        diffInSeconds < 86400L -> "منذ ${diffInSeconds / 3600L} ساعة"
        else -> "منذ ${diffInSeconds / 86400L} يوم"
    }
}
