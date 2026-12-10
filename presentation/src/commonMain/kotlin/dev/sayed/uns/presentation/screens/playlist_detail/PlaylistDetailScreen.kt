package dev.sayed.uns.presentation.screens.playlist_detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.components.LoadingContainer
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumDetailShimmer
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumHeaderSection
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.playlist_detail.model.PlaylistDetailUiEffect
import dev.sayed.uns.presentation.screens.playlist_detail.model.PlaylistDetailUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_download_24

@Composable
fun PlaylistDetailScreen(
    navController: NavController,
    viewModel: PlaylistDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val lazyTracks = state.tracksPagingFlow.collectAsLazyPagingItems()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PlaylistDetailUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
        }
    }

    PlaylistDetailContent(
        state = state,
        lazyTracks = lazyTracks,
        onBackClick = { viewModel.onBackClick() },
        onPlayAllClick = { viewModel.onPlayAllClick() },
        onShuffleClick = { viewModel.onShuffleClick() },
        onTrackClick = { track -> viewModel.onTrackClick(track) }
    )
}

@Composable
fun PlaylistDetailContent(
    state: PlaylistDetailUiState,
    lazyTracks: LazyPagingItems<AlbumDetailTrackUiState>,
    onBackClick: () -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onTrackClick: (AlbumDetailTrackUiState) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            AppBar(
                onBackClick = onBackClick,
                title = state.playlist?.title
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            if (state.isLoading && lazyTracks.itemCount == 0) {
                AlbumDetailShimmer()
                return@Box
            }

            if (state.errorMessage != null && lazyTracks.itemCount == 0) {
                dev.sayed.uns.designsystem.components.Text(
                    text = state.errorMessage,
                    style = Theme.textStyle.headline.mediumMedium16,
                    color = Theme.color.surfaces.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
                return@Box
            }

            val effectiveSurahsCount = minOf(if (state.surahsCount > 0) state.surahsCount else lazyTracks.itemCount, 114).coerceAtLeast(1)

            val isRefreshing = lazyTracks.loadState.refresh is LoadState.Loading && lazyTracks.itemCount > 0

            RefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { lazyTracks.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 110.dp)
                ) {
                    // Header Section
                    item {
                        state.playlist?.let { playlist ->
                            AlbumHeaderSection(
                                imageUrl = playlist.imageUrl,
                                title = playlist.title,
                                description = playlist.reciterName,
                                surahsCount = effectiveSurahsCount,
                                recitationType = playlist.recitationType,
                                isPlaying = state.isAudioPlaying,
                                onPlayAllClick = onPlayAllClick,
                                onShuffleClick = onShuffleClick
                            )
                        }
                    }

                    // Paginated Tracks
                    items(lazyTracks.itemCount) { index ->
                        lazyTracks[index]?.let { track ->
                            val isPlaying =
                                state.currentAudioUrl == track.audioUrl && state.isAudioPlaying
                            val trackOptionsViewModel = LocalTrackOptionsViewModel.current
                            TrackItem(
                                title = track.title,
                                subtitle = track.artist,
                                duration = track.durationText,
                                surahNumber = track.surahNumber,
                                trackNumber = track.surahNumber.toString().padStart(2, '0'),
                                albumName = track.albumName,
                                isPlaying = isPlaying,
                                onClick = { onTrackClick(track) },
                                onMoreClick = {
                                    trackOptionsViewModel?.openOptions(
                                        SurahTrack(
                                            id = track.id,
                                            albumId = track.albumId,
                                            surahNumber = track.surahNumber,
                                            title = track.title,
                                            audioUrl = track.audioUrl,
                                            durationMs = track.durationMs,
                                            hasVerseTiming = track.verseTimings.isNotEmpty(),
                                            verseTimings = null,
                                            album = null
                                        )
                                    )
                                }
                            )
                        }
                    }

                    // Page Loading Indicator at Bottom
                    if (lazyTracks.loadState.append is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingContainer()
                            }
                        }
                    }
                }
            }
        }
    }
}
