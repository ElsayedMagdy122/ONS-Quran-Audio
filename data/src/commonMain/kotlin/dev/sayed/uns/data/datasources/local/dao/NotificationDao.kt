package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.datasources.local.entity.NotificationDbEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY triggerAtMillis ASC")
    fun getAllNotifications(): Flow<List<NotificationDbEntity>>

    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun getNotificationById(id: Long): NotificationDbEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationDbEntity): Long

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    @Query("UPDATE notifications SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun updateNotificationEnabled(id: Long, isEnabled: Boolean)

    @Query("SELECT * FROM notifications WHERE isEnabled = 1")
    suspend fun getEnabledNotifications(): List<NotificationDbEntity>
}
