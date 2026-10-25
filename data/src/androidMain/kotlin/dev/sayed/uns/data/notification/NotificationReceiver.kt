package dev.sayed.uns.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import dev.sayed.uns.data.datasources.local.UnsDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class NotificationReceiver : BroadcastReceiver(), KoinComponent {

    private val database: UnsDatabase by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "UNS_NotificationReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d(TAG, "onReceive triggered with action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            Log.i(TAG, "System broadcast received ($action). Rescheduling active alarms...")
            rescheduleAllAlarms(context)
            return
        }

        val id = intent.getLongExtra("EXTRA_NOTIFICATION_ID", -1L)
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "تنبيه"
        val description = intent.getStringExtra("EXTRA_DESCRIPTION") ?: ""
        val isDaily = intent.getBooleanExtra("EXTRA_IS_DAILY", false)

        Log.d(TAG, "Alarm fired -> ID: $id, Title: '$title', Desc: '$description', IsDaily: $isDaily")

        showNotification(context, id.toInt(), title, description)

        if (!isDaily && id != -1L) {
            scope.launch {
                try {
                    database.notificationDao().updateNotificationEnabled(id, false)
                    Log.d(TAG, "One-time notification ID: $id disabled in DB.")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to disable one-time notification ID: $id in DB", e)
                }
            }
        }
    }

    private fun showNotification(context: Context, id: Int, title: String, description: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "uns_notifications_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "إشعارات التنبيهات",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = "إشعارات المواعيد والتنبيهات المخصصة"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val iconRes = context.resources.getIdentifier("ic_launcher", "mipmap", context.packageName).takeIf { it != 0 }
            ?: android.R.drawable.ic_dialog_info

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(description)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        try {
            notificationManager.notify(id, builder.build())
            Log.d(TAG, "Notification successfully displayed for ID: $id")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for ID: $id", e)
        }
    }

    private fun rescheduleAllAlarms(context: Context) {
        scope.launch {
            try {
                val scheduler = AlarmScheduler(context)
                val enabledNotifications = database.notificationDao().getEnabledNotifications()
                val currentTime = System.currentTimeMillis()
                Log.d(TAG, "Found ${enabledNotifications.size} enabled notifications to reschedule.")
                for (notification in enabledNotifications) {
                    if (notification.isDaily || notification.triggerAtMillis > currentTime) {
                        scheduler.schedule(
                            notification.id,
                            notification.title,
                            notification.description,
                            notification.triggerAtMillis,
                            notification.isDaily
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during rescheduling all alarms", e)
            }
        }
    }
}
