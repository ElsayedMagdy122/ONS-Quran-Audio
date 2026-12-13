package dev.sayed.uns.presentation.screens.playlist_detail.model

import androidx.paging.PagingData
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailAlbumUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.entity.DownloadedTrack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class PlaylistDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val playlistId: String = "",
    val playlist: AlbumDetailAlbumUiState? = null,
    val tracksPagingFlow: Flow<PagingData<AlbumDetailTrackUiState>> = emptyFlow(),
    val surahsCount: Int = 0,
    val firstLoadedTrack: AlbumDetailTrackUiState? = null,
    val currentAudioUrl: String? = null,
    val isAudioPlaying: Boolean = false,
    val errorMessage: String? = null,
    val downloadedTracksMap: Map<String, DownloadedTrack> = emptyMap()
)
