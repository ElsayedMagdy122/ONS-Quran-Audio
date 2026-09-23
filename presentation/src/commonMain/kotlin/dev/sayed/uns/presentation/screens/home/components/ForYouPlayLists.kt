package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow

fun LazyStaggeredGridScope.forYouPlayLists(
    pagerState: PagerState,
    playlists: List<HomePlaylistUiState>,
    modifier: Modifier = Modifier
) {
    item(span = StaggeredGridItemSpan.FullLine) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            HomeHeader()

            SectionTitle(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 12.dp),
                title = "Handpicked by System",
                trailingText = "See all",
                trailingIcon = Res.drawable.ic_arrow
            )

            PlaylistCarousel(
                playlists = playlists,
                pagerState = pagerState,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}
