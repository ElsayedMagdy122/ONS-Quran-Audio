package dev.sayed.uns.presentation.home.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.home.model.PlaylistUiState

fun LazyListScope.forYouPlayLists(
    pagerState: PagerState,
    playlists: List<PlaylistUiState>
) {
    item {
        HomeHeader(modifier = Modifier.padding(horizontal = 16.dp))
    }
    item {
        PlaylistCarousel(
            playlists = playlists,
            pagerState = pagerState,
            modifier = Modifier.height(340.dp)
        )
    }
}
