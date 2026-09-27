package dev.sayed.uns.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import dev.sayed.uns.presentation.screens.library.components.EmptyListContainer
import dev.sayed.uns.presentation.screens.library.components.FavoriteSection
import dev.sayed.uns.presentation.screens.library.components.HistorySection
import dev.sayed.uns.presentation.screens.library.components.SectionHeader
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = koinViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()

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
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item { EmptyListContainer(onClick = listener::onAddListClick) }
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
