package dev.sayed.uns.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import dev.sayed.uns.presentation.home.components.BlurredBackground
import dev.sayed.uns.presentation.home.components.forYouPlayLists
import dev.sayed.uns.presentation.home.model.PlaylistUiState

@Composable
fun HomeScreen(navController: NavController) {
    val playlists = remember {
        listOf(
            PlaylistUiState(
                id = "1",
                title = "المصحف المرتل",
                description = "محمود خليل الحصري • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
            ),
            PlaylistUiState(
                id = "2",
                title = "المصحف المرتل",
                description = "عبد الباسط عبد الصمد • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
            ),
            PlaylistUiState(
                id = "3",
                title = "المصحف المعلم",
                description = "المنشاوي • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg",
            )
        )
    }

    val pagerState = rememberPagerState(
        initialPage = playlists.size,
        pageCount = { Int.MAX_VALUE }
    )

    val currentPlaylist by remember(pagerState, playlists) {
        derivedStateOf { playlists.getOrNull(pagerState.currentPage % playlists.size) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        currentPlaylist?.let { playlist ->
            BlurredBackground(
                imageUrl = playlist.imageUrl,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            forYouPlayLists(
                pagerState = pagerState,
                playlists = playlists
            )
        }
    }
}
