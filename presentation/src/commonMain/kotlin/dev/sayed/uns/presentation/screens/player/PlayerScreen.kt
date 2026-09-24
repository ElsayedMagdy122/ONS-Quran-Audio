package dev.sayed.uns.presentation.screens.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.smartBlur
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.player.components.PlayerPlayPauseButton
import dev.sayed.uns.presentation.screens.player.components.WaveformProgress
import dev.sayed.uns.presentation.utils.CollectEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.hafs
import uns.presentation.generated.resources.ic_arrow_left_24
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_more_horizantal
import uns.presentation.generated.resources.ic_next_24
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.ic_previous_24
import uns.presentation.generated.resources.ic_repeat_24
import uns.presentation.generated.resources.ic_shuffle_24

@Composable
fun PlayerScreen(
    navController: NavController,
    viewModel: PlayerViewModel = koinViewModel(),
    lyricsViewModel: dev.sayed.uns.presentation.screens.lyrics.LyricsViewModel = koinViewModel()
) {
    val state by viewModel.playerState.collectAsState()
    val screenState by viewModel.screenState.collectAsState()
    val lyricsState by lyricsViewModel.screenState.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val swipeFractionAnim = remember { Animatable(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val density = LocalDensity.current
    val dragThreshold = with(density) { 300.dp.toPx() }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is PlayerUiEffect.NavigateBack -> navController.popBackStack()
            is PlayerUiEffect.ExpandLyrics -> {
                offsetY = -dragThreshold
                coroutineScope.launch { swipeFractionAnim.animateTo(1f, spring()) }
            }

            is PlayerUiEffect.ShowError -> { /* TODO: Show snackbar */
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    offsetY += delta
                    if (offsetY < 0) {
                        val fraction = (-offsetY / dragThreshold).coerceIn(0f, 1f)
                        coroutineScope.launch { swipeFractionAnim.snapTo(fraction) }
                    } else {
                        coroutineScope.launch { swipeFractionAnim.snapTo(0f) }
                    }
                },
                onDragStopped = {
                    if (offsetY < -dragThreshold / 2) {
                        offsetY = -dragThreshold
                        coroutineScope.launch { swipeFractionAnim.animateTo(1f, spring()) }
                    } else {
                        offsetY = 0f
                        coroutineScope.launch { swipeFractionAnim.animateTo(0f, spring()) }
                    }
                }
            )
    ) {
        PlayerScreenContent(
            state = state,
            isFavorite = screenState.isFavorite,
            lyricsState = lyricsState,
            swipeFraction = swipeFractionAnim.value,
            listener = viewModel
        )
    }
}

@Composable
fun PlayerScreenContent(
    state: dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState,
    isFavorite: Boolean,
    lyricsState: dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState,
    swipeFraction: Float,
    listener: PlayerInteractionListener
) {
    val currentTrack = state.currentTrack ?: return
    val hafsFontFamily =
        androidx.compose.ui.text.font.FontFamily(org.jetbrains.compose.resources.Font(Res.font.hafs))

    val lazyListState = rememberLazyListState()

    if (lyricsState.currentSurah != null && lyricsState.activeVerseNumber != -1) {
        val activeIndex =
            lyricsState.currentSurah.verses.indexOfFirst { it.verseNumber == lyricsState.activeVerseNumber }
        if (activeIndex != -1) {
            LaunchedEffect(lyricsState.activeVerseNumber) {
                val viewportHeight = lazyListState.layoutInfo.viewportSize.height
                if (viewportHeight > 0) {
                    // Offset by roughly half the viewport to center the item
                    lazyListState.animateScrollToItem(
                        activeIndex,
                        scrollOffset = -(viewportHeight / 2)
                    )
                } else {
                    // Initial fallback
                    lazyListState.animateScrollToItem(activeIndex, scrollOffset = -400)
                }
            }
        }
    }

    Scaffold(fullScreen = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                model = currentTrack.imageUrl.takeIf { it.isNotEmpty() }
                    ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .smartBlur(80.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Theme.color.surfaces.surface.copy(alpha = 0.5f),
                                Theme.color.surfaces.surface.copy(alpha = 0.85f),
                                Theme.color.surfaces.surface
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .size(40.dp, 4.dp)
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.4f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_left_24),
                        contentDescription = "Back",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { listener.onBackClick() }
                    )

                    // Animated Title: Centers when expanded, hidden/small when collapsed
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentTrack.title,
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface,
                            modifier = Modifier.graphicsLayer(
                                alpha = (swipeFraction * 2f - 1f).coerceIn(
                                    0f,
                                    1f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Now playing",
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface,
                            modifier = Modifier.graphicsLayer(
                                alpha = (1f - swipeFraction * 2f).coerceIn(
                                    0f,
                                    1f
                                )
                            )
                        )
                    }

                    Icon(
                        painter = painterResource(Res.drawable.ic_more_horizantal),
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    // --- Main Player View ---
                    val mainAlpha = (1f - swipeFraction * 2.5f).coerceIn(0f, 1f)
                    if (mainAlpha > 0f) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    alpha = mainAlpha,
                                    translationY = -swipeFraction * 100f
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(32.dp))

                            Image(
                                model = currentTrack.imageUrl.takeIf { it.isNotEmpty() }
                                    ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                            )

                            Spacer(modifier = Modifier.height(48.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentTrack.title,
                                        style = Theme.textStyle.display.largeBold24,
                                        color = Theme.color.surfaces.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentTrack.artist,
                                        style = Theme.textStyle.label.mediumMedium16,
                                        color = Theme.color.surfaces.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    painter = painterResource(if (isFavorite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable {
                                            listener.onFavoriteClick(currentTrack.id)
                                        }
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            WaveformProgress(
                                progress = state.progress,
                                onProgressChange = { listener.onSeek((it * state.durationMs).toLong()) },
                                trackId = currentTrack.id,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dev.sayed.uns.presentation.utils.formatTime(state.currentPositionMs),
                                    style = Theme.textStyle.body.mediumMedium12,
                                    color = Theme.color.surfaces.onSurfaceVariant
                                )
                                Text(
                                    text = dev.sayed.uns.presentation.utils.formatTime(state.durationMs),
                                    style = Theme.textStyle.body.mediumMedium12,
                                    color = Theme.color.surfaces.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Playback Controls (Standard Player Size)
                            PlaybackControls(
                                state = state,
                                listener = listener,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
                            )

                            // Lyrics Handle
                            Column(
                                modifier = Modifier
                                    .clickable { listener.onExpandLyrics() }
                                    .padding(bottom = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Lyrics",
                                    tint = Theme.color.surfaces.onSurfaceVariant
                                )
                                Text(
                                    text = "Lyrics",
                                    style = Theme.textStyle.body.mediumMedium12,
                                    color = Theme.color.surfaces.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // --- Lyrics View ---
                    val lyricsAlpha = ((swipeFraction - 0.4f) * 2f).coerceIn(0f, 1f)
                    if (lyricsAlpha > 0f) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    alpha = lyricsAlpha,
                                    translationY = (1f - swipeFraction) * 100f
                                )
                        ) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                LazyColumn(
                                    state = lazyListState,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(32.dp),
                                    contentPadding = PaddingValues(bottom = 200.dp, top = 24.dp)
                                ) {
                                    if (lyricsState.currentSurah != null) {
                                        itemsIndexed(lyricsState.currentSurah.verses) { _, verse ->
                                            val isActive =
                                                verse.verseNumber == lyricsState.activeVerseNumber
                                            val cleanedText =
                                                verse.text.replace(Regex("\\(\\d+\\)"), "").trim()

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { listener.onVerseClick(verse.verseNumber) }
                                                    .padding(horizontal = 16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                if (isActive) {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_play_24),
                                                        contentDescription = null,
                                                        tint = Theme.color.brand.primary,
                                                        modifier = Modifier.size(20.dp)
                                                            .padding(end = 12.dp)
                                                    )
                                                }
                                                Text(
                                                    text = cleanedText,
                                                    fontSize = if (isActive) 30.sp else 24.sp,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isActive) Theme.color.brand.primary else Theme.color.surfaces.onSurface.copy(
                                                        alpha = 0.45f
                                                    ),
                                                    textAlign = TextAlign.Right,
                                                    style = Theme.textStyle.quran.copy(fontFamily = hafsFontFamily),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Compact Lyrics Controller (Bottom Panel) ---
            val compactAlpha = ((swipeFraction - 0.6f) * 5f).coerceIn(0f, 1f)
            if (compactAlpha > 0f) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer(
                            alpha = compactAlpha,
                            translationY = (1f - swipeFraction) * 150f
                        )
                        .background(
                            color = Theme.color.surfaces.surfaceContainer,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            model = currentTrack.imageUrl.takeIf { it.isNotEmpty() }
                                ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTrack.title,
                                style = Theme.textStyle.title.largeBold16,
                                color = Theme.color.surfaces.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artist,
                                style = Theme.textStyle.body.mediumMedium12,
                                color = Theme.color.surfaces.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            painter = painterResource(if (isFavorite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    listener.onFavoriteClick(currentTrack.id)
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    WaveformProgress(
                        progress = state.progress,
                        onProgressChange = { listener.onSeek((it * state.durationMs).toLong()) },
                        trackId = currentTrack.id,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dev.sayed.uns.presentation.utils.formatTime(state.currentPositionMs),
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                        Text(
                            text = dev.sayed.uns.presentation.utils.formatTime(state.durationMs),
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    PlaybackControls(
                        state = state,
                        listener = listener,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun PlaybackControls(
    state: dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState,
    listener: PlayerInteractionListener,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val repeatTint =
            if (state.repeatMode != dev.sayed.uns.player.RepeatMode.OFF) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer
        val shuffleTint =
            if (state.shuffleEnabled) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceContainer

        Icon(
            painter = painterResource(Res.drawable.ic_repeat_24),
            contentDescription = "Repeat",
            tint = repeatTint,
            modifier = Modifier.size(24.dp).clickable { listener.onRepeatClick() }
        )
        Icon(
            painter = painterResource(Res.drawable.ic_previous_24),
            contentDescription = "Previous",
            tint = Theme.color.surfaces.onSurfaceContainer,
            modifier = Modifier.size(24.dp).clickable { listener.onPreviousClick() }
        )

        PlayerPlayPauseButton(
            isPlaying = state.status == AudioPlayerStatus.PLAYING,
            onClick = { listener.onPlayPauseClick() }
        )

        Icon(
            painter = painterResource(Res.drawable.ic_next_24),
            contentDescription = "Next",
            tint = Theme.color.surfaces.onSurfaceContainer,
            modifier = Modifier.size(24.dp).clickable { listener.onNextClick() }
        )
        Icon(
            painter = painterResource(Res.drawable.ic_shuffle_24),
            contentDescription = "Shuffle",
            tint = shuffleTint,
            modifier = Modifier.size(24.dp).clickable { listener.onShuffleClick() }
        )
    }
}
