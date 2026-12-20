package dev.sayed.uns.repository

import dev.sayed.uns.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(): Flow<List<NotificationEntity>>
    fun getUnreadCount(): Flow<Int>
    suspend fun saveNotification(notification: NotificationEntity): Long
    suspend fun deleteNotification(id: Long)
    suspend fun toggleNotification(id: Long, isEnabled: Boolean)
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun clearAll()
    suspend fun triggerRandomNotification(title: String, description: String)
}
