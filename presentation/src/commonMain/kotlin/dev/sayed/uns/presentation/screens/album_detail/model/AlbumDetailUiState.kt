package dev.sayed.uns.presentation.screens.album_detail.model

import androidx.paging.PagingData
import dev.sayed.uns.presentation.screens.home.model.AlbumUiState
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class AlbumDetailUiState(
    val isLoading: Boolean = true,
    val albumId: String = "",
    val album: AlbumUiState? = null,
    val surahsCount: Int = 0,
    val tracksPagingFlow: Flow<PagingData<TrackUiState>> = emptyFlow(),
    val isPlayingAlbum: Boolean = false,
    val currentAudioUrl: String? = null,
    val isAudioPlaying: Boolean = false,
    val errorMessage: String? = null
)
