package dev.sayed.uns.presentation.screens.album_detail.model

import dev.sayed.uns.entity.DownloadedTrack
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class AlbumDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val albumId: String = "",
    val album: AlbumDetailAlbumUiState? = null,
    val surahsCount: Int = 0,
    val tracksPagingFlow: Flow<PagingData<AlbumDetailTrackUiState>> = emptyFlow(),
    val isPlayingAlbum: Boolean = false,
    val currentAudioUrl: String? = null,
    val isAudioPlaying: Boolean = false,
    val errorMessage: String? = null,
    val downloadedTracksMap: Map<String, DownloadedTrack> = emptyMap(),
    val isAlbumDownloading: Boolean = false
)
