package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.pager.rememberPagerState
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.PlaylistUiState
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun PlaylistCarousel(
    playlists: List<PlaylistUiState>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    onPlaylistSelected: (Int) -> Unit = {}
) {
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
                val isActive by remember(page) {
                    derivedStateOf { pageOffsetProvider().coerceIn(0f, 1f) < 0.5f }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PlaylistCard(
                        playlist = playlist,
                        isActive = isActive,
                        pageOffsetProvider = pageOffsetProvider,
                        onClick = { onPlaylistSelected(playlistIndex) },
                        onPlayClick = {}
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
    playlists: List<PlaylistUiState>
) {
    val currentPlaylist by remember(pagerState, playlists) {
        derivedStateOf { playlists.getOrNull(pagerState.currentPage % playlists.size) }
    }

    currentPlaylist?.let { playlist ->
        Text(
            text = playlist.title,
            style = Theme.textStyle.display.largeBold18,
            color = Theme.color.surfaces.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = playlist.description,
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurfaceVariant
        )
    }
}

@Preview
@Composable
private fun PlaylistCarouselPreview() {
    UNSTheme {
        PlaylistCarousel(
            playlists = listOf(
                PlaylistUiState("1", "Playlist 1", "Desc 1", ""),
                PlaylistUiState("2", "Playlist 2", "Desc 2", "")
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
