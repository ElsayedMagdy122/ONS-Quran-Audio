package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay

@Composable
fun PlaylistCarousel(
    playlists: List<HomePlaylistUiState>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    onPlaylistSelected: (HomePlaylistUiState) -> Unit = {}
) {
    if (playlists.isEmpty()) return

    AutoScrollingPager(pagerState, playlists.size)

    val currentPlaylist = playlists.getOrNull(pagerState.currentPage % playlists.size)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(PlaylistCarouselHeight)
    ) {
        val sidePadding = (maxWidth - ActiveCardWidth) / 2

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = sidePadding),
            pageSize = PageSize.Fixed(ActiveCardWidth),
            pageSpacing = 0.dp,
            verticalAlignment = Alignment.Top
        ) { page ->
            val playlist = playlists[page % playlists.size]

            val fraction = 1f - ((pagerState.currentPage - page) +
                    pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)

            PlaylistCard(
                playlist = playlist,
                fraction = fraction,
                onClick = { onPlaylistSelected(playlist) }
            )
        }

        AnimatedContent(
            targetState = currentPlaylist,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = ActiveCardHeight + 6.dp),
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(220))
            },
            label = "PlaylistCaptionAnimation"
        ) { playlist ->
            if (playlist != null) {
                Column(
                    modifier = Modifier
                        .width(ActiveCardWidth)
                        .wrapContentHeight()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = playlist.title,
                        style = Theme.textStyle.display.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = playlist.description,
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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
internal fun AutoScrollingPager(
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
