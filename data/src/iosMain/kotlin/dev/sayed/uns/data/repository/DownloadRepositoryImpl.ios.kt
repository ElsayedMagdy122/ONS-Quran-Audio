package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.DownloadedTrackDao
import dev.sayed.uns.data.mapper.toDomain
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.exception.DownloadException
import dev.sayed.uns.repository.DownloadRepository
import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.cinterop.*
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class DownloadRepositoryImpl(
    private val downloadedTrackDao: DownloadedTrackDao,
    private val preferencesManager: PreferencesManager
) : DownloadRepository {

    private val freeDownloadLimit = 10

    private val client = HttpClient(Darwin)
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private fun getDownloadsDirectory(): String {
        val paths = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
        val documentsDirectory = paths.first() as? String ?: NSHomeDirectory()
        val unsDir = "$documentsDirectory/UNS"
        val fileManager = NSFileManager.defaultManager
        if (!fileManager.fileExistsAtPath(unsDir)) {
            fileManager.createDirectoryAtPath(unsDir, withIntermediateDirectories = true, attributes = null, error = null)
        }
        return unsDir
    }

    private fun getTrackFilePath(trackId: String): String {
        return "${getDownloadsDirectory()}/$trackId.mp3"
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

    override suspend fun downloadTrack(track: SurahTrack): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val isSubscribed = preferencesManager.isSubscribedFlow.first()
            val usedCount = downloadedTrackDao.getUsedDownloadSlotsCount()
            if (!isSubscribed && usedCount >= freeDownloadLimit) {
                throw DownloadException.FreeLimitReachedException()
            }

            val existing = downloadedTrackDao.getDownloadByTrackIdOnce(track.id)
            if (existing != null && existing.status == DownloadStatus.COMPLETED.name) {
                val fileManager = NSFileManager.defaultManager
                if (fileManager.fileExistsAtPath(existing.localFilePath)) {
                    throw DownloadException.AlreadyDownloadedException(track.id)
                }
            }

            val targetPath = getTrackFilePath(track.id)
            val estimatedBytes = if (track.durationMs > 0) {
                (track.durationMs / 1000) * 16 * 1024
            } else {
                5 * 1024 * 1024L
            }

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
                localFilePath = targetPath,
                fileSizeBytes = estimatedBytes,
                status = DownloadStatus.DOWNLOADING,
                progressPercent = 0,
                reciterName = reciterNameResolved,
                albumName = albumNameResolved,
                imageUrl = track.album?.coverImageUrl ?: ""
            ).toEntity()

            downloadedTrackDao.insertDownload(entity)

            scope.launch {
                try {
                    client.prepareGet(track.audioUrl).execute { response ->
                        val channel: ByteReadChannel = response.bodyAsChannel()
                        val totalBytes = response.headers[HttpHeaders.ContentLength]?.toLongOrNull() ?: estimatedBytes
                        val downloadedBytes = 0L

                        val fileManager = NSFileManager.defaultManager
                        if (fileManager.fileExistsAtPath(targetPath)) {
                            fileManager.removeItemAtPath(targetPath, error = null)
                        }
                        fileManager.createFileAtPath(targetPath, contents = null, attributes = null)
                        val fileHandle = NSFileHandle.fileHandleForWritingAtPath(targetPath)

                        try {
                            var currentDownloaded = downloadedBytes
                            val buffer = ByteArray(8 * 1024)
                            while (!channel.isClosedForRead) {
                                val read = channel.readAvailable(buffer, 0, buffer.size)
                                if (read > 0) {
                                    val nsData = memScoped {
                                        NSData.create(bytes = allocArrayOf(buffer), length = read.toULong())
                                    }
                                    fileHandle?.writeData(nsData)
                                    currentDownloaded += read

                                    val progress = if (totalBytes > 0) {
                                        ((currentDownloaded * 100) / totalBytes).toInt().coerceIn(0, 99)
                                    } else 0

                                    downloadedTrackDao.updateProgress(track.id, progress, DownloadStatus.DOWNLOADING.name)
                                }
                            }
                            fileHandle?.closeFile()
                            val completedAt = (NSDate().timeIntervalSince1970 * 1000).toLong()
                            downloadedTrackDao.markCompleted(track.id, currentDownloaded, completedAt)
                        } catch (e: Exception) {
                            fileHandle?.closeFile()
                            throw e
                        }
                    }
                } catch (e: Exception) {
                    if (e !is kotlinx.coroutines.CancellationException) {
                        downloadedTrackDao.markFailed(track.id, e.message ?: "فشل التحميل")
                    }
                }
            }
            Unit
        }
    }

    override suspend fun downloadPlaylist(tracks: List<SurahTrack>): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            if (!canDownloadPlaylist()) {
                throw DownloadException.PlaylistDownloadNotAllowedException()
            }
            for (track in tracks) {
                downloadTrack(track).getOrThrow()
            }
            Unit
        }
    }

    override suspend fun pauseDownload(trackId: String) {
        downloadedTrackDao.markPaused(trackId)
    }

    override suspend fun resumeDownload(trackId: String) {
        val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId) ?: return
        val track = SurahTrack(
            id = entity.trackId,
            albumId = entity.albumId,
            surahNumber = entity.surahNumber,
            title = entity.title,
            audioUrl = entity.audioUrl,
            durationMs = 0L,
            hasVerseTiming = false,
            verseTimings = null,
            album = null
        )
        downloadTrack(track)
    }

    override suspend fun cancelDownload(trackId: String) {
        val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId)
        if (entity != null) {
            val fileManager = NSFileManager.defaultManager
            if (fileManager.fileExistsAtPath(entity.localFilePath)) {
                fileManager.removeItemAtPath(entity.localFilePath, error = null)
            }
        }
        downloadedTrackDao.deleteDownload(trackId)
    }

    override suspend fun cancelAllDownloads() {
        val pending = downloadedTrackDao.getAllPendingDownloads()
        val fileManager = NSFileManager.defaultManager
        for (entity in pending) {
            if (fileManager.fileExistsAtPath(entity.localFilePath)) {
                fileManager.removeItemAtPath(entity.localFilePath, error = null)
            }
        }
        downloadedTrackDao.deleteAllPendingDownloads()
    }

    override suspend fun deleteDownload(trackId: String) {
        cancelDownload(trackId)
    }

    override fun canDownloadPlaylist(): Boolean = preferencesManager.isSubscribedFlow.value

    override suspend fun checkStorageAvailability(requiredBytes: Long): Boolean = true

    override suspend fun getDownloadedTrack(trackId: String): DownloadedTrack? {
        return downloadedTrackDao.getDownloadByTrackIdOnce(trackId)?.toDomain()
    }

    override suspend fun getValidLocalAudioPath(trackId: String): String? {
        val entity = downloadedTrackDao.getDownloadByTrackIdOnce(trackId) ?: return null
        val fileManager = NSFileManager.defaultManager
        if (entity.status == DownloadStatus.COMPLETED.name && fileManager.fileExistsAtPath(entity.localFilePath)) {
            return entity.localFilePath
        }
        return null
    }
}
