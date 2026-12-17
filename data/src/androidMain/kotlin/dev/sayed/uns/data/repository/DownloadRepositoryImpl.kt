package dev.sayed.uns.data.repository

import android.content.Context
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.DownloadedTrackDao
import dev.sayed.uns.data.download.DownloadService
import dev.sayed.uns.data.mapper.toDomain
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.exception.DownloadException
import dev.sayed.uns.repository.DownloadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class DownloadRepositoryImpl(
    private val context: Context,
    private val downloadedTrackDao: DownloadedTrackDao,
    private val preferencesManager: PreferencesManager
) : DownloadRepository {

    private fun getDownloadsDirectory(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            ?: context.filesDir
        val unsDir = File(dir, "UNS")
        if (!unsDir.exists()) {
            unsDir.mkdirs()
        }
        return unsDir
    }

    private fun getTrackFile(trackId: String): File {
        return File(getDownloadsDirectory(), "$trackId.mp3")
    }

    override fun getDownloadedTracks(): Flow<List<DownloadedTrack>> {
        return downloadedTrackDao.getAllDownloads().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getDownloadStatus(trackId: String): Flow<DownloadStatus?> {
        return downloadedTrackDao.getDownloadByTrackId(trackId).map { entity ->
            entity?.let {
                try {
                    DownloadStatus.valueOf(it.status)
                } catch (_: Exception) {
                    DownloadStatus.FAILED
                }
            }
        }.distinctUntilChanged()
    }

    override fun getDownloadProgress(trackId: String): Flow<Int?> {
        return downloadedTrackDao.getDownloadByTrackId(trackId).map { entity ->
            entity?.progressPercent
        }.distinctUntilChanged()
    }

    override suspend fun downloadTrack(track: SurahTrack): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val isSubscribed = preferencesManager.isSubscribedFlow.first()
            val completedCount = downloadedTrackDao.getCompletedDownloadsCount()
            if (!isSubscribed && completedCount >= 10) {
                throw DownloadException.FreeLimitReachedException()
            }

            val existing = downloadedTrackDao.getDownloadByTrackIdOnce(track.id)
            if (existing != null && existing.status == DownloadStatus.COMPLETED.name) {
                val file = File(existing.localFilePath)
                if (file.exists() && file.length() > 0) {
                    throw DownloadException.AlreadyDownloadedException(track.id)
                }
            }

            // Estimate required size (average 5MB if durationMs is unknown or small, or ~1MB per minute)
            val estimatedBytes = if (track.durationMs > 0) {
                (track.durationMs / 1000) * 16 * 1024 // approx 128kbps = 16KB/s
            } else {
                5 * 1024 * 1024L
            }

            if (!checkStorageAvailability(estimatedBytes)) {
                val available = getDownloadsDirectory().usableSpace
                throw DownloadException.InsufficientStorageException(estimatedBytes, available)
            }

            val targetFile = getTrackFile(track.id)
            val reciterNameResolved = track.album?.reciter?.name?.takeIf { it.isNotBlank() }
                ?: track.album?.title?.takeIf { it.isNotBlank() }
                ?: "قارئ"
            val albumNameResolved = track.album?.title?.takeIf { it.isNotBlank() }
                ?: track.album?.type?.takeIf { it.isNotBlank() }
                ?: "مرتل"

            val entity = DownloadedTrack(
                trackId = track.id,
                albumId = track.albumId,
                surahNumber = track.surahNumber,
                title = track.title,
                audioUrl = track.audioUrl,
                localFilePath = targetFile.absolutePath,
                fileSizeBytes = estimatedBytes,
                status = DownloadStatus.QUEUED,
                progressPercent = 0,
                reciterName = reciterNameResolved,
                albumName = albumNameResolved,
                imageUrl = track.album?.coverImageUrl ?: ""
            ).toEntity()

            downloadedTrackDao.insertDownload(entity)

            val intent = DownloadService.startDownloadIntent(context, track.id)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
            Unit
        }
    }

    override suspend fun downloadPlaylist(tracks: List<SurahTrack>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (!canDownloadPlaylist()) {
                throw DownloadException.PlaylistDownloadNotAllowedException()
            }

            var totalEstimatedBytes = 0L
            val tracksToDownload = tracks.filter { track ->
                val existing = downloadedTrackDao.getDownloadByTrackIdOnce(track.id)
                val isCompleted = existing != null && existing.status == DownloadStatus.COMPLETED.name && File(existing.localFilePath).exists()
                if (!isCompleted) {
                    val bytes = if (track.durationMs > 0) (track.durationMs / 1000) * 16 * 1024 else 5 * 1024 * 1024L
                    totalEstimatedBytes += bytes
                    true
                } else false
            }

            if (tracksToDownload.isEmpty()) return@runCatching

            if (!checkStorageAvailability(totalEstimatedBytes)) {
                val available = getDownloadsDirectory().usableSpace
                throw DownloadException.InsufficientStorageException(totalEstimatedBytes, available)
            }

            tracksToDownload.forEach { track ->
                val targetFile = getTrackFile(track.id)
                val reciterNameResolved = track.album?.reciter?.name?.takeIf { it.isNotBlank() }
                    ?: track.album?.title?.takeIf { it.isNotBlank() }
                    ?: "قارئ"
                val albumNameResolved = track.album?.title?.takeIf { it.isNotBlank() }
                    ?: track.album?.type?.takeIf { it.isNotBlank() }
                    ?: "مرتل"

                val estimatedBytes = if (track.durationMs > 0) {
                    (track.durationMs / 1000) * 16 * 1024
                } else {
                    5 * 1024 * 1024L
                }

                val entity = DownloadedTrack(
                    trackId = track.id,
                    albumId = track.albumId,
                    surahNumber = track.surahNumber,
                    title = track.title,
                    audioUrl = track.audioUrl,
                    localFilePath = targetFile.absolutePath,
                    fileSizeBytes = estimatedBytes,
                    status = DownloadStatus.QUEUED,
                    progressPercent = 0,
                    reciterName = reciterNameResolved,
                    albumName = albumNameResolved,
                    imageUrl = track.album?.coverImageUrl ?: ""
                ).toEntity()

                downloadedTrackDao.insertDownload(entity)
            }

            val intent = DownloadService.processQueueIntent(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
            Unit
        }
    }

    override suspend fun pauseDownload(trackId: String): Unit = withContext(Dispatchers.IO) {
        val intent = DownloadService.pauseDownloadIntent(context, trackId)
        context.startService(intent)
    }

    override suspend fun resumeDownload(trackId: String): Unit = withContext(Dispatchers.IO) {
        val existing = downloadedTrackDao.getDownloadByTrackIdOnce(trackId)
            ?: throw DownloadException.DownloadNotFoundException(trackId)

        val intent = DownloadService.resumeDownloadIntent(context, trackId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(context, intent)
        } else {
            context.startService(intent)
        }
    }

    override suspend fun cancelDownload(trackId: String): Unit = withContext(Dispatchers.IO) {
        val intent = DownloadService.cancelDownloadIntent(context, trackId)
        context.startService(intent)
    }

    override suspend fun cancelAllDownloads(): Unit = withContext(Dispatchers.IO) {
        val intent = DownloadService.cancelAllIntent(context)
        context.startService(intent)
    }

    override suspend fun deleteDownload(trackId: String): Unit = withContext(Dispatchers.IO) {
        val existing = downloadedTrackDao.getDownloadByTrackIdOnce(trackId)
        if (existing != null) {
            val file = File(existing.localFilePath)
            if (file.exists()) {
                file.delete()
            }
            downloadedTrackDao.deleteDownload(trackId)
        }
    }

    override fun canDownloadPlaylist(): Boolean {
        // Ready for future monetisation/feature-flag gate. Currently open/free.
        return true
    }

    override suspend fun checkStorageAvailability(requiredBytes: Long): Boolean = withContext(Dispatchers.IO) {
        val freeSpace = getDownloadsDirectory().usableSpace
        val safetyMargin = 20 * 1024 * 1024L // 20MB safety margin
        freeSpace > (requiredBytes + safetyMargin)
    }

    override suspend fun getDownloadedTrack(trackId: String): DownloadedTrack? = withContext(Dispatchers.IO) {
        downloadedTrackDao.getDownloadByTrackIdOnce(trackId)?.toDomain()
    }

    override suspend fun getValidLocalAudioPath(trackId: String): String? = withContext(Dispatchers.IO) {
        val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId) ?: return@withContext null
        if (entity.status != DownloadStatus.COMPLETED.name) return@withContext null

        val file = File(entity.localFilePath)
        if (file.exists() && file.length() > 0) {
            file.absolutePath
        } else {
            // Self-healing: File was deleted or emptied externally; clean stale database entry
            downloadedTrackDao.deleteDownload(trackId)
            null
        }
    }
}
