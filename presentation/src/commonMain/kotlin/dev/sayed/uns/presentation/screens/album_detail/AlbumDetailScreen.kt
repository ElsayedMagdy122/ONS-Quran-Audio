package dev.sayed.uns.presentation.screens.album_detail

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.sayed.uns.presentation.components.LoadingContainer
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumDetailShimmer
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumHeaderSection
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiEffect
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailUiState
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_download_24

@Composable
fun AlbumDetailScreen(
    navController: NavController,
    viewModel: AlbumDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val lazyTracks = state.tracksPagingFlow.collectAsLazyPagingItems()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is AlbumDetailUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
            is AlbumDetailUiEffect.ShowMessage -> {
                // Toast or snackbar message
            }
        }
    }

    var pendingDownloadTrack by remember { mutableStateOf<AlbumDetailTrackUiState?>(null) }
    val launchTrackDownloadPermission = dev.sayed.uns.presentation.utils.rememberNotificationPermissionLauncher {
        pendingDownloadTrack?.let { viewModel.onDownloadTrackClick(it) }
        pendingDownloadTrack = null
    }

    val launchAlbumDownloadPermission = dev.sayed.uns.presentation.utils.rememberNotificationPermissionLauncher {
        viewModel.onDownloadAlbumClick()
    }

    AlbumDetailContent(
        state = state,
        lazyTracks = lazyTracks,
        onBackClick = { viewModel.onBackClick() },
        onPlayAllClick = { viewModel.onPlayAllClick() },
        onShuffleClick = { viewModel.onShuffleClick() },
        onTrackClick = { track -> viewModel.onTrackClick(track) },
        onDownloadTrackClick = { track ->
            pendingDownloadTrack = track
            launchTrackDownloadPermission()
        },
        onDownloadAlbumClick = {
            launchAlbumDownloadPermission()
        }
    )
}

@Composable
fun AlbumDetailContent(
    state: AlbumDetailUiState,
    lazyTracks: LazyPagingItems<AlbumDetailTrackUiState>,
    onBackClick: () -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onTrackClick: (AlbumDetailTrackUiState) -> Unit,
    onDownloadTrackClick: (AlbumDetailTrackUiState) -> Unit,
    onDownloadAlbumClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            AppBar(
                onBackClick = onBackClick,
                title = state.album?.title,
                actions = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_download_24),
                        contentDescription = "تحميل الكل",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .noRippleClickable(onDownloadAlbumClick)
                    )
                }
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            val isInitialLoading = (state.isLoading || lazyTracks.loadState.refresh is LoadState.Loading) && lazyTracks.itemCount == 0

            if (isInitialLoading) {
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

            val effectiveSurahsCount = minOf(
                if (state.surahsCount > 0) state.surahsCount else lazyTracks.itemCount,
                114
            ).coerceAtLeast(1)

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
                    // Album Header Section
                    item {
                        state.album?.let { album ->
                            val desc = if (album.reciterName.isNotBlank() && album.riwayaName.isNotBlank()) {
                                "${album.reciterName} • ${album.riwayaName}"
                            } else {
                                album.reciterName
                            }
                            AlbumHeaderSection(
                                imageUrl = album.imageUrl,
                                title = album.title,
                                description = desc,
                                surahsCount = effectiveSurahsCount,
                                recitationType = album.recitationType,
                                isPlaying = state.isAudioPlaying,
                                onPlayAllClick = onPlayAllClick,
                                onShuffleClick = onShuffleClick
                            )
                        }
                    }

                    // Paginated Tracks (20 items per page)
                    items(lazyTracks.itemCount) { index ->
                        lazyTracks[index]?.let { track ->
                            val isPlaying =
                                state.currentAudioUrl == track.audioUrl && state.isAudioPlaying
                            val trackOptionsViewModel = LocalTrackOptionsViewModel.current
                            val downloadedTrack = state.downloadedTracksMap[track.id]
                            TrackItem(
                                title = track.title,
                                subtitle = track.artist,
                                duration = track.durationText,
                                surahNumber = track.surahNumber,
                                trackNumber = track.surahNumber.toString().padStart(2, '0'),
                                albumName = track.albumName,
                                isPlaying = isPlaying,
                                downloadStatus = downloadedTrack?.status,
                                downloadProgress = downloadedTrack?.progressPercent,
                                onClick = { onTrackClick(track) },
                                onDownloadClick = { onDownloadTrackClick(track) },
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
