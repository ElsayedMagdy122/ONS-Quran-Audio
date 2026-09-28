package dev.sayed.uns.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.library.components.CreateListBottomSheet
import dev.sayed.uns.presentation.screens.library.components.EmptyListContainer
import dev.sayed.uns.presentation.screens.library.components.FavoriteSection
import dev.sayed.uns.presentation.screens.library.components.HistorySection
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.screens.library.components.SectionHeader
import dev.sayed.uns.presentation.screens.library.model.LibraryUiEffect
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = koinViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LibraryUiEffect.NavigateToListDetail -> {
                navController.navigate(dev.sayed.uns.presentation.navigation.Route.LibraryListDetail("Watchlist"))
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
    listener: LibraryViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.color.surfaces.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AppBar(title = "Library")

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
    listener: LibraryViewModel,
    screenState: LibraryUiState
) {
    Column {
        SectionHeader(
            sectionTitle = "Watchlist",
            onSectionClick = listener::onListsViewAllClick
        )
        Spacer(modifier = Modifier.height(12.dp))

        val totalItems = if (screenState.lists.isEmpty()) 1 else screenState.lists.size
        val rows = (totalItems + 1) / 2
        val rowHeight = 160.dp
        val calculatedHeight = (rowHeight * rows) + (12.dp * (rows - 1))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(158.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(calculatedHeight.coerceAtLeast(160.dp)),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            userScrollEnabled = false
        ) {
            if (screenState.lists.isEmpty()) {
                item {
                    EmptyListContainer(onClick = listener::onAddListClick)
                }
            }
            items(screenState.lists) { list ->
                ListContainer(
                    numberOfItems = list.itemCount.toLong(),
                    listName = list.title,
                    onListClicked = {
                        listener.onListsViewAllClick()
                    }
                )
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
            listener = LibraryViewModel()
        )
    }
}
