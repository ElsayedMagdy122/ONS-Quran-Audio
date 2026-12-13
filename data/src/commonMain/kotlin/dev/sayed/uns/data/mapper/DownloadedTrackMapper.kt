package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.local.entity.DownloadedTrackEntity
import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.DownloadStatus

fun DownloadedTrackEntity.toDomain(): DownloadedTrack {
    val statusEnum = try {
        DownloadStatus.valueOf(this.status)
    } catch (_: Exception) {
        DownloadStatus.FAILED
    }

    val finalReciterName = this.reciterName.ifBlank { "قارئ" }
    val finalAlbumName = this.albumName?.ifBlank { "مرتل" } ?: "مرتل"

    return DownloadedTrack(
        trackId = trackId,
        albumId = albumId,
        surahNumber = surahNumber,
        title = title,
        audioUrl = audioUrl,
        localFilePath = localFilePath,
        fileSizeBytes = fileSizeBytes,
        downloadedAt = downloadedAt,
        status = statusEnum,
        progressPercent = progressPercent,
        reciterName = finalReciterName,
        albumName = finalAlbumName,
        imageUrl = imageUrl,
        albumImageLocalPath = albumImageLocalPath,
        errorMessage = errorMessage
    )
}

fun DownloadedTrack.toEntity(): DownloadedTrackEntity {
    return DownloadedTrackEntity(
        trackId = trackId,
        albumId = albumId,
        surahNumber = surahNumber,
        title = title,
        audioUrl = audioUrl,
        localFilePath = localFilePath,
        fileSizeBytes = fileSizeBytes,
        downloadedAt = downloadedAt,
        status = status.name,
        progressPercent = progressPercent,
        reciterName = reciterName,
        albumName = albumName,
        imageUrl = imageUrl,
        albumImageLocalPath = albumImageLocalPath,
        errorMessage = errorMessage
    )
}
