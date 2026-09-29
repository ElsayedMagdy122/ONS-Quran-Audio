package dev.sayed.uns.presentation.screens.lyrics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsBackgroundSection
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsBottomControllerSection
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsVersesSection
import dev.sayed.uns.presentation.screens.player.PlayerViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LyricsScreen(
    navController: NavController,
    audioPlayer: AudioPlayer,
    viewModel: LyricsViewModel = koinViewModel(),
    playerViewModel: PlayerViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val playerScreenState by playerViewModel.screenState.collectAsState()

    val verseTimings = state.verseTimings
    val currentSurah = state.currentSurah
    val isSurahLoading = state.isSurahLoading

    val currentSource = playerState.currentSource
    val metadata = currentSource?.metadata

    val activeVerseNumber = state.activeVerseNumber

    val lazyListState = rememberLazyListState()

    // Automatically scroll to the active verse item smoothly centered in viewport
    if (currentSurah != null && activeVerseNumber != -1) {
        val activeIndex = currentSurah.verses.indexOfFirst { it.verseNumber == activeVerseNumber }
        if (activeIndex != -1) {
            LaunchedEffect(activeVerseNumber) {
                lazyListState.animateScrollToItem(activeIndex, scrollOffset = -350)
            }
        }
    }

    Scaffold(
        fullScreen = true,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LyricsBackgroundSection(imageUrl = metadata?.imageUrl)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppBar(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onBackClick = { navController.popBackStack() },
                    title = metadata?.title ?: "Lyrics",
                    contentColor = Theme.color.surfaces.onSurface
                )

                LyricsVersesSection(
                    currentSurah = currentSurah,
                    isSurahLoading = isSurahLoading,
                    activeVerseNumber = activeVerseNumber,
                    lazyListState = lazyListState,
                    onVerseClick = { verseNum ->
                        val timing = verseTimings.find { it.verseNumber == verseNum.toInt() }
                        if (timing != null) {
                            audioPlayer.seekTo(timing.startTimeMs)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                val progress = if (playerState.durationMs > 0) playerState.currentPositionMs.toFloat() / playerState.durationMs else 0f

                LyricsBottomControllerSection(
                    metadata = metadata,
                    playerStatus = playerState.status,
                    repeatMode = playerState.repeatMode,
                    shuffleEnabled = playerState.shuffleEnabled,
                    currentPositionMs = playerState.currentPositionMs,
                    durationMs = playerState.durationMs,
                    progress = progress,
                    isFavorite = playerScreenState.isFavorite,
                    onFavoriteClick = {
                        metadata?.id?.let { trackId ->
                            playerViewModel.onFavoriteClick(trackId)
                        }
                    },
                    onProgressChange = { newProgress ->
                        audioPlayer.seekTo((newProgress * playerState.durationMs).toLong())
                    },
                    onRepeatClick = {
                        audioPlayer.setRepeatMode(if (playerState.repeatMode == RepeatMode.OFF) RepeatMode.ALL else RepeatMode.OFF)
                    },
                    onPreviousClick = { audioPlayer.previous() },
                    onPlayPauseClick = {
                        if (playerState.status == AudioPlayerStatus.PLAYING) {
                            audioPlayer.pause()
                        } else {
                            audioPlayer.resume()
                        }
                    },
                    onNextClick = { audioPlayer.next() },
                    onShuffleClick = {
                        audioPlayer.setShuffleEnabled(!playerState.shuffleEnabled)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
