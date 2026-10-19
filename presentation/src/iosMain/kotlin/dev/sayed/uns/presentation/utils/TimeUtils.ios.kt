package dev.sayed.uns.presentation.utils

import platform.Foundation.*

actual fun getCurrentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun calculateTargetTriggerTime(hour: Int, minute: Int): Long {
    val now = getCurrentTimeMillis()
    val millisPerDay = 24L * 60L * 60L * 1000L
    val millisPerHour = 60L * 60L * 1000L
    val millisPerMinute = 60L * 1000L

    val dayTime = now % millisPerDay
    val targetToday = now - dayTime + (hour * millisPerHour) + (minute * millisPerMinute)
    return if (targetToday <= now) {
        targetToday + millisPerDay
    } else {
        targetToday
    }
}
