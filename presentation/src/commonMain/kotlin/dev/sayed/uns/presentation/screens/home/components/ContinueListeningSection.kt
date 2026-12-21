package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.home.model.HomeTrackUiState
import dev.sayed.uns.presentation.utils.getSurahArabicName
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.continue_listening
import uns.presentation.generated.resources.unknown_reciter
import uns.presentation.generated.resources.uns_app_icon

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

fun LazyStaggeredGridScope.continueListeningSection(
    tracks: List<HomeTrackUiState>,
    currentPlayingTrackId: String?,
    isAudioPlaying: Boolean,
    onTrackClick: (HomeTrackUiState) -> Unit,
    isLoading: Boolean = false
) {
    if (!isLoading && tracks.isEmpty()) return

    item(
        key = "continue_listening_section",
        span = StaggeredGridItemSpan.FullLine
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "ContinueListeningSectionTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer(hasSeeAll = false)
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(3) {
                                ContinueListeningCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            title = stringResource(Res.string.continue_listening)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = tracks,
                                key = { it.id }
                            ) { track ->
                                val isThisPlaying = isAudioPlaying && currentPlayingTrackId == track.id
                                ContinueListeningCard(
                                    track = track,
                                    isPlaying = isThisPlaying,
                                    onClick = { onTrackClick(track) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContinueListeningCard(
    track: HomeTrackUiState,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val validSurahNumber = track.surahNumber.takeIf { it in 1..114 } ?: 1
    val displayTitle = if (track.title.isBlank() || track.title.toIntOrNull() != null) {
        getSurahArabicName(validSurahNumber)
    } else {
        track.title
    }
    val displayArtist = track.artist.ifBlank { stringResource(Res.string.unknown_reciter) }

    val containerColor = if (isPlaying) {
        Theme.color.brand.primary.copy(alpha = 0.14f)
    } else {
        Theme.color.surfaces.surfaceContainer
    }

    Row(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                model = track.imageUrl.takeIf { it.isNotBlank() },
                contentDescription = displayTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Theme.color.surfaces.overlay.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    AudioWaveIndicator(modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = displayTitle,
                style = Theme.textStyle.title.largeBold14,
                color = if (isPlaying) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = displayArtist,
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun ContinueListeningCardPreview() {
    UNSTheme {
        ContinueListeningCard(
            track = HomeTrackUiState(
                id = "1",
                albumId = "1",
                surahNumber = 18,
                title = "الكهف",
                artist = "مشاري راشد العفاسي",
                imageUrl = "",
                audioUrl = "",
                durationText = "32:10",
                durationMs = 1930000L
            ),
            isPlaying = true,
            onClick = {}
        )
    }
}
