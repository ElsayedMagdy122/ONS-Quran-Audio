package dev.sayed.uns.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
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

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            rescheduleAllAlarms(context)
            return
        }

        val id = intent.getLongExtra("EXTRA_NOTIFICATION_ID", -1L)
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "تنبيه"
        val description = intent.getStringExtra("EXTRA_DESCRIPTION") ?: ""
        val isDaily = intent.getBooleanExtra("EXTRA_IS_DAILY", false)

        showNotification(context, id.toInt(), title, description)

        if (!isDaily && id != -1L) {
            scope.launch {
                try {
                    database.notificationDao().updateNotificationEnabled(id, false)
                } catch (_: Exception) {}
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

        notificationManager.notify(id, builder.build())
    }

    private fun rescheduleAllAlarms(context: Context) {
        scope.launch {
            try {
                val scheduler = AlarmScheduler(context)
                val enabledNotifications = database.notificationDao().getEnabledNotifications()
                val currentTime = System.currentTimeMillis()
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
                e.printStackTrace()
            }
        }
    }
}
