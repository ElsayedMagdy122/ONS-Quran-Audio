package dev.sayed.uns.presentation.screens.reminders

import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.model.RecurrencePattern
import dev.sayed.uns.model.ReminderType
import org.jetbrains.compose.resources.DrawableResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.ic_quran_24
import uns.presentation.generated.resources.ic_history_24
import uns.presentation.generated.resources.ic_calender

fun getReminderTitle(config: ReminderConfig): String {
    return when (config.type) {
        ReminderType.MORNING_AZKAR -> "أذكار الصباح"
        ReminderType.EVENING_AZKAR -> "أذكار المساء"
        ReminderType.FRIDAY_SUNNAN -> "سنن الجمعة"
        ReminderType.DAILY_WORD -> "الورد القرآني اليومي"
        null -> config.title
    }
}

fun getReminderIcon(config: ReminderConfig): DrawableResource {
    return when (config.type) {
        ReminderType.MORNING_AZKAR -> Res.drawable.ic_notifications
        ReminderType.EVENING_AZKAR -> Res.drawable.ic_history_24
        ReminderType.FRIDAY_SUNNAN -> Res.drawable.ic_calender
        ReminderType.DAILY_WORD -> Res.drawable.ic_quran_24
        null -> Res.drawable.ic_notifications
    }
}

fun getRecurrenceText(recurrence: RecurrencePattern): String = when (recurrence) {
    RecurrencePattern.DAILY -> "كل يوم"
    RecurrencePattern.WEEKLY_THURSDAY -> "كل خميس"
    RecurrencePattern.WEEKLY -> "كل أسبوع"
    RecurrencePattern.ONCE -> "مرة واحدة"
}
