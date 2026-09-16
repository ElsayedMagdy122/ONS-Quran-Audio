package dev.sayed.uns.presentation.screens.lyrics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sayed.uns.designsystem.modifiers.smartBlur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.utils.formatTime
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontFamily
import uns.presentation.generated.resources.ic_play
import uns.presentation.generated.resources.hafs
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected

@Composable
fun LyricsScreen(
    navController: NavController,
    audioPlayer: AudioPlayer,
    viewModel: LyricsViewModel = koinViewModel()
) {
    val hafsFontFamily = FontFamily(org.jetbrains.compose.resources.Font(Res.font.hafs))
    val state by viewModel.screenState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    
    val verseTimings = state.verseTimings
    val currentSurah = state.currentSurah
    val isSurahLoading = state.isSurahLoading

    val currentSource = playerState.currentSource
    val metadata = currentSource?.metadata

    // Find the active verse number based on current audio playback position with unit safeguard
    val currentPositionMs = playerState.currentPositionMs
    val activeVerseTiming = remember(verseTimings, currentPositionMs) {
        verseTimings.find {
            val startMs = if (it.startTimeMs < 100000) it.startTimeMs * 1000 else it.startTimeMs
            val endMs = if (it.endTimeMs < 100000) it.endTimeMs * 1000 else it.endTimeMs
            currentPositionMs in startMs..endMs
        } ?: verseTimings.filter { 
            val startMs = if (it.startTimeMs < 100000) it.startTimeMs * 1000 else it.startTimeMs
            startMs <= currentPositionMs 
        }.maxByOrNull { it.startTimeMs }
    }
    val activeVerseNumber = activeVerseTiming?.verseNumber ?: -1

    val lazyListState = rememberLazyListState()

    // Automatically scroll to the active verse item smoothly centered in viewport
    if (currentSurah != null && activeVerseNumber != -1) {
        val activeIndex = currentSurah.verses.indexOfFirst { it.aya_no == activeVerseNumber }
        if (activeIndex != -1) {
            LaunchedEffect(activeVerseNumber) {
                lazyListState.animateScrollToItem(activeIndex, scrollOffset = -350)
            }
        }
    }

    Scaffold(
        fullScreen = true,
        backgroundColor = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Blurred Background
            Image(
                model = metadata?.imageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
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
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { navController.popBackStack() }
                    )
                    Text(
                        text = metadata?.title ?: "Lyrics",
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }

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
                            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
                        ) {
                            itemsIndexed(currentSurah.verses) { _, verse ->
                                val isActive = verse.aya_no == activeVerseNumber

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isActive) Theme.color.brand.primary.copy(alpha = 0.12f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            val timing = verseTimings.find { it.verseNumber == verse.aya_no }
                                            if (timing != null) {
                                                val seekMs = if (timing.startTimeMs < 100000) timing.startTimeMs * 1000 else timing.startTimeMs
                                                audioPlayer.seekTo(seekMs)
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isActive) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_play),
                                            contentDescription = null,
                                            tint = Theme.color.brand.primary,
                                            modifier = Modifier
                                                .padding(end = 8.dp)
                                                .size(16.dp)
                                                .align(Alignment.CenterVertically)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(24.dp))
                                    }

                                    val cleanedText = remember(verse.text) { 
                                        verse.text.replace(Regex("\\(\\d+\\)"), "").trim() 
                                    }

                                    Text(
                                        text = cleanedText,
                                        fontSize = if (isActive) 26.sp else 22.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isActive) Theme.color.brand.primary else Theme.color.surfaces.onSurface.copy(alpha = 0.35f),
                                        textAlign = TextAlign.Right,
                                        style = Theme.textStyle.quran.copy(fontFamily = hafsFontFamily),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Integrated Compact Playback Controller panel at the bottom using design system colors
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
                                model = metadata.imageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                                contentDescription = null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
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

                    // Progress Slider Custom Style matching thick track and tiny dot design
                    val progress = if (playerState.durationMs > 0) playerState.currentPositionMs.toFloat() / playerState.durationMs else 0f
                    var sliderPosition by remember(progress) { mutableStateOf(progress) }

                    Slider(
                        value = sliderPosition,
                        onValueChange = { sliderPosition = it },
                        onValueChangeFinished = {
                            audioPlayer.seekTo((sliderPosition * playerState.durationMs).toLong())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        track = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(sliderPosition)
                                        .fillMaxHeight()
                                        .background(Theme.color.brand.primary, RoundedCornerShape(3.dp))
                                )
                            }
                        },
                        thumb = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Theme.color.brand.primary, CircleShape)
                            )
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(playerState.currentPositionMs),
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                        Text(
                            text = formatTime(playerState.durationMs),
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Playback controls row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Repeat",
                            tint = Theme.color.surfaces.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Theme.color.surfaces.onSurface,
                            modifier = Modifier.size(32.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Theme.color.brand.primary)
                                .clickable {
                                    if (playerState.status == AudioPlayerStatus.PLAYING) {
                                        audioPlayer.pause()
                                    } else {
                                        audioPlayer.resume()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val painter = if (playerState.status == AudioPlayerStatus.PLAYING) {
                                rememberVectorPainter(Icons.Default.Pause)
                            } else {
                                painterResource(Res.drawable.ic_play)
                            }
                            Icon(
                                painter = painter,
                                contentDescription = "Play/Pause",
                                tint = Theme.color.brand.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = Theme.color.surfaces.onSurface,
                            modifier = Modifier.size(32.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Shuffle",
                            tint = Theme.color.surfaces.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
