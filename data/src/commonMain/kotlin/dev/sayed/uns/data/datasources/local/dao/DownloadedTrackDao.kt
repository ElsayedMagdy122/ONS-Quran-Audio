package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.sayed.uns.data.datasources.local.entity.DownloadedTrackEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for all download persistence operations.
 *
 * All reactive queries are [Flow]-based so the UI layer stays in sync
 * without manual polling.
 */
@Dao
interface DownloadedTrackDao {

    // ─── Insert / Update ──────────────────────────────────────────────────────

    /**
     * Insert a new download record.
     * Uses IGNORE so duplicate [trackId] entries are safely skipped.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDownload(entity: DownloadedTrackEntity)

    /** Update all columns of an existing download record. */
    @Update
    suspend fun updateDownload(entity: DownloadedTrackEntity)

    // ─── Partial Update Queries ───────────────────────────────────────────────

    /** Hot-path: update only progress + status during an active download. */
    @Query(
        "UPDATE download_tracks " +
                "SET progressPercent = :progress, status = :status " +
                "WHERE trackId = :trackId"
    )
    suspend fun updateProgress(trackId: String, progress: Int, status: String)

    /** Mark a download as COMPLETED with its final file size and timestamp. */
    @Query(
        "UPDATE download_tracks " +
                "SET status = 'COMPLETED', progressPercent = 100, " +
                "fileSizeBytes = :fileSizeBytes, downloadedAt = :downloadedAt, errorMessage = NULL " +
                "WHERE trackId = :trackId"
    )
    suspend fun markCompleted(trackId: String, fileSizeBytes: Long, downloadedAt: Long)

    /** Mark a download as FAILED with a human-readable error message. */
    @Query(
        "UPDATE download_tracks " +
                "SET status = 'FAILED', errorMessage = :error " +
                "WHERE trackId = :trackId"
    )
    suspend fun markFailed(trackId: String, error: String)

    /** Set status to PAUSED. */
    @Query("UPDATE download_tracks SET status = 'PAUSED' WHERE trackId = :trackId")
    suspend fun markPaused(trackId: String)

    /** Set status back to DOWNLOADING (on resume). */
    @Query("UPDATE download_tracks SET status = 'DOWNLOADING' WHERE trackId = :trackId")
    suspend fun markResumed(trackId: String)

    /** Set status to CANCELLED. */
    @Query("UPDATE download_tracks SET status = 'CANCELLED' WHERE trackId = :trackId")
    suspend fun markCancelled(trackId: String)

    // ─── Delete ───────────────────────────────────────────────────────────────

    /** Delete single download. */
    @Query("DELETE FROM download_tracks WHERE trackId = :trackId")
    suspend fun deleteDownload(trackId: String)

    /** Delete all pending/non-completed downloads (QUEUED, DOWNLOADING, PAUSED). */
    @Query("DELETE FROM download_tracks WHERE status IN ('QUEUED', 'DOWNLOADING', 'PAUSED')")
    suspend fun deleteAllPendingDownloads()

    // ─── Queries ──────────────────────────────────────────────────────────────

    /** All downloads, sorted most-recent first. Reactive. */
    @Query("SELECT * FROM download_tracks ORDER BY downloadedAt DESC")
    fun getAllDownloads(): Flow<List<DownloadedTrackEntity>>

    /** Single download record for a given track. Reactive. */
    @Query("SELECT * FROM download_tracks WHERE trackId = :trackId LIMIT 1")
    fun getDownloadByTrackId(trackId: String): Flow<DownloadedTrackEntity?>

    /** One-shot fetch of a single download (no Flow). */
    @Query("SELECT * FROM download_tracks WHERE trackId = :trackId LIMIT 1")
    suspend fun getDownloadByTrackIdOnce(trackId: String): DownloadedTrackEntity?

    /** Returns all downloads that are currently active (QUEUED or DOWNLOADING). */
    @Query("SELECT * FROM download_tracks WHERE status IN ('QUEUED', 'DOWNLOADING')")
    suspend fun getActiveDownloads(): List<DownloadedTrackEntity>

    /** Returns all pending downloads (QUEUED, DOWNLOADING, PAUSED). */
    @Query("SELECT * FROM download_tracks WHERE status IN ('QUEUED', 'DOWNLOADING', 'PAUSED')")
    suspend fun getAllPendingDownloads(): List<DownloadedTrackEntity>

    /** Gets the next track waiting in queue (QUEUED status). */
    @Query("SELECT * FROM download_tracks WHERE status = 'QUEUED' ORDER BY downloadedAt ASC, surahNumber ASC LIMIT 1")
    suspend fun getNextQueuedDownload(): DownloadedTrackEntity?

    /** Check if a track is already downloaded (COMPLETED). */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM download_tracks " +
                "WHERE trackId = :trackId AND status = 'COMPLETED')"
    )
    suspend fun isDownloaded(trackId: String): Boolean

    /** Count completed downloaded tracks. */
    @Query("SELECT COUNT(*) FROM download_tracks WHERE status = 'COMPLETED'")
    suspend fun getCompletedDownloadsCount(): Int

    /** Count all active, paused, queued, and completed tracks toward the free-tier limit. */
    @Query("SELECT COUNT(*) FROM download_tracks WHERE status IN ('COMPLETED', 'QUEUED', 'DOWNLOADING', 'PAUSED')")
    suspend fun getUsedDownloadSlotsCount(): Int
}
