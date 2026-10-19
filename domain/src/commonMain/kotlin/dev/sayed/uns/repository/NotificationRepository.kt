package dev.sayed.uns.repository

import dev.sayed.uns.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(): Flow<List<NotificationEntity>>
    suspend fun saveNotification(notification: NotificationEntity): Long
    suspend fun deleteNotification(id: Long)
    suspend fun toggleNotification(id: Long, isEnabled: Boolean)
    suspend fun triggerRandomNotification(title: String, description: String)
}
