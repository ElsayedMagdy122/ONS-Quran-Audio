package dev.sayed.uns.exception

/**
 * Sealed hierarchy for all download-specific exceptions.
 * Extends [AppException] so existing error-handling infrastructure
 * can catch them uniformly.
 */
sealed class DownloadException(message: String, cause: Throwable? = null) :
    AppException(message, cause) {

    /** Not enough free space on the device to download the requested content. */
    class InsufficientStorageException(
        val requiredBytes: Long,
        val availableBytes: Long
    ) : DownloadException(
        "Insufficient storage: required ${requiredBytes / 1024 / 1024} MB, " +
                "available ${availableBytes / 1024 / 1024} MB"
    )

    /** Track is already downloaded (terminal: COMPLETED). */
    class AlreadyDownloadedException(val trackId: String) :
        DownloadException("Track $trackId is already downloaded")

    /** Free tier download limit reached (10 tracks max). */
    class FreeLimitReachedException :
        DownloadException("Free download limit reached (10 tracks). Subscribe to download unlimited surahs.")

    /** No active internet connection when download was attempted. */
    class NoInternetException :
        DownloadException("No internet connection available")

    /** Download was cancelled by the user before completing. */
    class DownloadCancelledException(val trackId: String) :
        DownloadException("Download cancelled for track $trackId")

    /** File on disk appears corrupted (e.g., size mismatch, unreadable). */
    class CorruptedFileException(val path: String, cause: Throwable? = null) :
        DownloadException("Downloaded file is corrupted: $path", cause)

    /** Track does not exist in the downloads list. */
    class DownloadNotFoundException(val trackId: String) :
        DownloadException("No download found for track $trackId")

    /**
     * Playlist download requires a premium subscription.
     * Thrown when [DownloadRepository.canDownloadPlaylist] returns false.
     */
    class PlaylistDownloadNotAllowedException :
        DownloadException("Playlist download requires a premium subscription")

    /** Generic I/O failure during download. */
    class DownloadIoException(message: String, cause: Throwable? = null) :
        DownloadException(message, cause)
}
