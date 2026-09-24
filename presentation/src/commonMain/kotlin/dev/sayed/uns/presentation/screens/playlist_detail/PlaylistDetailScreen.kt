package dev.sayed.uns.presentation.screens.playlist_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.LoadingContainer
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumHeaderSection
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.home.model.HomeTrackUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PlaylistDetailScreen(
    navController: NavController,
    viewModel: PlaylistDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PlaylistDetailUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
        }
    }

    PlaylistDetailContent(
        state = state,
        onBackClick = { viewModel.onBackClick() },
        onPlayAllClick = { viewModel.onPlayAllClick() },
        onShuffleClick = { viewModel.onShuffleClick() },
        onTrackClick = { track -> viewModel.onTrackClick(track) }
    )
}

@Composable
fun PlaylistDetailContent(
    state: PlaylistDetailUiState,
    onBackClick: () -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onTrackClick: (HomeTrackUiState) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Theme.color.surfaces.surface)
    ) {
        AppBar(
            onBackClick = onBackClick,
            title = state.playlist?.title
        )

        Box(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                LoadingContainer(modifier = Modifier.align(Alignment.Center))
                return@Box
            }

            if (state.errorMessage != null) {
                dev.sayed.uns.designsystem.components.Text(
                    text = state.errorMessage,
                    style = Theme.textStyle.headline.mediumMedium16,
                    color = Theme.color.surfaces.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
                return@Box
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Header Section
                item {
                    state.playlist?.let { playlist ->
                        AlbumHeaderSection(
                            imageUrl = playlist.imageUrl,
                            title = playlist.title,
                            reciterName = "قائمة مميزة",
                            riwayaName = "",
                            surahsCount = state.tracks.size,
                            recitationType = "",
                            onPlayAllClick = onPlayAllClick,
                            onShuffleClick = onShuffleClick
                        )
                    }
                }

                // Tracks List
                items(state.tracks) { track ->
                    val isPlaying = state.currentAudioUrl == track.audioUrl && state.isAudioPlaying
                    TrackItem(
                        title = track.title,
                        subtitle = track.artist,
                        duration = track.durationText,
                        trackNumber = track.surahNumber.toString().padStart(2, '0'),
                        albumName = track.albumName,
                        isPlaying = isPlaying,
                        onClick = { onTrackClick(track) }
                    )
                }
            }
        }
    }
}
