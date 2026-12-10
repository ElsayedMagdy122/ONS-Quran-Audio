package dev.sayed.uns.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.library.components.CreateListBottomSheet
import dev.sayed.uns.presentation.screens.library.components.EmptyListContainer
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.screens.library.components.SectionHeader
import dev.sayed.uns.presentation.screens.library.model.LibraryItemUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryUiEffect
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_history_24

@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = koinViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is LibraryUiEffect.NavigateToDetail -> {
                navController.navigate(
                    dev.sayed.uns.presentation.navigation.Route.LibraryListDetail(
                        effect.title
                    )
                )
            }

            else -> {}
        }
    }

    LibraryScreenContent(
        screenState = screenState,
        listener = viewModel
    )
}

@Composable
fun LibraryScreenContent(
    screenState: LibraryUiState,
    listener: LibraryInteractionListener
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.color.surfaces.surface)
    ) {
        RefreshBox(
            isRefreshing = screenState.isLoading && (screenState.lists.isNotEmpty() || screenState.favorites.isNotEmpty() || screenState.history.isNotEmpty()),
            onRefresh = { /* Live flow observed */ },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                AppBar(title = "Library")

                if (screenState.isLoading && screenState.lists.isEmpty() && screenState.favorites.isEmpty() && screenState.history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        dev.sayed.uns.designsystem.components.CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Theme.color.surfaces.surface),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        item { ListsSection(listener, screenState) }
                        item { FavoriteSection(screenState, listener) }
                        item { HistorySection(screenState, listener) }
                    }
                }
            }
        }

        CreateListBottomSheet(
            isVisible = screenState.showCreateListBottomSheet,
            onDismiss = listener::onDismissCreateListBottomSheet,
            listName = screenState.listName,
            onValueChange = listener::onListValueChange,
            onSubmitClick = listener::onSubmitCreateListClick
        )
    }
}

@Composable
fun ListsSection(
    listener: LibraryInteractionListener,
    screenState: LibraryUiState
) {
    Column {
        SectionHeader(
            sectionTitle = "Watchlist",
            onSectionClick = listener::onListsViewAllClick
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            if (screenState.lists.isEmpty()) {
                item {
                    EmptyListContainer(
                        modifier = Modifier.width(158.dp),
                        onClick = listener::onAddListClick
                    )
                }
            }
            items(screenState.lists) { list ->
                ListContainer(
                    modifier = Modifier.width(158.dp),
                    numberOfItems = list.itemCount.toLong(),
                    listName = list.title,
                    onListClicked = listener::onListsViewAllClick
                )
            }
        }
    }
}

@Composable
fun FavoriteSection(
    screenState: LibraryUiState,
    listener: LibraryInteractionListener
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionHeader(
            sectionTitle = "Favorites",
            sectionDescription = if (screenState.favorites.isEmpty()) "This list has empty" else "${screenState.favorites.size} tracks",
            leadingIcon = painterResource(Res.drawable.ic_heart_not_selected),
            onSectionClick = listener::onFavoritesViewAllClick
        )

        if (screenState.favorites.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                val isTablet = maxWidth >= 600.dp
                val maxItems = if (isTablet) 10 else 6
                val favoritesList = screenState.favorites.take(maxItems)

                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(favoritesList, key = { it.id }) { item ->
                        val isPlaying = screenState.isPlaying && screenState.currentPlayingTrackId == item.id
                        Box(
                            modifier = Modifier.width(320.dp)
                        ) {
                            FavoriteTrackCell(
                                item = item,
                                isPlaying = isPlaying,
                                onClick = { listener.onTrackClick(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteTrackCell(
    item: LibraryItemUiState,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val trackOptionsViewModel = LocalTrackOptionsViewModel.current
    TrackItem(
        title = item.title,
        subtitle = item.subtitle,
        duration = item.subtitle,
        trackNumber = item.surahNumber.toString().padStart(2, '0'),
        albumName = item.subtitle,
        isPlaying = isPlaying,
        onClick = onClick,
        onMoreClick = {
            trackOptionsViewModel?.openOptions(
                SurahTrack(
                    id = item.id,
                    albumId = item.albumId,
                    surahNumber = item.surahNumber,
                    title = item.title,
                    audioUrl = item.audioUrl,
                    durationMs = 0L,
                    hasVerseTiming = false,
                    verseTimings = null,
                    album = null
                )
            )
        }
    )
}

@Composable
fun HistorySection(
    screenState: LibraryUiState,
    listener: LibraryInteractionListener
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionHeader(
            sectionTitle = "History",
            sectionDescription = if (screenState.history.isEmpty()) "This list has empty" else "${screenState.history.size} tracks",
            leadingIcon = painterResource(Res.drawable.ic_history_24),
            onSectionClick = listener::onHistoryViewAllClick
        )

        if (screenState.history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                screenState.history.take(10).forEach { item ->
                    val isPlaying =
                        screenState.isPlaying && screenState.currentPlayingTrackId == item.id
                    val trackOptionsViewModel = LocalTrackOptionsViewModel.current
                    TrackItem(
                        title = item.title,
                        subtitle = item.subtitle,
                        duration = item.subtitle,
                        trackNumber = item.surahNumber.toString().padStart(2, '0'),
                        albumName = item.subtitle,
                        isPlaying = isPlaying,
                        onClick = { listener.onTrackClick(item.id) },
                        onMoreClick = {
                            trackOptionsViewModel?.openOptions(
                                SurahTrack(
                                    id = item.id,
                                    albumId = item.albumId,
                                    surahNumber = item.surahNumber,
                                    title = item.title,
                                    audioUrl = item.audioUrl,
                                    durationMs = 0L,
                                    hasVerseTiming = false,
                                    verseTimings = null,
                                    album = null
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun LibraryScreenPreview() {
    UNSTheme {
        LibraryScreenContent(
            screenState = LibraryUiState(),
            listener = object : LibraryInteractionListener {
                override fun onListsViewAllClick() {}
                override fun onFavoritesViewAllClick() {}
                override fun onHistoryViewAllClick() {}
                override fun onAddListClick() {}
                override fun onDismissCreateListBottomSheet() {}
                override fun onListValueChange(name: String) {}
                override fun onSubmitCreateListClick() {}
                override fun onTrackClick(trackId: String) {}
            }
        )
    }
}
