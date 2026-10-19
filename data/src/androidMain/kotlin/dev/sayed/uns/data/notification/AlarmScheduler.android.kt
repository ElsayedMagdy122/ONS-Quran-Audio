package dev.sayed.uns.data.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

actual class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        private const val TAG = "UNS_AlarmScheduler"
    }

    @SuppressLint("ScheduleExactAlarm")
    actual fun schedule(id: Long, title: String, description: String, triggerAtMillis: Long, isDaily: Boolean) {
        val currentTime = System.currentTimeMillis()
        Log.d(TAG, "Scheduling alarm -> ID: $id, Title: '$title', TriggerAt: $triggerAtMillis, CurrentTime: $currentTime, IsDaily: $isDaily")

        if (!isDaily && triggerAtMillis <= currentTime) {
            Log.w(TAG, "Skipping alarm scheduling: trigger time is in the past!")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Exact alarm permission not granted! Falling back to inexact/allow while idle.")
            }
        }

        // Safe RequestCode generation avoiding Long-to-Int overflow & collision
        val requestCode = (id % Int.MAX_VALUE).toInt()

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("EXTRA_NOTIFICATION_ID", id)
            putExtra("EXTRA_TITLE", title)
            putExtra("EXTRA_DESCRIPTION", description)
            putExtra("EXTRA_IS_DAILY", isDaily)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (isDaily) {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
                Log.d(TAG, "Successfully scheduled REPEATING daily alarm for ID: $id at $triggerAtMillis")
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                    Log.d(TAG, "Successfully scheduled inexact alarm while idle for ID: $id at $triggerAtMillis")
                } else {
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, pendingIntent)
                    alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                    Log.d(TAG, "Successfully scheduled exact AlarmClock for ID: $id at $triggerAtMillis")
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while scheduling exact alarm: ${e.message}", e)
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                Log.d(TAG, "Fallback successful: scheduled setAndAllowWhileIdle for ID: $id")
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Fallback scheduling also failed: ${fallbackEx.message}", fallbackEx)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm for ID: $id", e)
        }
    }

    actual fun cancel(id: Long) {
        val requestCode = (id % Int.MAX_VALUE).toInt()
        Log.d(TAG, "Cancelling alarm for ID: $id (requestCode: $requestCode)")
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
