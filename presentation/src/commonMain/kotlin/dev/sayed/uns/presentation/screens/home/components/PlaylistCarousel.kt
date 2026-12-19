package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.default_playlist_description

private const val MAX_INDICATOR_DOTS = 6

@Composable
fun PlaylistCarousel(
    playlists: List<HomePlaylistUiState>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    onPlaylistSelected: (HomePlaylistUiState) -> Unit = {}
) {
    if (playlists.isEmpty()) return

    AutoScrollingPager(pagerState = pagerState, itemCount = playlists.size)

    val currentIndex = pagerState.currentPage % playlists.size
    val currentPlaylist = playlists.getOrNull(currentIndex)
    val defaultDescription = stringResource(Res.string.default_playlist_description)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(ActiveCardHeight + 16.dp)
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
        }

        AnimatedContent(
            targetState = currentPlaylist,
            transitionSpec = {
                fadeIn(tween(260)) togetherWith fadeOut(tween(220))
            },
            label = "PlaylistCaptionAnimation"
        ) { playlist ->
            if (playlist != null) {
                Column(
                    modifier = Modifier
                        .width(ActiveCardWidth)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = playlist.title,
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = playlist.description.ifBlank { defaultDescription },
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (playlists.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            PlaylistPagerIndicator(
                pageCount = playlists.size.coerceAtMost(MAX_INDICATOR_DOTS),
                currentPage = currentIndex % playlists.size.coerceAtMost(MAX_INDICATOR_DOTS)
            )
        }
    }
}

@Composable
private fun PlaylistPagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 6.dp,
                animationSpec = tween(durationMillis = 250),
                label = "IndicatorDotWidth"
            )
            val color = if (isSelected) {
                Theme.color.brand.primary
            } else {
                Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.35f)
            }
            Box(
                modifier = Modifier
                    .width(width)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Preview
@Composable
private fun PlaylistCarouselPreview() {
    UNSTheme {
        PlaylistCarousel(
            playlists = listOf(
                HomePlaylistUiState("1", "مختارات الفجر", "تلاوات هادئة لبداية يومك", ""),
                HomePlaylistUiState("2", "تلاوات خاشعة", "أجمل المقاطع المختارة", "")
            ),
            pagerState = rememberPagerState(pageCount = { 2 })
        )
    }
}

@Composable
internal fun AutoScrollingPager(
    pagerState: PagerState,
    itemCount: Int,
    intervalMillis: Long = 5500L
) {
    if (itemCount <= 1) return

    val interactionSource = pagerState.interactionSource
    var isUserInteracting by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState) {
        interactionSource.interactions.collect { interaction ->
            isUserInteracting = when (interaction) {
                is PressInteraction.Press,
                is DragInteraction.Start -> true
                is PressInteraction.Release,
                is PressInteraction.Cancel,
                is DragInteraction.Stop,
                is DragInteraction.Cancel -> false
                else -> isUserInteracting
            }
        }
    }

    LaunchedEffect(isUserInteracting, itemCount) {
        while (!isUserInteracting) {
            delay(intervalMillis)
            val nextPage = (pagerState.currentPage + 1) % itemCount
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 700)
            )
        }
    }
}
