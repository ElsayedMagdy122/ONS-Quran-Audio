package dev.sayed.uns.entity

/**
 * Domain entity representing a track that has been downloaded (or is being downloaded).
 *
 * Designed to be immutable; state changes produce new instances via [copy].
 *
 * @param trackId Unique track identifier (maps to [SurahTrack.id])
 * @param albumId Album the track belongs to
 * @param surahNumber Surah number (1-114), used for artwork lookup
 * @param title Track display title
 * @param audioUrl Original remote URL (kept for re-download if file is lost)
 * @param localFilePath Absolute path to the downloaded audio file on device storage
 * @param fileSizeBytes Total file size in bytes (-1 if unknown)
 * @param downloadedAt Epoch millis when the download COMPLETED (0 if not yet completed)
 * @param status Current download lifecycle state
 * @param progressPercent 0-100 download progress; 100 when COMPLETED
 * @param reciterName Display name of the reciter (language-aware, resolved at write time)
 * @param albumName Display name of the album (nullable for single tracks)
 * @param imageUrl Remote cover image URL (for offline thumbnails)
 * @param albumImageLocalPath Local path to the cached album cover image (nullable)
 * @param errorMessage Human-readable error if status is [DownloadStatus.FAILED]
 */
data class DownloadedTrack(
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val title: String,
    val audioUrl: String,
    val localFilePath: String,
    val fileSizeBytes: Long = -1L,
    val downloadedAt: Long = 0L,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progressPercent: Int = 0,
    val reciterName: String = "",
    val albumName: String? = null,
    val imageUrl: String = "",
    val albumImageLocalPath: String? = null,
    val errorMessage: String? = null
) {
    val isTerminal: Boolean
        get() = status == DownloadStatus.COMPLETED ||
                status == DownloadStatus.FAILED ||
                status == DownloadStatus.CANCELLED

    val isActive: Boolean
        get() = status == DownloadStatus.DOWNLOADING || status == DownloadStatus.QUEUED
}
