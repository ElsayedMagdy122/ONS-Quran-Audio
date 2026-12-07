package dev.sayed.uns.data.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dev.sayed.uns.data.datasources.local.dao.DownloadedTrackDao
import dev.sayed.uns.data.datasources.local.entity.DownloadedTrackEntity
import dev.sayed.uns.data.mapper.toDomain
import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.exception.DownloadException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import java.io.File
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

class DownloadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadedTrackDao: DownloadedTrackDao by inject()

    private val activeDownloadJobs = ConcurrentHashMap<String, Job>()
    private val notificationManager by lazy {
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    companion object {
        const val CHANNEL_ID = "uns_download_channel"

        const val ACTION_START_DOWNLOAD = "dev.sayed.uns.download.START"
        const val ACTION_PAUSE_DOWNLOAD = "dev.sayed.uns.download.PAUSE"
        const val ACTION_RESUME_DOWNLOAD = "dev.sayed.uns.download.RESUME"
        const val ACTION_CANCEL_DOWNLOAD = "dev.sayed.uns.download.CANCEL"

        const val EXTRA_TRACK_ID = "extra_track_id"

        private val _currentDownloads = MutableStateFlow<Map<String, DownloadedTrack>>(emptyMap())
        val currentDownloads: StateFlow<Map<String, DownloadedTrack>> = _currentDownloads.asStateFlow()

        fun startDownloadIntent(context: Context, trackId: String): Intent {
            return Intent(context, DownloadService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_TRACK_ID, trackId)
            }
        }

        fun pauseDownloadIntent(context: Context, trackId: String): Intent {
            return Intent(context, DownloadService::class.java).apply {
                action = ACTION_PAUSE_DOWNLOAD
                putExtra(EXTRA_TRACK_ID, trackId)
            }
        }

        fun resumeDownloadIntent(context: Context, trackId: String): Intent {
            return Intent(context, DownloadService::class.java).apply {
                action = ACTION_RESUME_DOWNLOAD
                putExtra(EXTRA_TRACK_ID, trackId)
            }
        }

        fun cancelDownloadIntent(context: Context, trackId: String): Intent {
            return Intent(context, DownloadService::class.java).apply {
                action = ACTION_CANCEL_DOWNLOAD
                putExtra(EXTRA_TRACK_ID, trackId)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY
        val trackId = intent.getStringExtra(EXTRA_TRACK_ID) ?: return START_NOT_STICKY

        when (action) {
            ACTION_START_DOWNLOAD, ACTION_RESUME_DOWNLOAD -> {
                startOrResumeDownload(trackId)
            }
            ACTION_PAUSE_DOWNLOAD -> {
                pauseDownload(trackId)
            }
            ACTION_CANCEL_DOWNLOAD -> {
                cancelDownload(trackId)
            }
        }

        return START_NOT_STICKY
    }

    private fun startOrResumeDownload(trackId: String) {
        if (activeDownloadJobs[trackId]?.isActive == true) return

        val notificationId = trackId.hashCode()
        val initialNotification = buildForegroundNotification("جاري التحميل...", 0, trackId, notificationId, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(notificationId, initialNotification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(notificationId, initialNotification)
        }

        val job = serviceScope.launch {
            val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId) ?: return@launch
            val targetFile = File(entity.localFilePath)
            val parentDir = targetFile.parentFile
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs()
            }

            var downloadedBytes = if (targetFile.exists()) targetFile.length() else 0L

            downloadedTrackDao.markResumed(trackId)
            updateMemoryState(entity, DownloadStatus.DOWNLOADING, (entity.progressPercent).coerceAtLeast(0))

            showInitialNotification(entity, notificationId)

            var connection: HttpURLConnection? = null
            var randomAccessFile: RandomAccessFile? = null

            try {
                val url = URL(entity.audioUrl)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                    if (downloadedBytes > 0) {
                        setRequestProperty("Range", "bytes=$downloadedBytes-")
                    }
                }

                connection.connect()
                val responseCode = connection.responseCode

                val totalLength = if (responseCode == HttpURLConnection.HTTP_PARTIAL) {
                    val contentLength = connection.contentLengthLong
                    if (contentLength > 0) downloadedBytes + contentLength else entity.fileSizeBytes
                } else if (responseCode == HttpURLConnection.HTTP_OK) {
                    downloadedBytes = 0L
                    connection.contentLengthLong
                } else {
                    throw DownloadException.DownloadIoException("HTTP error $responseCode from server")
                }

                val freeSpace = parentDir?.usableSpace ?: Long.MAX_VALUE
                val remainingBytes = if (totalLength > 0) totalLength - downloadedBytes else 0L
                if (remainingBytes > 0 && freeSpace < remainingBytes + (10 * 1024 * 1024)) {
                    throw DownloadException.InsufficientStorageException(remainingBytes, freeSpace)
                }

                randomAccessFile = RandomAccessFile(targetFile, "rw")
                randomAccessFile.seek(downloadedBytes)

                val inputStream = connection.inputStream
                val buffer = ByteArray(8 * 1024)
                var bytesRead: Int
                var lastProgressUpdate = System.currentTimeMillis()
                var lastSavedProgress = (entity.progressPercent).coerceAtLeast(0)

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    if (!isActive) break

                    randomAccessFile.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead

                    val now = System.currentTimeMillis()
                    if (now - lastProgressUpdate > 500 && totalLength > 0) {
                        lastProgressUpdate = now
                        val progress = ((downloadedBytes * 100) / totalLength).toInt().coerceIn(0, 99)
                        if (progress >= lastSavedProgress + 10) {
                            lastSavedProgress = progress
                            downloadedTrackDao.updateProgress(trackId, progress, DownloadStatus.DOWNLOADING.name)
                        }
                        updateMemoryState(entity, DownloadStatus.DOWNLOADING, progress)
                        updateNotification(entity.title, progress, trackId, notificationId)
                    }
                }

                if (isActive) {
                    val finalSize = targetFile.length()
                    val completedAt = System.currentTimeMillis()
                    downloadedTrackDao.markCompleted(trackId, finalSize, completedAt)
                    updateMemoryState(entity, DownloadStatus.COMPLETED, 100)
                    notificationManager.cancel(notificationId)
                    showCompletionNotification(entity.title)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    // Intentionally cancelled or paused
                } else {
                    val isNetworkError = e is java.io.IOException ||
                            e is java.net.SocketException ||
                            e is java.net.UnknownHostException ||
                            e is java.net.SocketTimeoutException ||
                            e is DownloadException.DownloadIoException

                    if (isNetworkError) {
                        downloadedTrackDao.markPaused(trackId)
                        val lastProgress = if (entity.fileSizeBytes > 0) {
                            (targetFile.length() * 100 / entity.fileSizeBytes).toInt().coerceIn(0, 99)
                        } else 0
                        updateMemoryState(entity, DownloadStatus.PAUSED, lastProgress)
                        updatePausedNotification(entity.title, lastProgress, trackId, notificationId, "انقطع الاتصال. تم الإيقاف المؤقت.")
                    } else {
                        downloadedTrackDao.markFailed(trackId, e.message ?: "فشل التحميل")
                        updateMemoryState(entity, DownloadStatus.FAILED, 0)
                        notificationManager.cancel(notificationId)
                    }
                }
            } finally {
                try { randomAccessFile?.close() } catch (_: Exception) {}
                try { connection?.disconnect() } catch (_: Exception) {}
                activeDownloadJobs.remove(trackId)
                checkIfShouldStop()
            }
        }

        activeDownloadJobs[trackId] = job
    }

    private fun pauseDownload(trackId: String) {
        activeDownloadJobs[trackId]?.cancel()
        activeDownloadJobs.remove(trackId)
        serviceScope.launch {
            val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId)
            if (entity != null) {
                downloadedTrackDao.markPaused(trackId)
                val current = _currentDownloads.value[trackId]
                val progress = current?.progressPercent ?: entity.progressPercent
                updateMemoryState(entity, DownloadStatus.PAUSED, progress)
                updatePausedNotification(entity.title, progress, trackId, trackId.hashCode(), "متوقف مؤقتاً ($progress%)")
            }
            checkIfShouldStop()
        }
    }

    private fun cancelDownload(trackId: String) {
        activeDownloadJobs[trackId]?.cancel()
        activeDownloadJobs.remove(trackId)
        serviceScope.launch {
            val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId)
            if (entity != null) {
                val file = File(entity.localFilePath)
                if (file.exists()) {
                    file.delete()
                }
            }
            downloadedTrackDao.deleteDownload(trackId)
            _currentDownloads.value = _currentDownloads.value - trackId
            notificationManager.cancel(trackId.hashCode())
            checkIfShouldStop()
        }
    }

    private fun updateMemoryState(entity: DownloadedTrackEntity, status: DownloadStatus, progress: Int) {
        val domain = entity.toDomain()
        val map = _currentDownloads.value.toMutableMap()
        val current = map[domain.trackId] ?: domain
        map[domain.trackId] = current.copy(status = status, progressPercent = progress)
        _currentDownloads.value = map
    }

    private fun checkIfShouldStop() {
        if (activeDownloadJobs.isEmpty()) {
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تحميل التلاوات",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إظهار تقدم تحميل السور والتلاوات"
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showInitialNotification(entity: DownloadedTrackEntity, notificationId: Int) {
        val notification = buildForegroundNotification(entity.title, 0, entity.trackId, notificationId, isPaused = false)
        notificationManager.notify(notificationId, notification)
    }

    private fun buildForegroundNotification(
        title: String,
        progress: Int,
        trackId: String,
        notificationId: Int,
        isPaused: Boolean = false,
        statusSubText: String? = null
    ): Notification {
        val smallIconRes = try {
            val resId = resources.getIdentifier("ic_launcher_foreground", "drawable", packageName)
            if (resId != 0) resId else android.R.drawable.stat_sys_download
        } catch (_: Exception) {
            android.R.drawable.stat_sys_download
        }

        val contentText = statusSubText ?: if (isPaused) {
            "متوقف مؤقتاً ($progress%)"
        } else if (progress > 0) {
            "جاري التحميل $progress%"
        } else {
            "جاري تجهيز التحميل…"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSmallIcon(smallIconRes)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setProgress(100, progress, progress == 0 && !isPaused)
            .setOngoing(!isPaused)
            .setOnlyAlertOnce(true)

        val resumeOrPauseIntent = if (isPaused) {
            PendingIntent.getService(
                this,
                notificationId,
                resumeDownloadIntent(this, trackId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                this,
                notificationId,
                pauseDownloadIntent(this, trackId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val actionIcon = if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        val actionText = if (isPaused) "استئناف" else "إيقاف مؤقت"
        builder.addAction(actionIcon, actionText, resumeOrPauseIntent)

        val cancelIntent = PendingIntent.getService(
            this,
            notificationId + 1,
            cancelDownloadIntent(this, trackId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "إلغاء", cancelIntent)

        return builder.build()
    }

    private fun updateNotification(title: String, progress: Int, trackId: String, notificationId: Int) {
        val notification = buildForegroundNotification(title, progress, trackId, notificationId, isPaused = false)
        notificationManager.notify(notificationId, notification)
    }

    private fun updatePausedNotification(title: String, progress: Int, trackId: String, notificationId: Int, statusText: String) {
        val notification = buildForegroundNotification(title, progress, trackId, notificationId, isPaused = true, statusSubText = statusText)
        notificationManager.notify(notificationId, notification)
    }

    private fun showCompletionNotification(title: String) {
        val smallIconRes = try {
            val resId = resources.getIdentifier("ic_launcher_foreground", "drawable", packageName)
            if (resId != 0) resId else android.R.drawable.stat_sys_download_done
        } catch (_: Exception) {
            android.R.drawable.stat_sys_download_done
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("اكتمال التحميل")
            .setContentText(title)
            .setSmallIcon(smallIconRes)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(title.hashCode(), notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
