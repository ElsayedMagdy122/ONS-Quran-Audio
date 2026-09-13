package dev.sayed.uns.presentation.home.components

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.home.model.AlbumUiState
import dev.sayed.uns.presentation.home.model.previewAlbums
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue


internal val ActiveCardWidth = 200.dp
internal val ActiveCardHeight = 260.dp
internal val InactiveCardWidth = 180.dp
internal val InactiveCardHeight = 240.dp


@Composable
fun AlbumCarousel(
    albums: List<AlbumUiState>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    onAlbumSelected: (Int) -> Unit = {}
) {
    AutoScrollingPager(pagerState, albums.size)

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
                pageSize = PageSize.Fixed(ActiveCardWidth), // every slot is always 244dp, independent of screen width
                pageSpacing = 16.dp,
                verticalAlignment = Alignment.Bottom
            ) { page ->
                val albumIndex = page % albums.size
                val album = albums[albumIndex]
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
                    AlbumCard(
                        album = album,
                        isActive = isActive,
                        pageOffsetProvider = pageOffsetProvider,
                        onClick = { onAlbumSelected(albumIndex) },
                        onPlayClick = {}
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CarouselCaption(pagerState = pagerState, albums = albums)
    }
}

/**
 * Isolated so that a page change only recomposes this small Text block —
 * not the pager or the Box constraints.
 */
@Composable
private fun CarouselCaption(
    pagerState: PagerState,
    albums: List<AlbumUiState>
) {
    val currentAlbum by remember(pagerState, albums) {
        derivedStateOf { albums.getOrNull(pagerState.currentPage % albums.size) }
    }

    currentAlbum?.let { album ->
        Text(
            text = album.title,
            style = Theme.textStyle.display.largeBold18,
            color = Theme.color.surfaces.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${album.reciterName} • ${album.riwayaName}",
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurfaceVariant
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

@Preview
@Composable
private fun AlbumCarouselPreview() {
    val pagerState = rememberPagerState(pageCount = { previewAlbums.size })
    UNSTheme {
        AlbumCarousel(
            albums = previewAlbums,
            pagerState = pagerState
        )
    }
}
