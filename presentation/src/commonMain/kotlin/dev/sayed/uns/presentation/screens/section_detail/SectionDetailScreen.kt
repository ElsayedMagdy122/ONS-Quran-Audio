package dev.sayed.uns.presentation.screens.section_detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCard
import dev.sayed.uns.presentation.screens.home.components.ReciterCard
import dev.sayed.uns.presentation.screens.home.components.PlaylistCard
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SectionDetailScreen(
    navController: NavController,
    viewModel: SectionDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            SectionDetailUiEffect.NavigateBack -> navController.popBackStack()
            is SectionDetailUiEffect.NavigateToAlbum -> {
                navController.navigate(Route.AlbumDetail(effect.albumId))
            }
            is SectionDetailUiEffect.NavigateToReciter -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }
            is SectionDetailUiEffect.NavigateToPlaylist -> {
                navController.navigate(Route.PlaylistDetail(effect.playlistId))
            }
        }
    }

    SectionDetailContent(
        state = state,
        onBackClick = viewModel::onBackClick,
        onAlbumClick = { viewModel.onAlbumClick(it.id) },
        onReciterClick = { viewModel.onReciterClick(it.id) },
        onPlaylistClick = { viewModel.onPlaylistClick(it.id) }
    )
}

@Composable
fun SectionDetailContent(
    state: SectionDetailUiState,
    onBackClick: () -> Unit,
    onAlbumClick: (dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState) -> Unit,
    onReciterClick: (dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState) -> Unit,
    onPlaylistClick: (dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState) -> Unit
) {
    Scaffold(
        topBar = {
            AppBar(
                title = state.title,
                onBackClick = onBackClick
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val adaptiveSize = when (state.sectionType) {
                    Route.SectionType.TRENDING_RECITERS -> 100.dp
                    else -> 102.dp
                }

                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(adaptiveSize),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalItemSpacing = 8.dp
                ) {
                    when (state.sectionType) {
                        Route.SectionType.PLAYLISTS -> {
                            items(state.playlists, key = { it.id }) { playlist ->
                                QuranAlbumCard(
                                    albumTitle = playlist.title,
                                    reciterName = playlist.title,
                                    imageUrl = playlist.imageUrl,
                                    riwayaName = playlist.description,
                                    cardWidth = 102.dp,
                                    imageHeight = 136.dp,
                                    onClick = { onPlaylistClick(playlist) }
                                )
                            }
                        }
                        Route.SectionType.TRENDING_RECITERS -> {
                            items(state.reciters, key = { it.id }) { reciter ->
                                ReciterCard(
                                    reciterName = reciter.name,
                                    reciterImageUrl = reciter.imageUrl,
                                    onClick = { onReciterClick(reciter) }
                                )
                            }
                        }
                        else -> {
                            items(state.albums, key = { it.id }) { album ->
                                QuranAlbumCard(
                                    albumTitle = album.title,
                                    reciterName = album.reciterName,
                                    imageUrl = album.imageUrl,
                                    riwayaName = album.riwayaName,
                                    cardWidth = 102.dp,
                                    imageHeight = 136.dp,
                                    onClick = { onAlbumClick(album) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
