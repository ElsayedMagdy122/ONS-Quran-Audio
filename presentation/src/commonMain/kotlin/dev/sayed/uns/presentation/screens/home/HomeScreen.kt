package dev.sayed.uns.presentation.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.components.LoadingContainer
import dev.sayed.uns.presentation.screens.home.components.*
import dev.sayed.uns.presentation.screens.home.model.PlaylistUiState
import dev.sayed.uns.presentation.utils.formatTime
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow



@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val audioPlayer: AudioPlayer = koinInject()
    val state by viewModel.screenState.collectAsState()
    val playerState by audioPlayer.playerState.collectAsState()

    val currentAudioUrl = remember(playerState.currentSource) {
        when (val source = playerState.currentSource) {
            is AudioSource.RemoteUrl -> source.url
            is AudioSource.LocalFile -> source.path
            is AudioSource.LocalResource -> source.name
            null -> null
        }
    }
    
    val isActuallyPlaying = playerState.status == dev.sayed.uns.player.AudioPlayerStatus.PLAYING

    HomeScreenContent(
        state = state,
        currentAudioUrl = currentAudioUrl,
        isAudioPlaying = isActuallyPlaying,
        onTrackClick = { track ->
            audioPlayer.play(
                AudioSource.RemoteUrl(
                    url = track.audioUrl,
                    metadata = AudioMetadata(
                        title = track.title,
                        artist = track.artist,
                        albumId = track.albumId,
                        imageUrl = track.imageUrl,
                        surahId = track.surahNumber,
                        verseTimings = track.verseTimings
                    )
                )
            )
        }
    )
}

@Composable
fun HomeScreenContent(
    state: dev.sayed.uns.presentation.screens.home.model.HomeUiState,
    currentAudioUrl: String?,
    isAudioPlaying: Boolean,
    onTrackClick: (dev.sayed.uns.presentation.screens.home.model.TrackUiState) -> Unit
) {
    val isInitialLoading = state.isPlaylistsLoading && state.isRecitersLoading &&
            state.isTracksLoading && state.isAlbumsLoading

    if (isInitialLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingContainer()
        }
        return
    }

    val randomTracks = remember(state.tracks) {
        state.tracks.shuffled().take(10)
    }

    val pagerState = rememberPagerState(pageCount = { state.playlists.size })

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.isPlaylistsLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.playlists.isNotEmpty()) {
                forYouPlayLists(
                    pagerState = pagerState,
                    playlists = state.playlists
                )
            }

            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 8.dp).padding(horizontal = 16.dp),
                    title = "Trend Reciters",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )

                if (state.isRecitersLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        items(state.reciters.size) { index ->
                            val reciter = state.reciters[index]
                            ReciterCard(
                                reciterName = reciter.name,
                                reciterImageUrl = reciter.imageUrl
                            )
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                    title = "Most Played",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )

                if (state.isTracksLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                    ) {
                        val displayTracks = state.tracks.take(6)
                        val columns = (displayTracks.size + 1) / 2

                        items(columns) { columnIndex ->
                            androidx.compose.foundation.layout.Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.width(300.dp)
                            ) {
                                val baseIndex = columnIndex * 2

                                for (i in 0 until 2) {
                                    val trackIndex = baseIndex + i
                                    if (trackIndex < displayTracks.size) {
                                        val track = displayTracks[trackIndex]

                                        TrackItem(
                                            title = "${track.surahNumber}. ${track.title}",
                                            subtitle = track.artist,
                                            duration = track.durationText,
                                            isPlaying = currentAudioUrl == track.audioUrl && isAudioPlaying,
                                            onClick = { onTrackClick(track) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                    title = "Recently Played",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )
            }

            if (state.isTracksLoading) {
                items(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(randomTracks.size) { index ->
                    val track = randomTracks[index]

                    TrackItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "${track.surahNumber}. ${track.title}",
                        subtitle = track.artist,
                        duration = track.durationText,
                        isPlaying = currentAudioUrl == track.audioUrl && isAudioPlaying,
                        onClick = { onTrackClick(track) }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    UNSTheme {
        HomeScreenContent(
            state = dev.sayed.uns.presentation.screens.home.model.HomeUiState(
                reciters = listOf(
                    dev.sayed.uns.presentation.screens.home.model.ReciterUiState("1", "Mishary", "")
                ),
                playlists = listOf(
                    dev.sayed.uns.presentation.screens.home.model.PlaylistUiState("1", "Playlist", "Desc", "")
                ),
                tracks = listOf(
                    dev.sayed.uns.presentation.screens.home.model.TrackUiState(
                        "1", "1", 1, "Surah", "Artist", "", "", "5:00", 300000, emptyList()
                    )
                ),
                isRecitersLoading = false,
                isPlaylistsLoading = false,
                isTracksLoading = false,
                isAlbumsLoading = false
            ),
            currentAudioUrl = null,
            isAudioPlaying = false,
            onTrackClick = {}
        )
    }
}
