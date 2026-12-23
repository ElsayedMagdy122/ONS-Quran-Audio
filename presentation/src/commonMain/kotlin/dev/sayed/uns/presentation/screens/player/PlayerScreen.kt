package dev.sayed.uns.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.designsystem.components.Scaffold
import org.jetbrains.compose.resources.getString
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.no_synced_lyrics_available
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.SleepTimerOption
import dev.sayed.uns.presentation.screens.lyrics.LyricsViewModel
import dev.sayed.uns.presentation.screens.player.components.BackgroundSoundsBottomSheet
import dev.sayed.uns.presentation.screens.player.components.PlaybackSpeedBottomSheet
import dev.sayed.uns.presentation.screens.player.components.PlayerBackgroundSection
import dev.sayed.uns.presentation.screens.player.components.PlayerControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerSecondaryControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerTopBar
import dev.sayed.uns.presentation.screens.player.components.PlayerTrackInfo
import dev.sayed.uns.presentation.screens.player.components.VerseSelectionBottomSheet
import dev.sayed.uns.presentation.screens.player.components.SleepTimerBottomSheet
import dev.sayed.uns.presentation.screens.player.components.VersesOverlayCard
import dev.sayed.uns.presentation.screens.player.components.WallpaperSelectionBottomSheet
import dev.sayed.uns.presentation.screens.player.components.WaveformProgress
import dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerTrackUiState
import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PlayerScreen(
    navController: NavController,
    viewModel: PlayerViewModel = koinViewModel(),
    lyricsViewModel: LyricsViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinViewModel()
) {
    val state by viewModel.playerState.collectAsState()
    val screenState by viewModel.screenState.collectAsState()
    val lyricsState by lyricsViewModel.screenState.collectAsState()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    var isSubscriptionSheetOpen by remember { mutableStateOf(false) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PlayerUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
            is PlayerUiEffect.ExpandLyrics -> {}
            is PlayerUiEffect.ShowError -> {}
            is PlayerUiEffect.ShowSnackbar -> {}
            is PlayerUiEffect.OpenSubscriptionPaywall -> {
                isSubscriptionSheetOpen = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        fullScreen = true,
        isBottomBarVisible = false
    ) {
        PlayerScreenContent(
            state = state,
            isFavorite = screenState.isFavorite,
            screenState = screenState,
            lyricsState = lyricsState,
            isSubscribed = isSubscribed,
            listener = viewModel,
            onBackClick = { navController.popBackStack() },
            onOpenSubscription = { isSubscriptionSheetOpen = true }
        )
    }

    SubscriptionBottomSheet(
        isOpen = isSubscriptionSheetOpen,
        onDismiss = { isSubscriptionSheetOpen = false },
        viewModel = subscriptionViewModel,
        reason = SubscriptionPaywallReason.WALLPAPERS,
        onNavigateToLogin = { navController.navigate(Route.LoginRoute) },
        onNavigateToSignUp = { navController.navigate(Route.SignUpRoute) }
    )
}

@Composable
fun PlayerScreenContent(
    state: AudioPlayerUiState,
    isFavorite: Boolean,
    lyricsState: dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState,
    listener: PlayerInteractionListener,
    onBackClick: () -> Unit,
    isSubscribed: Boolean = false,
    onOpenSubscription: () -> Unit = {},
    screenState: dev.sayed.uns.presentation.screens.player.model.PlayerUiState = dev.sayed.uns.presentation.screens.player.model.PlayerUiState()
) {
    val currentTrack = state.currentTrack ?: return
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var snackBarMessage by remember { mutableStateOf<String?>(null) }

    var isSpeedSheetOpen by remember { mutableStateOf(false) }
    var isSleepTimerSheetOpen by remember { mutableStateOf(false) }
    var isTextsVisible by remember { mutableStateOf(true) }
    var isBackgroundThemeSheetOpen by remember { mutableStateOf(false) }
    var isWallpaperSheetOpen by remember { mutableStateOf(false) }

    LaunchedEffect(snackBarMessage) {
        if (snackBarMessage != null) {
            kotlinx.coroutines.delay(3000L)
            snackBarMessage = null
        }
    }

    val selectedWallpaperUrl = screenState.selectedWallpaperUrl
    val hasCustomBackground = !selectedWallpaperUrl.isNullOrEmpty() && selectedWallpaperUrl != "original" && selectedWallpaperUrl != "none"

    val versesAlpha by animateFloatAsState(
        targetValue = if (isTextsVisible) 1f else 0f,
        animationSpec = tween(350),
        label = "verses_alpha"
    )
    val versesScale by animateFloatAsState(
        targetValue = if (isTextsVisible) 1f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "verses_scale"
    )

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
        Box(modifier = Modifier.fillMaxSize().background(Theme.color.surfaces.surface)) {
            PlayerBackgroundSection(
                imageUrl = currentTrack.imageUrl,
                selectedWallpaperUrl = selectedWallpaperUrl
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                val isLandscape = maxWidth > maxHeight

                if (isLandscape) {
                    // Landscape Mode (Side-by-Side)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    alpha = versesAlpha
                                    scaleX = versesScale
                                    scaleY = versesScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (versesAlpha > 0.01f) {
                                VersesOverlayCard(
                                    lyricsState = lyricsState,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    hasCustomBackground = hasCustomBackground
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayerTopBar(
                                title = "القرآن الكريم",
                                swipeFraction = 0f,
                                isFavorite = isFavorite,
                                isDataLoaded = state.durationMs > 0,
                                onFavoriteClick = { listener.onFavoriteClick(currentTrack.id) },
                                onBackClick = onBackClick,
                                hasCustomBackground = hasCustomBackground
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(4.dp))

                                PlayerTrackInfo(
                                    title = currentTrack.title,
                                    artist = currentTrack.artist,
                                    imageUrl = currentTrack.imageUrl,
                                    hasCustomBackground = hasCustomBackground
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                WaveformProgress(
                                    currentPositionMs = state.currentPositionMs,
                                    durationMs = state.durationMs,
                                    progress = state.progress,
                                    onProgressChange = { progress: Float ->
                                        listener.onSeek((progress * state.durationMs).toLong())
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    trackId = currentTrack.id,
                                    hasCustomBackground = hasCustomBackground
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                PlayerControlsRow(
                                    status = state.status,
                                    shuffleEnabled = state.shuffleEnabled,
                                    onShuffleClick = { listener.onShuffleClick() },
                                    repeatMode = state.repeatMode,
                                    onRepeatClick = { listener.onRepeatClick() },
                                    onPreviousClick = { listener.onPreviousClick() },
                                    onPlayPauseClick = { listener.onPlayPauseClick() },
                                    onNextClick = { listener.onNextClick() },
                                    modifier = Modifier.fillMaxWidth(),
                                    hasCustomBackground = hasCustomBackground
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (hasCustomBackground) Theme.color.surfaces.surfaceContainer.copy(alpha = 0.6f)
                                            else Theme.color.surfaces.surfaceContainer
                                        )
                                        .padding(12.dp)
                                ) {
                                    PlayerSecondaryControlsRow(
                                        onQueueClick = { listener.onOpenVerseSelection() },
                                        onToggleTextsClick = { isTextsVisible = !isTextsVisible },
                                        onSleepTimerClick = { isSleepTimerSheetOpen = true },
                                        onBackgroundThemeClick = { isBackgroundThemeSheetOpen = true },
                                        onWallpaperClick = { isWallpaperSheetOpen = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        hasCustomBackground = hasCustomBackground,
                                        isTextsVisible = isTextsVisible
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Portrait Mode:
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxSize()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        PlayerTopBar(
                            title = "القرآن الكريم",
                            swipeFraction = 0f,
                            isFavorite = isFavorite,
                            isDataLoaded = state.durationMs > 0,
                            onFavoriteClick = { listener.onFavoriteClick(currentTrack.id) },
                            onBackClick = onBackClick,
                            hasCustomBackground = hasCustomBackground
                        )

                        // Center Area: Active Verse Text with vertical scroll for long verses
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp)
                                .verticalScroll(rememberScrollState())
                                .graphicsLayer {
                                    alpha = versesAlpha
                                    scaleX = versesScale
                                    scaleY = versesScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (versesAlpha > 0.01f) {
                                VersesOverlayCard(
                                    lyricsState = lyricsState,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    hasCustomBackground = hasCustomBackground
                                )
                            }
                        }

                        // Lower Section: Track Info, WaveformProgress, Controls, Bottom Toolbar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Track Info
                            PlayerTrackInfo(
                                title = currentTrack.title,
                                artist = currentTrack.artist,
                                imageUrl = currentTrack.imageUrl,
                                hasCustomBackground = hasCustomBackground
                            )

                            // Waveform Progress
                            WaveformProgress(
                                currentPositionMs = state.currentPositionMs,
                                durationMs = state.durationMs,
                                progress = state.progress,
                                onProgressChange = { progress: Float ->
                                    listener.onSeek((progress * state.durationMs).toLong())
                                },
                                modifier = Modifier.fillMaxWidth(),
                                trackId = currentTrack.id,
                                hasCustomBackground = hasCustomBackground
                            )

                            // Playback Controls Row
                            PlayerControlsRow(
                                status = state.status,
                                shuffleEnabled = state.shuffleEnabled,
                                onShuffleClick = { listener.onShuffleClick() },
                                repeatMode = state.repeatMode,
                                onRepeatClick = { listener.onRepeatClick() },
                                onPreviousClick = { listener.onPreviousClick() },
                                onPlayPauseClick = { listener.onPlayPauseClick() },
                                onNextClick = { listener.onNextClick() },
                                modifier = Modifier.fillMaxWidth(),
                                hasCustomBackground = hasCustomBackground
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Bottom Toolbar Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (hasCustomBackground) Theme.color.surfaces.surfaceContainer.copy(alpha = 0.6f)
                                        else Theme.color.surfaces.surfaceContainer
                                    )
                                    .padding(10.dp)
                            ) {
                                PlayerSecondaryControlsRow(
                                    onQueueClick = { listener.onOpenVerseSelection() },
                                    onToggleTextsClick = {
                                        val hasText = screenState.currentSurah != null && screenState.currentSurah.verses.isNotEmpty()
                                        if (hasText) {
                                            isTextsVisible = !isTextsVisible
                                        } else {
                                            scope.launch {
                                                snackBarMessage = getString(Res.string.no_synced_lyrics_available)
                                            }
                                        }
                                    },
                                    onSleepTimerClick = { isSleepTimerSheetOpen = true },
                                    onBackgroundThemeClick = { isBackgroundThemeSheetOpen = true },
                                    onWallpaperClick = { isWallpaperSheetOpen = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    hasCustomBackground = hasCustomBackground,
                                    isTextsVisible = isTextsVisible
                                )
                            }
                        }
                    }
                }
            }

            BackgroundSoundsBottomSheet(
                isBottomSheetOpen = isBackgroundThemeSheetOpen,
                selectedThemeId = selectedWallpaperUrl,
                onThemeSelected = { wallpaperUrl ->
                    listener.onWallpaperSelect(wallpaperUrl)
                },
                onDismiss = { isBackgroundThemeSheetOpen = false },
                wallpapers = screenState.wallpapers,
                isLoading = screenState.isWallpapersLoading,
                isSubscribed = isSubscribed,
                onOpenSubscription = {
                    isBackgroundThemeSheetOpen = false
                    onOpenSubscription()
                },
                onRetry = { listener.onRetryWallpapers() }
            )

            WallpaperSelectionBottomSheet(
                isBottomSheetOpen = isWallpaperSheetOpen,
                selectedWallpaperUrl = selectedWallpaperUrl,
                onWallpaperSelected = { wallpaperUrl ->
                    listener.onWallpaperSelect(wallpaperUrl)
                },
                onDismiss = {
                    isWallpaperSheetOpen = false
                    listener.onDismissWallpaperSheet()
                },
                wallpapers = screenState.wallpapers,
                isLoading = screenState.isWallpapersLoading,
                isSubscribed = isSubscribed,
                onOpenSubscription = {
                    isWallpaperSheetOpen = false
                    listener.onDismissWallpaperSheet()
                    onOpenSubscription()
                },
                onRetry = { listener.onRetryWallpapers() }
            )

            VerseSelectionBottomSheet(
                isBottomSheetOpen = screenState.isVerseSelectionSheetOpen,
                currentSurah = screenState.currentSurah,
                selectedStartVerse = screenState.selectedStartVerse,
                selectedEndVerse = screenState.selectedEndVerse,
                onSelectStartVerse = { listener.onSelectStartVerse(it) },
                onSelectEndVerse = { listener.onSelectEndVerse(it) },
                onPlayVerseRange = { start, end -> listener.onPlayVerseRange(start, end) },
                onDismiss = { listener.onDismissVerseSelection() }
            )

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

@Preview
@Composable
private fun PreviewPlayerScreen() {
    UNSTheme(isDarkTheme = true) {
        PlayerScreenContent(
            state = AudioPlayerUiState(
                currentTrack = PlayerTrackUiState(
                    id = "1",
                    albumId = "1",
                    surahNumber = 1,
                    title = "سورة الفاتحة",
                    artist = "ياسر الدوسري",
                    audioUrl = "",
                    durationText = "01:55:27",
                    durationMs = 6927000L,
                    albumName = "المصحف المرتل",
                    imageUrl = ""
                ),
                status = AudioPlayerStatus.PLAYING,
                currentPositionMs = 24000L,
                durationMs = 6927000L,
                progress = 0.35f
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
                override fun onVolumeClick() {}
                override fun onBackgroundThemeClick() {}
                override fun onWallpaperClick() {}
                override fun onWallpaperSelect(wallpaperUrl: String?) {}
                override fun onDismissWallpaperSheet() {}
                override fun onRetryWallpapers() {}
                override fun onQueueClick() {}
                override fun onShareClick() {}
                override fun onOpenVerseSelection() {}
                override fun onDismissVerseSelection() {}
                override fun onSelectStartVerse(verseNumber: Int) {}
                override fun onSelectEndVerse(verseNumber: Int) {}
                override fun onPlayVerseRange(startVerse: Int, endVerse: Int?) {}
            },
            onBackClick = {}
        )
    }
}
