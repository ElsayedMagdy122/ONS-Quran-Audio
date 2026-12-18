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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.components.homeHeaderSection
import dev.sayed.uns.presentation.screens.home.components.mostPlayedAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.mujawwadAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.mujawwadRecitersSection
import dev.sayed.uns.presentation.screens.home.components.murattalAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.playlistsSection
import dev.sayed.uns.presentation.screens.home.components.recitersSection
import dev.sayed.uns.presentation.screens.home.components.recommendedAlbumsSection
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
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
        onReciterClick = { reciter ->
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.ReciterDetail(reciter.id))
        },
        onPlaylistClick = { playlist ->
            navController.navigate(
                dev.sayed.uns.presentation.navigation.Route.PlaylistDetail(
                    playlist.id
                )
            )
        },
        onAlbumClick = { album ->
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.AlbumDetail(album.id))
        },
        onViewAllClick = { sectionType, title ->
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.SectionDetail(sectionType.name, title))
        },
        onRandomReciterClick = {
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.RandomReciter)
        },
        onNotificationsClick = {
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.Notifications)
        },
        onInsightsClick = {
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.Insights)
        },
        onProfileClick = {
            navController.navigate(dev.sayed.uns.presentation.navigation.Route.More)
        }
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onRefresh: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onPlaylistClick: (HomePlaylistUiState) -> Unit = {},
    onAlbumClick: (HomeAlbumUiState) -> Unit = {},
    onViewAllClick: (dev.sayed.uns.presentation.navigation.Route.SectionType, String) -> Unit = { _, _ -> },
    onRandomReciterClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Scaffold(
        fullScreen = false
    ) { paddingValues ->
        if (state.error != null && state.playlists.isEmpty() && state.recommendedReciters.isEmpty() && state.recommendedAlbums.isEmpty() && state.murattalAlbums.isEmpty() && state.mujawwadAlbums.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                dev.sayed.uns.presentation.components.NoInternetContainer(
                    onRetry = onRetryClick
                )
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
                    contentPadding = PaddingValues(bottom = 128.dp)
                ) {
                    // 1. Home Header (App Bar) - Always visible at top
                    homeHeaderSection(
                        isUserLoggedIn = state.isUserLoggedIn,
                        userName = state.userName,
                        userProfileImage = state.userProfileImage,
                        unreadNotificationsCount = state.unreadNotificationsCount,
                        onProfileClick = onProfileClick,
                        onNotificationsClick = onNotificationsClick,
                        onInsightsClick = onInsightsClick
                    )

                    // 2. Playlists Carousel (Featured / System Curated)
                    playlistsSection(
                        pagerState = pagerState,
                        playlists = state.playlists,
                        isLoading = state.isPlaylistsLoading,
                        onPlaylistSelected = onPlaylistClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 2. Recommended Reciters
                    recitersSection(
                        reciters = state.recommendedReciters,
                        isLoading = state.isRecommendedRecitersLoading,
                        onReciterClick = onReciterClick,
                        onViewAllClick = onViewAllClick,
                        onRandomReciterClick = onRandomReciterClick
                    )

                    // 3. Recommended Albums
                    recommendedAlbumsSection(
                        albums = state.recommendedAlbums,
                        isLoading = state.isRecommendedAlbumsLoading,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 4. Most Listened Albums (الألبومات الأكثر استماعاً)
                    mostPlayedAlbumsSection(
                        albums = state.mostPlayedAlbums,
                        isLoading = state.isMostPlayedAlbumsLoading,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 4. Mujawwad Reciters
                    mujawwadRecitersSection(
                        reciters = state.mujawwadReciters,
                        isLoading = state.isMujawwadRecitersLoading,
                        onReciterClick = onReciterClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 5. Mujawwad Albums
                    mujawwadAlbumsSection(
                        albums = state.mujawwadAlbums,
                        isLoading = state.isMujawwadLoading,
                        onAlbumClick = onAlbumClick,
                        onViewAllClick = onViewAllClick
                    )

                    // 6. Murattal Albums
                    murattalAlbumsSection(
                        albums = state.murattalAlbums,
                        isLoading = state.isMurattalLoading,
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
