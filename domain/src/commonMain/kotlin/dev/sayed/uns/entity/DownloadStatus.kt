package dev.sayed.uns.entity

/**
 * Represents the lifecycle state of a download operation.
 *
 * State machine:
 *   QUEUED → DOWNLOADING → COMPLETED
 *                       → PAUSED → DOWNLOADING (resume)
 *                       → CANCELLED
 *                       → FAILED
 */
enum class DownloadStatus {
    /** Waiting in queue, not yet started */
    QUEUED,

    /** Actively downloading bytes */
    DOWNLOADING,

    /** Paused by user; can be resumed */
    PAUSED,

    /** Successfully downloaded and verified */
    COMPLETED,

    /** Terminal: download failed with an error */
    FAILED,

    /** Terminal: user cancelled the download */
    CANCELLED
}
