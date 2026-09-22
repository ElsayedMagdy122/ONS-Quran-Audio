package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun PlaylistCarousel(
    playlists: List<HomePlaylistUiState>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    onPlaylistSelected: (Int) -> Unit = {}
) {
    if (playlists.isEmpty()) return

    AutoScrollingPager(pagerState, playlists.size)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val screenWidth = maxWidth
            val dynamicContentPadding = (screenWidth - ActiveCardWidth) / 2

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ActiveCardHeight),
                contentPadding = PaddingValues(horizontal = dynamicContentPadding),
                pageSize = PageSize.Fixed(ActiveCardWidth),
                pageSpacing = 16.dp,
                verticalAlignment = Alignment.Bottom
            ) { page ->
                val playlistIndex = page % playlists.size
                val playlist = playlists[playlistIndex]
                val pageOffsetProvider = remember(page) {
                    {
                        ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            .absoluteValue
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PlaylistCard(
                        playlist = playlist,
                        pageOffsetProvider = pageOffsetProvider,
                        onClick = { onPlaylistSelected(playlistIndex) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CarouselCaption(pagerState = pagerState, playlists = playlists)
    }
}

@Composable
private fun CarouselCaption(
    pagerState: PagerState,
    playlists: List<HomePlaylistUiState>
) {
    val currentPlaylist by remember(pagerState, playlists) {
        derivedStateOf { playlists.getOrNull(pagerState.currentPage % playlists.size) }
    }

    currentPlaylist?.let { playlist ->
        Text(
            text = playlist.title,
            style = Theme.textStyle.display.largeBold18,
            color = Theme.color.surfaces.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = playlist.description,
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun PlaylistCarouselPreview() {
    UNSTheme {
        PlaylistCarousel(
            playlists = listOf(
                HomePlaylistUiState("1", "Playlist 1", "Desc 1", ""),
                HomePlaylistUiState("2", "Playlist 2", "Desc 2", "")
            ),
            pagerState = rememberPagerState(pageCount = { 2 })
        )
    }
}

@Composable
private fun AutoScrollingPager(
    pagerState: PagerState,
    itemCount: Int,
    intervalMillis: Long = 3000
) {
    if (itemCount <= 1) return

    val interactionSource = pagerState.interactionSource
    var isUserInteracting by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState) {
        interactionSource.interactions.collect { interaction ->
            isUserInteracting = when (interaction) {
                is PressInteraction.Press,
                is DragInteraction.Start -> true

                else -> false
            }
        }
    }

    LaunchedEffect(isUserInteracting) {
        while (!isUserInteracting) {
            delay(intervalMillis)
            val nextPage = pagerState.currentPage + 1
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 800)
            )
        }
    }
}
