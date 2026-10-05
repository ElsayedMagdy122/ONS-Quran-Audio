package dev.sayed.uns.presentation.screens.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.SleepTimerOption
import dev.sayed.uns.presentation.screens.lyrics.LyricsViewModel
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsBackgroundSection
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsBottomControllerSection
import dev.sayed.uns.presentation.screens.lyrics.components.LyricsVersesSection
import dev.sayed.uns.presentation.screens.player.components.PlaybackSpeedBottomSheet
import dev.sayed.uns.presentation.screens.player.components.PlayerArtworkSection
import dev.sayed.uns.presentation.screens.player.components.PlayerBackgroundSection
import dev.sayed.uns.presentation.screens.player.components.PlayerControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerProgressBar
import dev.sayed.uns.presentation.screens.player.components.PlayerSecondaryControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerTopBar
import dev.sayed.uns.presentation.screens.player.components.PlayerTrackInfo
import dev.sayed.uns.presentation.screens.player.components.SleepTimerBottomSheet
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerTrackUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PlayerScreen(
    navController: NavController,
    viewModel: PlayerViewModel = koinViewModel(),
    lyricsViewModel: LyricsViewModel = koinViewModel()
) {
    val state by viewModel.playerState.collectAsState()
    val screenState by viewModel.screenState.collectAsState()
    val lyricsState by lyricsViewModel.screenState.collectAsState()

    var isLyricsExpanded by remember { mutableStateOf(false) }
    var offsetY by remember { mutableStateOf(0f) }

    val density = LocalDensity.current
    val dragThreshold = with(density) { 200.dp.toPx() }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PlayerUiEffect.NavigateBack -> {
                if (isLyricsExpanded) {
                    isLyricsExpanded = false
                } else {
                    navController.popBackStack()
                }
            }

            is PlayerUiEffect.ExpandLyrics -> {
                isLyricsExpanded = true
            }

            is PlayerUiEffect.ShowError -> {}
            is PlayerUiEffect.ShowSnackbar -> {}
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    offsetY += delta
                },
                onDragStopped = {
                    if (offsetY < -dragThreshold) {
                        isLyricsExpanded = true
                    } else if (offsetY > dragThreshold) {
                        if (isLyricsExpanded) {
                            isLyricsExpanded = false
                        } else {
                            navController.popBackStack()
                        }
                    }
                    offsetY = 0f
                }
            ),
        fullScreen = true,
        isBottomBarVisible = false
    ) {
        AnimatedContent(
            targetState = isLyricsExpanded,
            transitionSpec = {
                (slideInVertically(
                    initialOffsetY = { if (targetState) it else -it },
                    animationSpec = tween(400, easing = EaseOutCubic)
                ) + fadeIn(animationSpec = tween(400)))
                    .togetherWith(
                        slideOutVertically(
                            targetOffsetY = { if (targetState) -it else it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        ) + fadeOut(animationSpec = tween(400))
                    )
            },
            modifier = Modifier.fillMaxSize()
        ) { expanded ->
            if (!expanded) {
                PlayerScreenContent(
                    state = state,
                    isFavorite = screenState.isFavorite,
                    lyricsState = lyricsState,
                    listener = viewModel,
                    onLyricsClick = { isLyricsExpanded = true }
                )
            } else {
                PlayerLyricsContent(
                    state = state,
                    screenState = screenState,
                    lyricsState = lyricsState,
                    listener = viewModel,
                    onBackClick = { isLyricsExpanded = false }
                )
            }
        }
    }
}

@Composable
fun PlayerScreenContent(
    state: AudioPlayerUiState,
    isFavorite: Boolean,
    lyricsState: dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState,
    listener: PlayerInteractionListener,
    onLyricsClick: () -> Unit
) {
    val currentTrack = state.currentTrack ?: return
    val lazyListState = rememberLazyListState()

    var isSpeedSheetOpen by remember { mutableStateOf(false) }
    var isSleepTimerSheetOpen by remember { mutableStateOf(false) }

    if (lyricsState.currentSurah != null && lyricsState.activeVerseNumber != -1) {
        val activeIndex =
            lyricsState.currentSurah.verses.indexOfFirst { it.verseNumber == lyricsState.activeVerseNumber }
        if (activeIndex != -1) {
            LaunchedEffect(lyricsState.activeVerseNumber) {
                val viewportHeight = lazyListState.layoutInfo.viewportSize.height
                if (viewportHeight > 0) {
                    lazyListState.animateScrollToItem(
                        activeIndex,
                        scrollOffset = -(viewportHeight / 2)
                    )
                } else {
                    lazyListState.animateScrollToItem(activeIndex, scrollOffset = -400)
                }
            }
        }
    }

    Scaffold(fullScreen = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            PlayerBackgroundSection(imageUrl = currentTrack.imageUrl)

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                val screenHeight = maxHeight
                val isSmallScreen = screenHeight < 650.dp

                val artworkSize = if (isSmallScreen) {
                    minOf(screenHeight * 0.25f, 180.dp)
                } else {
                    minOf(screenHeight * 0.35f, 280.dp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = screenHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PlayerTopBar(
                            title = currentTrack.title,
                            swipeFraction = 0f,
                            isFavorite = isFavorite,
                            onFavoriteClick = { listener.onFavoriteClick(currentTrack.id) },
                            onBackClick = { listener.onBackClick() }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PlayerArtworkSection(
                        imageUrl = currentTrack.imageUrl,
                        modifier = Modifier
                            .height(artworkSize)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PlayerTrackInfo(
                            title = currentTrack.title,
                            artist = currentTrack.artist,
                            playbackSpeed = state.playbackSpeed,
                            onSpeedClick = { isSpeedSheetOpen = true },
                            sleepTimerOption = state.sleepTimerOption,
                            sleepTimerRemainingText = state.sleepTimerRemainingText,
                            onSleepTimerClick = { isSleepTimerSheetOpen = true }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PlayerProgressBar(
                            currentPositionMs = state.currentPositionMs,
                            durationMs = state.durationMs,
                            progress = state.progress,
                            onProgressChange = { progress: Float ->
                                listener.onSeek((progress * state.durationMs).toLong())
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PlayerControlsRow(
                            status = state.status,
                            shuffleEnabled = state.shuffleEnabled,
                            onShuffleClick = { listener.onShuffleClick() },
                            repeatMode = state.repeatMode,
                            onRepeatClick = { listener.onRepeatClick() },
                            onPreviousClick = { listener.onPreviousClick() },
                            onPlayPauseClick = { listener.onPlayPauseClick() },
                            onNextClick = { listener.onNextClick() },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PlayerSecondaryControlsRow(
                            onLyricsClick = { onLyricsClick() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            PlaybackSpeedBottomSheet(
                currentSpeed = state.playbackSpeed,
                isBottomSheetOpen = isSpeedSheetOpen,
                onSpeedSelected = { listener.onPlaybackSpeedChange(it) },
                onDismiss = { isSpeedSheetOpen = false }
            )

            SleepTimerBottomSheet(
                currentOption = state.sleepTimerOption,
                isBottomSheetOpen = isSleepTimerSheetOpen,
                onOptionSelected = { listener.onSleepTimerSelect(it) },
                onDismiss = { isSleepTimerSheetOpen = false }
            )
        }
    }
}

@Composable
fun PlayerLyricsContent(
    state: AudioPlayerUiState,
    screenState: PlayerUiState,
    lyricsState: dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState,
    listener: PlayerInteractionListener,
    onBackClick: () -> Unit
) {
    val currentTrack = state.currentTrack
    val lazyListState = rememberLazyListState()

    val verseTimings = lyricsState.verseTimings
    val currentSurah = lyricsState.currentSurah
    val isSurahLoading = lyricsState.isSurahLoading
    val activeVerseNumber = lyricsState.activeVerseNumber

    if (currentSurah != null && activeVerseNumber != -1) {
        val activeIndex = currentSurah.verses.indexOfFirst { it.verseNumber == activeVerseNumber }
        if (activeIndex != -1) {
            LaunchedEffect(activeVerseNumber) {
                lazyListState.animateScrollToItem(activeIndex, scrollOffset = -350)
            }
        }
    }

    Scaffold(fullScreen = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            LyricsBackgroundSection(imageUrl = currentTrack?.imageUrl)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppBar(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onBackClick = { onBackClick() },
                    title = currentTrack?.title ?: "Lyrics",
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
                            listener.onSeek(timing.startTimeMs)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                LyricsBottomControllerSection(
                    metadata = dev.sayed.uns.player.AudioMetadata(
                        id = currentTrack?.id ?: "",
                        title = currentTrack?.title ?: "",
                        artist = currentTrack?.artist ?: "",
                        imageUrl = currentTrack?.imageUrl,
                        albumName = currentTrack?.albumName,
                        surahId = currentTrack?.surahNumber,
                        albumId = currentTrack?.albumId,
                        verseTimings = emptyList()
                    ),
                    playerStatus = state.status,
                    currentPositionMs = state.currentPositionMs,
                    durationMs = state.durationMs,
                    progress = state.progress,
                    isFavorite = screenState.isFavorite,
                    shuffleEnabled = state.shuffleEnabled,
                    onShuffleClick = { listener.onShuffleClick() },
                    repeatMode = state.repeatMode,
                    onRepeatClick = { listener.onRepeatClick() },
                    onFavoriteClick = {
                        currentTrack?.id?.let { trackId ->
                            listener.onFavoriteClick(trackId)
                        }
                    },
                    onProgressChange = { newProgress ->
                        listener.onSeek((newProgress * state.durationMs).toLong())
                    },
                    onPreviousClick = { listener.onPreviousClick() },
                    onPlayPauseClick = { listener.onPlayPauseClick() },
                    onNextClick = { listener.onNextClick() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview
@Composable
private fun PlayerScreenPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerScreenContent(
            state = AudioPlayerUiState(
                currentTrack = PlayerTrackUiState(
                    id = "1",
                    albumId = "1",
                    surahNumber = 1,
                    title = "سورة الفاتحة",
                    artist = "الشيخ محمود الحصري",
                    audioUrl = "",
                    durationText = "01:20",
                    durationMs = 80000L,
                    albumName = "المصحف المرتل",
                    imageUrl = ""
                ),
                status = AudioPlayerStatus.PLAYING,
                currentPositionMs = 25000L,
                durationMs = 80000L,
                progress = 0.31f
            ),
            isFavorite = false,
            lyricsState = dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState(),
            listener = object : PlayerInteractionListener {
                override fun onBackClick() {}
                override fun onPlayPauseClick() {}
                override fun onSeek(positionMs: Long) {}
                override fun onSeekForward10() {}
                override fun onSeekBackward10() {}
                override fun onNextClick() {}
                override fun onPreviousClick() {}
                override fun onRepeatClick() {}
                override fun onShuffleClick() {}
                override fun onPlaybackSpeedChange(speed: Float) {}
                override fun onSleepTimerSelect(option: SleepTimerOption) {}
                override fun onFavoriteClick(trackId: String) {}
                override fun onVerseClick(verseNumber: Int) {}
                override fun onExpandLyrics() {}
            },
            onLyricsClick = {}
        )
    }
}
