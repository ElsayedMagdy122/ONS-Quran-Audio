package dev.sayed.uns.presentation.screens.downloads.model

import dev.sayed.uns.entity.DownloadStatus

data class DownloadTrackUiState(
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val title: String,
    val reciterName: String,
    val albumName: String?,
    val durationText: String = "",
    val imageUrl: String = "",
    val localFilePath: String = "",
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progressPercent: Int = 0,
    val fileSizeMb: String = ""
)
