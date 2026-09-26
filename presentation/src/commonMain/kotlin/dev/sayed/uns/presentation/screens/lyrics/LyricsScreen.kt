package dev.sayed.uns.presentation.screens.lyrics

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.smartBlur
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.player.RepeatMode
import dev.sayed.uns.presentation.screens.player.components.PlayerControlsRow
import dev.sayed.uns.presentation.screens.player.components.PlayerProgressBar
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun LyricsScreen(
    navController: NavController,
    audioPlayer: AudioPlayer,
    viewModel: LyricsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()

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
            // Blurred Background
            Image(
                model = metadata?.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .smartBlur(80.dp)
            )

            // Dark overlay gradient using design system colors
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Theme.color.surfaces.surface.copy(alpha = 0.6f),
                                Theme.color.surfaces.surface.copy(alpha = 0.9f),
                                Theme.color.surfaces.surface
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top AppBar using Design System Component
                AppBar(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onBackClick = { navController.popBackStack() },
                    title = metadata?.title ?: "Lyrics",
                    contentColor = Theme.color.surfaces.onSurface
                )

                // Lyrics / Verses List
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    if (isSurahLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            dev.sayed.uns.designsystem.components.CircularProgressIndicator(
                                color = Theme.color.brand.primary
                            )
                        }
                    } else if (currentSurah == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "لا توجد بيانات لهذه السورة حالياً",
                                style = Theme.textStyle.body.mediumMedium14,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                        ) {
                            itemsIndexed(currentSurah.verses) { _, verse ->
                                val isActive = verse.verseNumber == activeVerseNumber

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isActive) Theme.color.brand.primary.copy(alpha = 0.12f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            val timing =
                                                verseTimings.find { it.verseNumber == verse.verseNumber }
                                            if (timing != null) {
                                                audioPlayer.seekTo(timing.startTimeMs)
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
//
                                    Text(
                                        text = verse.text,
                                        style = if (isActive) Theme.textStyle.quran.copy(fontSize = 24.sp) else Theme.textStyle.quran,
                                        color = if (isActive) Theme.color.brand.primary else Theme.color.surfaces.onSurface.copy(
                                            alpha = 0.38f
                                        ),
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Integrated Compact Playback Controller panel at the bottom using design system tokens
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Theme.color.surfaces.surfaceContainer,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    if (metadata != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                model = metadata.imageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                placeholder = painterResource(Res.drawable.uns_app_icon),
                                fallback = painterResource(Res.drawable.uns_app_icon),
                                error = painterResource(Res.drawable.uns_app_icon)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = metadata.title,
                                    style = Theme.textStyle.title.largeBold16,
                                    color = Theme.color.surfaces.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = metadata.artist,
                                    style = Theme.textStyle.body.mediumMedium12,
                                    color = Theme.color.surfaces.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            var isFavourite by remember { mutableStateOf(false) }
                            Icon(
                                painter = painterResource(if (isFavourite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                                contentDescription = "Favorite",
                                tint = if (isFavourite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { isFavourite = !isFavourite }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val progress =
                        if (playerState.durationMs > 0) playerState.currentPositionMs.toFloat() / playerState.durationMs else 0f

                    PlayerProgressBar(
                        currentPositionMs = playerState.currentPositionMs,
                        durationMs = playerState.durationMs,
                        progress = progress,
                        onProgressChange = { newProgress ->
                            audioPlayer.seekTo((newProgress * playerState.durationMs).toLong())
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reusing the official PlayerControlsRow matching the main Player Screen
                    PlayerControlsRow(
                        status = playerState.status,
                        repeatMode = playerState.repeatMode,
                        shuffleEnabled = playerState.shuffleEnabled,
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
}
