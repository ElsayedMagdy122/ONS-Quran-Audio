package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.dao.NotificationDao
import dev.sayed.uns.data.datasources.local.entity.NotificationDbEntity
import dev.sayed.uns.data.notification.AlarmScheduler
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.entity.NotificationType
import dev.sayed.uns.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationRepositoryImpl(
    private val notificationDao: NotificationDao,
    private val alarmScheduler: AlarmScheduler
) : NotificationRepository {

    override fun getNotifications(): Flow<List<NotificationEntity>> {
        return notificationDao.getAllNotifications().map { list ->
            list.map { dbEntity ->
                val type = try {
                    NotificationType.valueOf(dbEntity.type)
                } catch (_: Throwable) {
                    NotificationType.GENERAL
                }
                NotificationEntity(
                    id = dbEntity.id,
                    title = dbEntity.title,
                    description = dbEntity.description,
                    triggerAtMillis = dbEntity.triggerAtMillis,
                    isEnabled = dbEntity.isEnabled,
                    isDaily = dbEntity.isDaily,
                    type = type,
                    targetId = dbEntity.targetId,
                    deepLink = dbEntity.deepLink,
                    isRead = dbEntity.isRead,
                    createdAt = if (dbEntity.createdAt != 0L) dbEntity.createdAt else dbEntity.triggerAtMillis
                )
            }
        }
    }

    override fun getUnreadCount(): Flow<Int> {
        return notificationDao.getUnreadNotificationsCount()
    }

    override suspend fun saveNotification(notification: NotificationEntity): Long {
        val created = if (notification.createdAt != 0L) notification.createdAt else getCurrentTimeMillis()
        val dbEntity = NotificationDbEntity(
            id = notification.id,
            title = notification.title,
            description = notification.description,
            triggerAtMillis = notification.triggerAtMillis,
            isEnabled = notification.isEnabled,
            isDaily = notification.isDaily,
            type = notification.type.name,
            targetId = notification.targetId,
            deepLink = notification.deepLink,
            isRead = notification.isRead,
            createdAt = created
        )
        val id = notificationDao.insertNotification(dbEntity)
        val savedId = if (notification.id == 0L) id else notification.id

        if (notification.isEnabled && (notification.isDaily || notification.triggerAtMillis > getCurrentTimeMillis())) {
            alarmScheduler.schedule(savedId, notification.title, notification.description, notification.triggerAtMillis, notification.isDaily)
        } else {
            alarmScheduler.cancel(savedId)
        }
        return savedId
    }

    override suspend fun deleteNotification(id: Long) {
        alarmScheduler.cancel(id)
        notificationDao.deleteNotification(id)
    }

    override suspend fun markAsRead(id: Long) {
        notificationDao.markAsRead(id)
    }

    override suspend fun markAllAsRead() {
        notificationDao.markAllAsRead()
    }

    override suspend fun clearAll() {
        notificationDao.clearAll()
    }

    override suspend fun toggleNotification(id: Long, isEnabled: Boolean) {
        notificationDao.updateNotificationEnabled(id, isEnabled)
        val dbEntity = notificationDao.getNotificationById(id)
        if (dbEntity != null) {
            if (isEnabled && (dbEntity.isDaily || dbEntity.triggerAtMillis > getCurrentTimeMillis())) {
                alarmScheduler.schedule(dbEntity.id, dbEntity.title, dbEntity.description, dbEntity.triggerAtMillis, dbEntity.isDaily)
            } else {
                alarmScheduler.cancel(dbEntity.id)
            }
        }
    }

    override suspend fun triggerRandomNotification(title: String, description: String) {
        val id = getCurrentTimeMillis()
        alarmScheduler.schedule(id, title, description, getCurrentTimeMillis() + 1000L, false)
    }
}
