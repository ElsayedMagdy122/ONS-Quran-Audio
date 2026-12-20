package dev.sayed.uns.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.sayed.uns.presentation.screens.library.components.DownloadedTrackItem
import dev.sayed.uns.presentation.screens.library.components.EmptyListContainer
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.screens.library.components.SectionHeader
import dev.sayed.uns.presentation.screens.library.model.LibraryItemUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryUiEffect
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel

@Composable
fun LibraryScreen(
    navController: NavController,
    rootNavController: NavController = navController,
    viewModel: LibraryViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()
    var isSubscriptionSheetOpen by remember { mutableStateOf(false) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is LibraryUiEffect.NavigateToDetail -> {
                navController.navigate(
                    dev.sayed.uns.presentation.navigation.Route.LibraryListDetail(
                        effect.title
                    )
                )
            }
            LibraryUiEffect.OpenSubscriptionPaywall -> {
                isSubscriptionSheetOpen = true
            }
            else -> {}
        }
    }

    LibraryScreenContent(
        screenState = screenState,
        listener = viewModel
    )

    SubscriptionBottomSheet(
        isOpen = isSubscriptionSheetOpen,
        onDismiss = { isSubscriptionSheetOpen = false },
        viewModel = subscriptionViewModel,
        reason = SubscriptionPaywallReason.PLAYLIST_LIMIT,
        onNavigateToLogin = { rootNavController.navigate(Route.LoginRoute) },
        onNavigateToSignUp = { rootNavController.navigate(Route.SignUpRoute) }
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
            isRefreshing = screenState.isLoading && (screenState.lists.isNotEmpty() || screenState.favorites.isNotEmpty() || screenState.history.isNotEmpty() || screenState.downloads.isNotEmpty()),
            onRefresh = { /* Live flow observed */ },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                AppBar(title = stringResource(Res.string.library_title))

                if (screenState.isLoading && screenState.lists.isEmpty() && screenState.favorites.isEmpty() && screenState.history.isEmpty() && screenState.downloads.isEmpty()) {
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
                        item { DownloadsSection(screenState, listener) }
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

        if (screenState.showDeleteConfirmDialog) {
            BottomSheet(
                isVisible = true,
                onDismiss = listener::onDeleteDismiss
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.delete_download),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface
                    )
                    Text(
                        text = stringResource(Res.string.confirm_delete_download),
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .noRippleClickable(listener::onDeleteDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "إلغاء",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .noRippleClickable(listener::onDeleteConfirm),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "حذف",
                                style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListsSection(
    listener: LibraryInteractionListener,
    screenState: LibraryUiState
) {
    Column {
        SectionHeader(
            sectionTitle = stringResource(Res.string.watchlist_title),
            onSectionClick = listener::onListsViewAllClick
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item {
                EmptyListContainer(
                    modifier = Modifier.width(158.dp),
                    onClick = listener::onAddListClick
                )
            }
            items(screenState.lists) { list ->
                ListContainer(
                    modifier = Modifier.width(158.dp),
                    numberOfItems = list.itemCount.toLong(),
                    listName = list.title,
                    onListClicked = { listener.onPlaylistClick(list.id, list.title) }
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
    SectionHeader(
        sectionTitle = stringResource(Res.string.favorites_title),
        sectionDescription = if (screenState.favorites.isEmpty()) stringResource(Res.string.empty_list_message) else "${screenState.favorites.size} ${stringResource(Res.string.tracks_count)}",
        leadingIcon = painterResource(Res.drawable.ic_heart_not_selected),
        onSectionClick = listener::onFavoritesViewAllClick
    )
}

@Composable
fun HistorySection(
    screenState: LibraryUiState,
    listener: LibraryInteractionListener
) {
    SectionHeader(
        sectionTitle = stringResource(Res.string.history_title),
        sectionDescription = if (screenState.history.isEmpty()) stringResource(Res.string.empty_list_message) else "${screenState.history.size} ${stringResource(Res.string.tracks_count)}",
        leadingIcon = painterResource(Res.drawable.ic_history_24),
        onSectionClick = listener::onHistoryViewAllClick
    )
}

@Composable
fun DownloadsSection(
    screenState: LibraryUiState,
    listener: LibraryInteractionListener
) {
    SectionHeader(
        sectionTitle = stringResource(Res.string.downloads_title),
        sectionDescription = if (screenState.downloads.isEmpty()) stringResource(Res.string.empty_list_message) else "${screenState.downloads.size} ${stringResource(Res.string.tracks_count)}",
        leadingIcon = painterResource(Res.drawable.ic_downloaded_tracks),
        onSectionClick = listener::onDownloadsViewAllClick
    )
}

@Preview
@Composable
private fun LibraryScreenPreview() {
    UNSTheme {
        LibraryScreenContent(
            screenState = LibraryUiState(),
            listener = object : LibraryInteractionListener {
                override fun onListsViewAllClick() {}
                override fun onPlaylistClick(playlistId: String, playlistTitle: String) {}
                override fun onFavoritesViewAllClick() {}
                override fun onHistoryViewAllClick() {}
                override fun onDownloadsViewAllClick() {}
                override fun onDeleteDownload(trackId: String) {}
                override fun onDeleteConfirm() {}
                override fun onDeleteDismiss() {}
                override fun onAddListClick() {}
                override fun onDismissCreateListBottomSheet() {}
                override fun onListValueChange(name: String) {}
                override fun onSubmitCreateListClick() {}
                override fun onTrackClick(trackId: String) {}
            }
        )
    }
}
