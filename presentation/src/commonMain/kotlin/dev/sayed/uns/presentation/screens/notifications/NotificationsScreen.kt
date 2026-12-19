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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.OutlinedButton
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Snackbar
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.entity.NotificationType
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.notifications.model.NotificationFilter
import dev.sayed.uns.presentation.screens.notifications.model.NotificationMessage
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.cancel
import uns.presentation.generated.resources.delete
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_quran_24
import uns.presentation.generated.resources.ic_trash
import uns.presentation.generated.resources.img_scheduling_notifications_dark
import uns.presentation.generated.resources.img_scheduling_notifications_light
import uns.presentation.generated.resources.notification_deleted
import uns.presentation.generated.resources.notification_delete_failed
import uns.presentation.generated.resources.notifications_clear_all
import uns.presentation.generated.resources.notifications_clear_all_desc
import uns.presentation.generated.resources.notifications_clear_all_title
import uns.presentation.generated.resources.notifications_cleared_all
import uns.presentation.generated.resources.notifications_delete_desc
import uns.presentation.generated.resources.notifications_delete_title
import uns.presentation.generated.resources.notifications_empty_desc
import uns.presentation.generated.resources.notifications_empty_title
import uns.presentation.generated.resources.notifications_filter_all
import uns.presentation.generated.resources.notifications_filter_unread
import uns.presentation.generated.resources.notifications_inbox_title
import uns.presentation.generated.resources.notifications_mark_all_read
import uns.presentation.generated.resources.notifications_marked_all_read
import uns.presentation.generated.resources.notifications_unread_empty_desc
import uns.presentation.generated.resources.notifications_unread_empty_title
import uns.presentation.generated.resources.time_days_ago
import uns.presentation.generated.resources.time_hours_ago
import uns.presentation.generated.resources.time_just_now
import uns.presentation.generated.resources.time_minutes_ago

@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val uriHandler = LocalUriHandler.current

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteNotification by remember { mutableStateOf<NotificationEntity?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    val markedAllReadMsg = stringResource(Res.string.notifications_marked_all_read)
    val clearedAllMsg = stringResource(Res.string.notifications_cleared_all)
    val deletedMsg = stringResource(Res.string.notification_deleted)
    val deleteFailedMsg = stringResource(Res.string.notification_delete_failed)

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            delay(3000L)
            snackbarMessage = null
        }
    }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is NotificationsUiEffect.ShowMessage -> {
                snackbarMessage = when (effect.message) {
                    NotificationMessage.MARKED_ALL_READ -> markedAllReadMsg
                    NotificationMessage.CLEARED_ALL -> clearedAllMsg
                    NotificationMessage.DELETED -> deletedMsg
                    NotificationMessage.DELETE_FAILED -> deleteFailedMsg
                }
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

    val destructiveColor = Theme.color.system.onErrorContainer

    Scaffold(
        fullScreen = true,
        backgroundColor = Theme.color.surfaces.surface,
        topBar = {
            AppBar(
                onBackClick = { viewModel.onBackClick() },
                title = stringResource(Res.string.notifications_inbox_title),
                actions = if (state.notifications.isNotEmpty()) {
                    {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showClearAllDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_trash),
                                contentDescription = stringResource(Res.string.notifications_clear_all),
                                tint = destructiveColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else null
            )
        },
        snackbar = {
            Snackbar(message = snackbarMessage)
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.color.surfaces.surface)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NotificationFilterButton(
                    text = stringResource(Res.string.notifications_filter_all, state.notifications.size),
                    isSelected = state.filter == NotificationFilter.ALL,
                    onClick = { viewModel.onFilterSelected(NotificationFilter.ALL) },
                    modifier = Modifier.weight(1f)
                )
                NotificationFilterButton(
                    text = stringResource(Res.string.notifications_filter_unread, state.unreadCount),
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
                        CircularProgressIndicator()
                    }
                } else if (state.filteredNotifications.isEmpty()) {
                    val isUnreadFilter = state.filter == NotificationFilter.UNREAD
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessage(
                            imageDrawable = if (Theme.isDark) {
                                Res.drawable.img_scheduling_notifications_dark
                            } else {
                                Res.drawable.img_scheduling_notifications_light
                            },
                            title = if (isUnreadFilter && state.notifications.isNotEmpty()) {
                                stringResource(Res.string.notifications_unread_empty_title)
                            } else {
                                stringResource(Res.string.notifications_empty_title)
                            },
                            description = if (isUnreadFilter && state.notifications.isNotEmpty()) {
                                stringResource(Res.string.notifications_unread_empty_desc)
                            } else {
                                stringResource(Res.string.notifications_empty_desc)
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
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
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(destructiveColor)
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_trash),
                                            contentDescription = stringResource(Res.string.delete),
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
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

            // Single calm bottom primary action when unread items exist
            if (state.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                ) {
                    Button(
                        text = stringResource(Res.string.notifications_mark_all_read),
                        onClick = { viewModel.onMarkAllAsReadClick() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Delete item confirmation Bottom Sheet
        val itemToDelete = pendingDeleteNotification
        if (itemToDelete != null) {
            DestructiveConfirmBottomSheet(
                title = stringResource(Res.string.notifications_delete_title),
                description = stringResource(Res.string.notifications_delete_desc),
                confirmText = stringResource(Res.string.delete),
                cancelText = stringResource(Res.string.cancel),
                destructiveColor = destructiveColor,
                onConfirm = {
                    viewModel.onDeleteNotification(itemToDelete.id)
                    pendingDeleteNotification = null
                },
                onDismiss = { pendingDeleteNotification = null }
            )
        }

        // Clear all confirmation Bottom Sheet
        if (showClearAllDialog) {
            DestructiveConfirmBottomSheet(
                title = stringResource(Res.string.notifications_clear_all_title),
                description = stringResource(Res.string.notifications_clear_all_desc),
                confirmText = stringResource(Res.string.notifications_clear_all),
                cancelText = stringResource(Res.string.cancel),
                destructiveColor = destructiveColor,
                onConfirm = {
                    viewModel.onClearAllClick()
                    showClearAllDialog = false
                },
                onDismiss = { showClearAllDialog = false }
            )
        }
    }
}

@Composable
internal fun DestructiveConfirmBottomSheet(
    title: String,
    description: String,
    confirmText: String,
    cancelText: String,
    destructiveColor: Color,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = true,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = description,
                style = Theme.textStyle.body.mediumMedium14,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    text = cancelText,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    containerColor = destructiveColor,
                    contentColor = Color.White
                )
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
    val backgroundColor = if (isSelected) {
        Theme.color.brand.primary
    } else {
        Theme.color.surfaces.surfaceContainer
    }
    val borderColor = if (isSelected) {
        Theme.color.brand.primary
    } else {
        Theme.color.surfaces.onSurfaceAt3
    }
    val textColor = if (isSelected) {
        Theme.color.brand.onPrimary
    } else {
        Theme.color.surfaces.onSurface
    }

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
            style = if (isSelected) {
                Theme.textStyle.title.largeBold14
            } else {
                Theme.textStyle.title.mediumMedium14
            },
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
        NotificationType.NEW_RECITER -> Theme.color.system.success
        NotificationType.NEW_RADIO -> Theme.color.brand.primary
        NotificationType.APP_UPDATE -> Theme.color.warning.warning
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
        Theme.color.surfaces.surfaceVariant.copy(alpha = 0.35f)
    }

    val borderColor = if (!notification.isRead) {
        Theme.color.brand.primary.copy(alpha = 0.22f)
    } else {
        Theme.color.surfaces.onSurfaceAt3
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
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
                    .background(typeIconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconResource),
                    contentDescription = null,
                    tint = typeIconColor,
                    modifier = Modifier.size(20.dp)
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
                        style = if (!notification.isRead) {
                            Theme.textStyle.title.largeBold14
                        } else {
                            Theme.textStyle.title.mediumMedium14
                        },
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
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_trash),
                    contentDescription = stringResource(Res.string.delete),
                    tint = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun formatTimeAgo(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val now = getCurrentTimeMillis()
    val diffInSeconds = ((now - timestamp) / 1000L).coerceAtLeast(0L)
    return when {
        diffInSeconds < 60L -> stringResource(Res.string.time_just_now)
        diffInSeconds < 3600L -> stringResource(Res.string.time_minutes_ago, diffInSeconds / 60L)
        diffInSeconds < 86400L -> stringResource(Res.string.time_hours_ago, diffInSeconds / 3600L)
        else -> stringResource(Res.string.time_days_ago, diffInSeconds / 86400L)
    }
}
