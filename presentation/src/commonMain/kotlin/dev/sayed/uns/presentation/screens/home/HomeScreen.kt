package dev.sayed.uns.presentation.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.components.NoInternetContainer
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.components.continueListeningSection
import dev.sayed.uns.presentation.screens.home.components.featuredPlaylistsSection
import dev.sayed.uns.presentation.screens.home.components.homeTopHeaderItem
import dev.sayed.uns.presentation.screens.home.components.mujawwadAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.murattalAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.recitersSection
import dev.sayed.uns.presentation.screens.home.components.recommendedAlbumsSection
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.presentation.screens.home.model.HomeTrackUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    HomeScreenContent(
        state = state,
        onRefresh = { viewModel.refresh() },
        onRetryClick = { viewModel.retry() },
        onRecentTrackClick = { track -> viewModel.onRecentTrackClick(track.id) },
        onReciterClick = { reciter ->
            navController.navigate(Route.ReciterDetail(reciter.id))
        },
        onPlaylistClick = { playlist ->
            navController.navigate(Route.PlaylistDetail(playlist.id))
        },
        onAlbumClick = { album ->
            navController.navigate(Route.AlbumDetail(album.id))
        },
        onViewAllClick = { sectionType, title ->
            navController.navigate(Route.SectionDetail(sectionType.name, title))
        },
        onRandomReciterClick = {
            navController.navigate(Route.RandomReciter)
        },
        onNotificationsClick = {
            navController.navigate(Route.Notifications)
        },
        onInsightsClick = {
            navController.navigate(Route.Insights)
        },
        onProfileClick = {
            navController.navigate(Route.More)
        }
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onRefresh: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onRecentTrackClick: (HomeTrackUiState) -> Unit = {},
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onPlaylistClick: (HomePlaylistUiState) -> Unit = {},
    onAlbumClick: (HomeAlbumUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> },
    onRandomReciterClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Scaffold(
        fullScreen = false
    ) { paddingValues ->
        val isAllContentEmpty = state.playlists.isEmpty() &&
            state.recommendedReciters.isEmpty() &&
            state.recommendedAlbums.isEmpty() &&
            state.murattalAlbums.isEmpty() &&
            state.mujawwadAlbums.isEmpty()

        val isAnyLoading = state.isPlaylistsLoading ||
            state.isRecommendedRecitersLoading ||
            state.isRecommendedAlbumsLoading ||
            state.isMurattalLoading ||
            state.isMujawwadLoading

        if (state.error != null && isAllContentEmpty && !isAnyLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                NoInternetContainer(onRetry = onRetryClick)
            }
            return@Scaffold
        }

        val pagerState = rememberPagerState(pageCount = { state.playlists.size })

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            RefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(320.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // 1. Personal Greeting Header
                    homeTopHeaderItem(
                        isUserLoggedIn = state.isUserLoggedIn,
                        userName = state.userName,
                        userProfileImage = state.userProfileImage,
                        unreadNotificationsCount = state.unreadNotificationsCount,
                        onProfileClick = onProfileClick,
                        onNotificationsClick = onNotificationsClick,
                        onInsightsClick = onInsightsClick
                    )

                    // 2. Continue Listening (local history, hidden when empty)
                    continueListeningSection(
                        tracks = state.recentTracks,
                        currentPlayingTrackId = state.currentPlayingTrackId,
                        isAudioPlaying = state.isAudioPlaying,
                        onTrackClick = onRecentTrackClick,
                        isLoading = state.isRefreshing
                    )

                    // 3. Featured Curated Playlists Carousel
                    featuredPlaylistsSection(
                        pagerState = pagerState,
                        playlists = state.playlists,
                        isLoading = state.isPlaylistsLoading || state.isRefreshing,
                        onPlaylistSelected = onPlaylistClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 4. Discover Reciters + Random Reciter Pill
                    recitersSection(
                        reciters = state.recommendedReciters,
                        isLoading = state.isRecommendedRecitersLoading || state.isRefreshing,
                        onReciterClick = onReciterClick,
                        onViewAllClick = onViewAllClick,
                        onRandomReciterClick = onRandomReciterClick
                    )

                    // 5. Murattal Recitations (primary daily style)
                    murattalAlbumsSection(
                        albums = state.murattalAlbums,
                        isLoading = state.isMurattalLoading || state.isRefreshing,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 6. Recommended Albums (deduplicated)
                    recommendedAlbumsSection(
                        albums = state.recommendedAlbums,
                        isLoading = state.isRecommendedAlbumsLoading || state.isRefreshing,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 7. Mujawwad Recitations
                    mujawwadAlbumsSection(
                        albums = state.mujawwadAlbums,
                        isLoading = state.isMujawwadLoading || state.isRefreshing,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    UNSTheme {
        HomeScreenContent(
            state = HomeUiState()
        )
    }
}

@Preview
@Composable
private fun HomeScreenShimmerPreview() {
    UNSTheme {
        dev.sayed.uns.presentation.screens.home.components.HomeScreenShimmer()
    }
}

