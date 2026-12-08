package dev.sayed.uns.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dev.sayed.uns.MainActivity
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.entity.NotificationType
import dev.sayed.uns.repository.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class AppFirebaseMessagingService : FirebaseMessagingService() {

    private val repository: NotificationRepository by inject()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private var lastSoundTimestamp = 0L
        private const val SOUND_THROTTLE_INTERVAL_MS = 15_000L
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val data = remoteMessage.data
        val title = data["title"] ?: remoteMessage.notification?.title ?: "أنُس"
        val body = data["body"] ?: remoteMessage.notification?.body ?: ""
        val typeStr = data["type"] ?: "GENERAL"
        val targetId = data["target_id"]
        val deepLink = data["deep_link"]
        val notificationId = (data["id"]?.toLongOrNull()) ?: System.currentTimeMillis()

        val type = try {
            NotificationType.valueOf(typeStr)
        } catch (_: Throwable) {
            NotificationType.GENERAL
        }

        val notificationEntity = NotificationEntity(
            id = notificationId,
            title = title,
            description = body,
            triggerAtMillis = System.currentTimeMillis(),
            isEnabled = false, // Pure notification (separated from local scheduled alarms)
            isDaily = false,
            type = type,
            targetId = targetId,
            deepLink = deepLink,
            isRead = false,
            createdAt = System.currentTimeMillis()
        )

        serviceScope.launch {
            try {
                repository.saveNotification(notificationEntity)
            } catch (_: Throwable) {
            }
        }

        showSystemNotification(notificationId.hashCode(), title, body, type, targetId, deepLink)
    }

    private fun showSystemNotification(
        notificationId: Int,
        title: String,
        body: String,
        type: NotificationType,
        targetId: String?,
        deepLink: String?
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "uns_app_notifications_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "إشعارات التحديثات والقرّاء",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات القرّاء والراديو وتحديثات تطبيق أنس"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("notification_type", type.name)
            putExtra("target_id", targetId)
            putExtra("deep_link", deepLink)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val currentTime = System.currentTimeMillis()
        val shouldPlaySound = (currentTime - lastSoundTimestamp) > SOUND_THROTTLE_INTERVAL_MS
        if (shouldPlaySound) {
            lastSoundTimestamp = currentTime
        }

        val iconRes = resources.getIdentifier("ic_launcher", "mipmap", packageName).takeIf { it != 0 }
            ?: android.R.drawable.ic_popup_reminder

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        if (!shouldPlaySound) {
            notificationBuilder.setSilent(true)
        }

        val notification = notificationBuilder.build()
        notificationManager.notify(notificationId, notification)
    }
}
