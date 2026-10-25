package dev.sayed.uns.data.notification

import platform.Foundation.*
import platform.UserNotifications.*

actual class AlarmScheduler {

    init {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.requestAuthorizationWithOptions(
            options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
            completionHandler = { _, _ -> }
        )
    }

    actual fun schedule(id: Long, title: String, description: String, triggerAtMillis: Long, isDaily: Boolean) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val identifier = id.toString()

        center.removePendingNotificationRequestsWithIdentifiers(listOf(identifier))

        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(description)
            setSound(UNNotificationSound.defaultSound)
        }

        val trigger: UNNotificationTrigger = if (isDaily) {
            val date = NSDate.dateWithTimeIntervalSince1970(triggerAtMillis.toDouble() / 1000.0)
            val calendar = NSCalendar.currentCalendar
            val components = calendar.components(
                NSCalendarUnitHour or NSCalendarUnitMinute or NSCalendarUnitSecond,
                fromDate = date
            )
            UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
        } else {
            val nowMillis = NSDate().timeIntervalSince1970 * 1000.0
            val intervalSeconds = (triggerAtMillis - nowMillis) / 1000.0
            if (intervalSeconds <= 0) return
            UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(intervalSeconds, repeats = false)
        }

        val request = UNNotificationRequest.requestWithIdentifier(identifier, content, trigger)
        center.addNotificationRequest(request) { error ->
            if (error != null) {
                println("Error scheduling iOS notification: ${error.localizedDescription}")
            }
        }
    }

    actual fun cancel(id: Long) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val identifier = id.toString()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(identifier))
    }
}
