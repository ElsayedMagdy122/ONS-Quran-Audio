package dev.sayed.uns.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.components.forYouPlayLists
import dev.sayed.uns.presentation.screens.home.components.mujawwadAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.murattalAlbumsSection
import dev.sayed.uns.presentation.screens.home.components.recitersSection
import dev.sayed.uns.presentation.screens.home.components.recommendedAlbumsSection
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.retry

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    HomeScreenContent(
        state = state,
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
        }
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onRetryClick: () -> Unit = {},
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onPlaylistClick: (HomePlaylistUiState) -> Unit = {},
    onAlbumClick: (HomeAlbumUiState) -> Unit = {},
    onViewAllClick: (dev.sayed.uns.presentation.navigation.Route.SectionType, String) -> Unit = { _, _ -> }
) {
    val isInitialLoading = state.isPlaylistsLoading && state.isTrendingRecitersLoading &&
            state.isRecommendedAlbumsLoading

    if (isInitialLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.error != null && state.playlists.isEmpty() && state.trendingReciters.isEmpty() && state.recommendedAlbums.isEmpty() && state.murattalAlbums.isEmpty() && state.mujawwadAlbums.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = state.error,
                    style = Theme.textStyle.headline.mediumMedium16,
                    color = Theme.color.surfaces.onSurface,
                    textAlign = TextAlign.Center
                )
                Button(
                    text = stringResource(Res.string.retry),
                    onClick = onRetryClick,
                    modifier = Modifier.width(200.dp)
                )
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { state.playlists.size })

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(320.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Playlists (Featured / System Curated)
            forYouPlayLists(
                pagerState = pagerState,
                playlists = state.playlists,
                isLoading = state.isPlaylistsLoading,
                onPlaylistSelected = onPlaylistClick,
                onViewAllClick = onViewAllClick
            )

            // 2. Trending Reciters
            recitersSection(
                reciters = state.trendingReciters,
                isLoading = state.isTrendingRecitersLoading,
                onReciterClick = onReciterClick,
                onViewAllClick = onViewAllClick
            )

            // 3. Recommended Albums
            recommendedAlbumsSection(
                albums = state.recommendedAlbums,
                isLoading = state.isRecommendedAlbumsLoading,
                onAlbumClick = onAlbumClick,
                onViewAllClick = onViewAllClick
            )

            // 4. Murattal Albums
            murattalAlbumsSection(
                albums = state.murattalAlbums,
                isLoading = state.isMurattalLoading,
                onAlbumClick = onAlbumClick,
                onViewAllClick = onViewAllClick
            )

            // 5. Mujawwad Albums
            mujawwadAlbumsSection(
                albums = state.mujawwadAlbums,
                isLoading = state.isMujawwadLoading,
                onAlbumClick = onAlbumClick,
                onViewAllClick = onViewAllClick
            )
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
