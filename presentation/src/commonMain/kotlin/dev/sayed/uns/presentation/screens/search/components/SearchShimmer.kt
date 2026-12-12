package dev.sayed.uns.presentation.screens.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.screens.album_detail.components.TrackItemShimmer
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCardShimmer
import dev.sayed.uns.presentation.screens.home.components.ReciterCardShimmer
import dev.sayed.uns.presentation.screens.search.model.SearchUiState.SearchCategory

@Composable
fun SearchCategoryShimmer(
    category: SearchCategory,
    modifier: Modifier = Modifier
) {
    when (category) {
        SearchCategory.SURAHS -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(7) {
                    TrackItemShimmer()
                }
            }
        }
        SearchCategory.ALBUMS -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(6) {
                    QuranAlbumCardShimmer()
                }
            }
        }
        SearchCategory.RECITERS -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(6) {
                    ReciterCardShimmer()
                }
            }
        }
    }
}
