package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.sayed.uns.data.datasources.local.entity.ReminderDbEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders ORDER BY id ASC")
    fun getAllReminders(): Flow<List<ReminderDbEntity>>

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderDbEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderDbEntity>)

    @Update
    suspend fun update(reminder: ReminderDbEntity)

    @Query("UPDATE reminders SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun updateEnabled(id: Long, isEnabled: Boolean)

    @Query("UPDATE reminders SET hour = :hour, minute = :minute WHERE id = :id")
    suspend fun updateTime(id: Long, hour: Int, minute: Int)

    @Query("UPDATE reminders SET recurrence = :recurrence WHERE id = :id")
    suspend fun updateRecurrence(id: Long, recurrence: String)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: Long)
}
