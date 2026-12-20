package dev.sayed.uns.repository

import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.exception.DownloadException
import kotlinx.coroutines.flow.Flow

/**
 * Contract for the download system.
 *
 * ## Responsibilities
 * - Queue, pause, resume, and cancel individual track downloads.
 * - Provide reactive streams of download state for UI observation.
 * - Check storage availability before starting downloads.
 * - Gate playlist downloads behind a premium check.
 *
 * ## Platform Implementation
 * - Android: backed by a foreground [DownloadService] with HTTP range-request support.
 * - iOS: stub — returns [DownloadException.DownloadIoException] until native impl exists.
 *
 * ## Thread Safety
 * All `suspend` functions are safe to call from any dispatcher.
 * All [Flow] emissions happen on the main thread.
 */
interface DownloadRepository {

    // ─── Observation ─────────────────────────────────────────────────────────

    /**
     * Reactive list of ALL known downloads (any status).
     * Emits on every status/progress change.
     */
    fun getDownloadedTracks(): Flow<List<DownloadedTrack>>

    /**
     * Reactive status for a single track.
     * Emits `null` if the track has never been queued for download.
     */
    fun getDownloadStatus(trackId: String): Flow<DownloadStatus?>

    /**
     * Reactive progress (0-100) for a downloading track.
     * Emits `null` for tracks not currently downloading.
     */
    fun getDownloadProgress(trackId: String): Flow<Int?>

    // ─── Commands ─────────────────────────────────────────────────────────────

    /**
     * Enqueue a single track for download.
     *
     * @throws DownloadException.AlreadyDownloadedException if already COMPLETED
     * @throws DownloadException.InsufficientStorageException if not enough free space
     * @throws DownloadException.NoInternetException if no connectivity
     */
    @Throws(DownloadException::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun downloadTrack(track: SurahTrack): Result<Unit>

    /**
     * Enqueue an entire playlist for download.
     *
     * Already-downloaded tracks are skipped (no error).
     * Partially successful downloads do NOT roll back; caller sees per-track progress.
     *
     * @throws DownloadException.PlaylistDownloadNotAllowedException if [canDownloadPlaylist] == false
     * @throws DownloadException.InsufficientStorageException if combined size exceeds free space
     */
    @Throws(DownloadException::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun downloadPlaylist(tracks: List<SurahTrack>): Result<Unit>

    /**
     * Pause an active download. Has no effect if not currently downloading.
     * The download can be resumed later via [resumeDownload].
     */
    suspend fun pauseDownload(trackId: String)

    /**
     * Resume a paused download. Uses HTTP Range headers to continue from the last
     * successfully downloaded byte.
     *
     * @throws DownloadException.DownloadNotFoundException if trackId is unknown
     */
    @Throws(DownloadException::class, kotlin.coroutines.cancellation.CancellationException::class)
    suspend fun resumeDownload(trackId: String)

    /**
     * Cancel and remove a download.
     * - If in-progress: stops the download and deletes the partial file.
     * - If completed: deletes the local file and removes the DB record.
     */
    suspend fun cancelDownload(trackId: String)

    /**
     * Cancel and remove all queued and active downloads.
     */
    suspend fun cancelAllDownloads()

    /**
     * Delete a completed download. Removes the local file and the DB record.
     * Equivalent to [cancelDownload] for completed downloads.
     */
    suspend fun deleteDownload(trackId: String)

    // ─── Queries ──────────────────────────────────────────────────────────────

    /**
     * Returns `true` if a playlist download should be allowed.
     *
     * Current logic: always `true` (feature is free).
     * Future: check billing/subscription status.
     *
     * This is intentionally NOT a `Flow` — it represents a point-in-time gate check.
     */
    fun canDownloadPlaylist(): Boolean

    /**
     * Check whether the device has at least [requiredBytes] of free space
     * in the app's designated download directory.
     *
     * @return `true` if enough space is available
     */
    suspend fun checkStorageAvailability(requiredBytes: Long): Boolean

    /**
     * Returns the local [DownloadedTrack] for a given [trackId], or `null` if not found.
     */
    suspend fun getDownloadedTrack(trackId: String): DownloadedTrack?

    /**
     * Checks if the track is downloaded and verifies that the physical file exists
     * and has non-zero size. If the file is missing or corrupted, cleans up the DB
     * record and returns null.
     *
     * @return Absolute local file path if valid, null otherwise.
     */
    suspend fun getValidLocalAudioPath(trackId: String): String?
}
