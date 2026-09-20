package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.screens.home.model.PlaylistUiState

fun LazyStaggeredGridScope.forYouPlayLists(
    pagerState: PagerState,
    playlists: List<PlaylistUiState>,
    modifier: Modifier = Modifier
) {
    item(span = StaggeredGridItemSpan.FullLine) {
        val currentPlaylist by remember(pagerState, playlists) {
            derivedStateOf {
                if (playlists.isEmpty()) null
                else playlists.getOrNull(pagerState.currentPage)
            }
        }

        Box(modifier = modifier.fillMaxWidth()) {
            currentPlaylist?.let { playlist ->
                BlurredBackground(
                    imageUrl = playlist.imageUrl,
                    height = 320.dp
                )
            }
            PlaylistCarousel(
                playlists = playlists,
                pagerState = pagerState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 24.dp)
                    .height(280.dp)
            )
//            HomeHeader(
//                modifier = Modifier
//                    .statusBarsPadding()
//                    .padding(horizontal = 16.dp, vertical = 8.dp)
//                    .align(Alignment.TopCenter)
//            )
        }
    }
}
