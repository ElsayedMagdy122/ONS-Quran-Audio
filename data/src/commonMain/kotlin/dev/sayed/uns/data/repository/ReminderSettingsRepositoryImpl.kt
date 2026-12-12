package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.dao.ReminderDao
import dev.sayed.uns.data.datasources.local.entity.ReminderDbEntity
import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.model.RecurrencePattern
import dev.sayed.uns.model.ReminderType
import dev.sayed.uns.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.map

class ReminderSettingsRepositoryImpl(
    private val reminderDao: ReminderDao
) : ReminderSettingsRepository {

    override fun observeAllReminders(): Flow<List<ReminderConfig>> {
        return reminderDao.getAllReminders()
            .onStart {
                if (reminderDao.getCount() == 0) {
                    seedDefaultReminders()
                }
            }
            .map { list ->
                list.map { entity -> entity.toDomain() }
            }
    }

    private suspend fun seedDefaultReminders() {
        val defaultReminders = listOf(
            ReminderDbEntity(
                title = "سماع قرآن قبل النوم",
                description = "استمع إلى تلاوة هادئة قبل النوم لراحة قلبك",
                hour = 22,
                minute = 0,
                recurrence = RecurrencePattern.DAILY.name,
                isEnabled = true,
                reminderType = null
            ),
            ReminderDbEntity(
                title = "الهدف اليومي",
                description = "حقق هدفك اليومي من الاستماع للقرآن الكريم",
                hour = 12,
                minute = 0,
                recurrence = RecurrencePattern.DAILY.name,
                isEnabled = true,
                reminderType = null
            )
        )
        reminderDao.insertAll(defaultReminders)
    }

    override suspend fun saveReminder(reminder: ReminderConfig): Long {
        val entity = ReminderDbEntity(
            id = reminder.id,
            title = reminder.title,
            description = reminder.description,
            hour = reminder.hour,
            minute = reminder.minute,
            recurrence = reminder.recurrence.name,
            isEnabled = reminder.isEnabled,
            reminderType = reminder.type?.name
        )
        return reminderDao.insert(entity)
    }

    override suspend fun updateReminderEnabled(id: Long, isEnabled: Boolean) {
        reminderDao.updateEnabled(id, isEnabled)
    }

    override suspend fun updateReminderTime(id: Long, hour: Int, minute: Int) {
        reminderDao.updateTime(id, hour, minute)
    }

    override suspend fun updateReminderRecurrence(id: Long, recurrence: RecurrencePattern) {
        reminderDao.updateRecurrence(id, recurrence.name)
    }

    override suspend fun deleteReminder(id: Long) {
        reminderDao.delete(id)
    }

    private fun ReminderDbEntity.toDomain(): ReminderConfig {
        val reminderTypeEnum = reminderType?.let { runCatching { ReminderType.valueOf(it) }.getOrNull() }
        val recurrenceEnum = runCatching { RecurrencePattern.valueOf(recurrence) }.getOrDefault(RecurrencePattern.DAILY)
        return ReminderConfig(
            id = id,
            title = title,
            description = description,
            hour = hour,
            minute = minute,
            recurrence = recurrenceEnum,
            isEnabled = isEnabled,
            type = reminderTypeEnum
        )
    }
}
