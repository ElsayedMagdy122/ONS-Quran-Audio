package dev.sayed.uns.presentation.screens.notifications

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.entity.NotificationType
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.notifications.model.NotificationFilter
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiState
import dev.sayed.uns.repository.NotificationRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository
) : BaseViewModel<NotificationsUiState, NotificationsUiEffect>(NotificationsUiState()) {

    init {
        observeNotifications()
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(150)
            notificationRepository.getNotifications()
                .map { list -> list.filter { !it.isEnabled } } // Only push / backend notifications
                .onEach { pushList ->
                    val unread = pushList.count { !it.isRead }
                    updateState { state ->
                        val filtered = applyFilter(pushList, state.filter)
                        state.copy(
                            isLoading = false,
                            notifications = pushList,
                            filteredNotifications = filtered,
                            unreadCount = unread
                        )
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    private fun applyFilter(
        list: List<NotificationEntity>,
        filter: NotificationFilter
    ): List<NotificationEntity> {
        return when (filter) {
            NotificationFilter.ALL -> list
            NotificationFilter.UNREAD -> list.filter { !it.isRead }
        }
    }

    fun onFilterSelected(filter: NotificationFilter) {
        updateState { state ->
            val filtered = applyFilter(state.notifications, filter)
            state.copy(filter = filter, filteredNotifications = filtered)
        }
    }

    fun onNotificationClick(notification: NotificationEntity) {
        viewModelScope.launch {
            if (!notification.isRead) {
                notificationRepository.markAsRead(notification.id)
            }
            when (notification.type) {
                NotificationType.NEW_RECITER -> {
                    notification.targetId?.let { reciterId ->
                        sendEffect(NotificationsUiEffect.NavigateToReciter(reciterId))
                    }
                }
                NotificationType.NEW_RADIO -> {
                    sendEffect(NotificationsUiEffect.NavigateToRadio)
                }
                NotificationType.APP_UPDATE -> {
                    val url = notification.deepLink ?: "https://play.google.com/store/apps/details?id=dev.sayed.uns"
                    sendEffect(NotificationsUiEffect.NavigateToUrl(url))
                }
                NotificationType.GENERAL -> {
                    notification.deepLink?.let { url ->
                        sendEffect(NotificationsUiEffect.NavigateToUrl(url))
                    }
                }
            }
        }
    }

    fun onMarkAllAsReadClick() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead()
            sendEffect(NotificationsUiEffect.ShowSnackbar("تم تحديد جميع الإشعارات كمقروءة"))
        }
    }

    fun onClearAllClick() {
        viewModelScope.launch {
            // Delete only backend notifications
            screenState.value.notifications.forEach { notif ->
                notificationRepository.deleteNotification(notif.id)
            }
            sendEffect(NotificationsUiEffect.ShowSnackbar("تم مسح جميع الإشعارات"))
        }
    }

    fun onDeleteNotification(id: Long) {
        viewModelScope.launch {
            try {
                notificationRepository.deleteNotification(id)
                sendEffect(NotificationsUiEffect.ShowSnackbar("تم حذف الإشعار"))
            } catch (e: Exception) {
                sendEffect(NotificationsUiEffect.ShowSnackbar("فشل حذف الإشعار"))
            }
        }
    }

    fun onBackClick() {
        sendEffect(NotificationsUiEffect.NavigateBack)
    }
}
