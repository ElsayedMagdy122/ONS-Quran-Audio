package dev.sayed.uns.presentation.home.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.presentation.home.model.PlaylistUiState

fun LazyListScope.forYouPlayLists(
    pagerState: PagerState,
    playlists: List<PlaylistUiState>,
    modifier: Modifier = Modifier
) {
    item {
        Box(modifier = modifier) {
            PlaylistCarousel(
                playlists = playlists,
                pagerState = pagerState,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp).height(340.dp)
            )
            HomeHeader(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).align(
                    Alignment.TopCenter
                )
            )
        }
    }
}
