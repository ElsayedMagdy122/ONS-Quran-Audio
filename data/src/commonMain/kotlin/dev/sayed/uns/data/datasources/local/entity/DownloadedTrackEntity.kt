package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity persisting download state across process restarts.
 *
 * Table name: [download_tracks]
 *
 * Design notes:
 * - [trackId] is the sole primary key; a track belongs to exactly one file on disk.
 * - [audioUrl] is kept so we can re-download if the file is deleted externally.
 * - [progressPercent] is written incrementally so the UI can resume displaying
 *   progress after an app restart.
 * - [errorMessage] is set only when [status] == "FAILED".
 */
@Entity(tableName = "download_tracks")
data class DownloadedTrackEntity(
    @PrimaryKey
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val title: String,
    val audioUrl: String,
    val localFilePath: String,
    val fileSizeBytes: Long = -1L,
    val downloadedAt: Long = 0L,

    /**
     * Stored as the [DownloadStatus.name] string for readability in SQLite.
     * e.g. "DOWNLOADING", "PAUSED", "COMPLETED", "FAILED", "CANCELLED", "QUEUED"
     */
    val status: String = "QUEUED",
    val progressPercent: Int = 0,
    val reciterName: String = "",
    val albumName: String? = null,
    val imageUrl: String = "",
    val albumImageLocalPath: String? = null,
    val errorMessage: String? = null
)
