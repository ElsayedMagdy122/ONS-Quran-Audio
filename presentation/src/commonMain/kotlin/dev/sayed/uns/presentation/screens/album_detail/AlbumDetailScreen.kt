package dev.sayed.uns.presentation.screens.album_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AlbumDetailScreen(
    navController: NavController,
    rootNavController: NavController = navController,
    viewModel: AlbumDetailViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    val lazyTracks = state.tracksPagingFlow.collectAsLazyPagingItems()
    var isSubscriptionSheetOpen by remember { mutableStateOf(false) }
    var paywallReason by remember { mutableStateOf(SubscriptionPaywallReason.GENERAL) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is AlbumDetailUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
            is AlbumDetailUiEffect.OpenSubscriptionPaywall -> {
                paywallReason = effect.reason
                isSubscriptionSheetOpen = true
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
        isSubscribed = isSubscribed,
        onBackClick = { viewModel.onBackClick() },
        onRefresh = { viewModel.refresh() },
        onPlayAllClick = { viewModel.onPlayAllClick() },
        onShuffleClick = { viewModel.onShuffleClick() },
        onTrackClick = { track -> viewModel.onTrackClick(track) },
        onDownloadTrackClick = { track ->
            pendingDownloadTrack = track
            launchTrackDownloadPermission()
        },
        onDownloadAlbumClick = {
            if (!isSubscribed) {
                paywallReason = SubscriptionPaywallReason.ALBUM_DOWNLOAD
                isSubscriptionSheetOpen = true
            } else {
                launchAlbumDownloadPermission()
            }
        }
    )

    SubscriptionBottomSheet(
        isOpen = isSubscriptionSheetOpen,
        onDismiss = { isSubscriptionSheetOpen = false },
        viewModel = subscriptionViewModel,
        reason = paywallReason,
        onNavigateToLogin = { rootNavController.navigate(Route.LoginRoute) },
        onNavigateToSignUp = { rootNavController.navigate(Route.SignUpRoute) }
    )
}

@Composable
fun AlbumDetailContent(
    state: AlbumDetailUiState,
    lazyTracks: LazyPagingItems<AlbumDetailTrackUiState>,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onTrackClick: (AlbumDetailTrackUiState) -> Unit,
    onDownloadTrackClick: (AlbumDetailTrackUiState) -> Unit,
    onDownloadAlbumClick: () -> Unit,
    isSubscribed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Scaffold(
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

            val isRefreshing = state.isRefreshing || (lazyTracks.loadState.refresh is LoadState.Loading && lazyTracks.itemCount > 0)

            RefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    onRefresh()
                    lazyTracks.refresh()
                },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Album Header Section
                    item {
                        state.album?.let { album ->
                            AlbumHeaderSection(
                                imageUrl = album.imageUrl,
                                title = album.title,
                                description = "",
                                surahsCount = effectiveSurahsCount,
                                recitationType = album.recitationType,
                                riwayaName = album.riwayaName,
                                isPlaying = state.isAudioPlaying,
                                onBackClick = onBackClick,
                                onPlayAllClick = onPlayAllClick,
                                onShuffleClick = onShuffleClick,
                                onDownloadAlbumClick = onDownloadAlbumClick,
                                isSubscribed = isSubscribed,
                                isDownloading = state.isAlbumDownloading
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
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
                    }

                    // Page Loading Indicator at Bottom
                    if (lazyTracks.loadState.append is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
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
