package dev.sayed.uns.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.player.components.WaveformProgress
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.hafs
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import uns.presentation.generated.resources.ic_play
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected

@Composable
fun PlayerScreen(
    navController: NavController,
    viewModel: PlayerViewModel = koinViewModel()
) {
    val state by viewModel.playerState.collectAsState()
    val screenState by viewModel.screenState.collectAsState()
    
    PlayerScreenContent(
        state = state,
        activeVerseText = screenState.activeVerseText,
        onBackClick = { navController.popBackStack() },
        onSeek = { viewModel.seekTo(it) },
        onPlayPause = { viewModel.playPause() },
        onLyricsClick = { navController.navigate(Route.Lyrics) }
    )
}

@Composable
fun PlayerScreenContent(
    state: dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState,
    activeVerseText: String?,
    onBackClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onPlayPause: () -> Unit,
    onLyricsClick: () -> Unit
) {
    val currentTrack = state.currentTrack ?: return
    val hafsFontFamily = androidx.compose.ui.text.font.FontFamily(org.jetbrains.compose.resources.Font(Res.font.hafs))

    Scaffold(
        fullScreen = true,
        backgroundColor = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Blurred Background
            Image(
                model = currentTrack.imageUrl.takeIf { it.isNotEmpty() } ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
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
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onBackClick() }
                    )
                    Text(
                        text = "Now playing",
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Album Art
                Image(
                    model = currentTrack.imageUrl.takeIf { it.isNotEmpty() } ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.85f) // Slightly smaller to give space for verse text
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                )

                Spacer(modifier = Modifier.height(32.dp))
                
                // Verse Text / Info Area
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (activeVerseText != null) {
                        Text(
                            text = activeVerseText,
                            style = Theme.textStyle.quran.copy(
                                fontFamily = hafsFontFamily,
                                fontSize = 28.sp,
                                textAlign = TextAlign.Center
                            ),
                            color = Theme.color.brand.primary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentTrack.title,
                            style = Theme.textStyle.label.mediumMedium16,
                            color = Theme.color.surfaces.onSurfaceVariant,
                        )
                    } else {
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentTrack.artist,
                            style = Theme.textStyle.body.mediumMedium14,
                            color = Theme.color.surfaces.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    var isFavourite by remember(currentTrack.id) { mutableStateOf(false) }
                    Icon(
                        painter = painterResource(if (isFavourite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                        contentDescription = "Favorite",
                        tint = if (isFavourite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { isFavourite = !isFavourite }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Waveform Progress
                WaveformProgress(
                    progress = state.progress,
                    onProgressChange = { newProgress ->
                        onSeek((newProgress * state.durationMs).toLong())
                    },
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

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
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
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Theme.color.brand.primary)
                            .clickable { onPlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        val painter = if (state.status == AudioPlayerStatus.PLAYING) {
                            rememberVectorPainter(Icons.Default.Pause)
                        } else {
                            painterResource(Res.drawable.ic_play)
                        }
                        Icon(
                            painter = painter,
                            contentDescription = "Play/Pause",
                            tint = Theme.color.brand.onPrimary,
                            modifier = Modifier.size(40.dp)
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

                Spacer(modifier = Modifier.height(48.dp))

                // Lyrics toggle
                Column(
                    modifier = Modifier
                        .clickable { onLyricsClick() }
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
    }
}

@Preview
@Composable
private fun PlayerScreenPreview() {
    UNSTheme {
        PlayerScreenContent(
            state = dev.sayed.uns.presentation.screens.player.model.AudioPlayerUiState(
                currentTrack = dev.sayed.uns.presentation.screens.home.model.TrackUiState(
                    "1", "1", 2, "Surah Al-Baqarah", "Mishary Al-Afasy", "", "", "20:00", 1200000, emptyList()
                ),
                status = AudioPlayerStatus.PLAYING,
                currentPositionMs = 300000,
                durationMs = 1200000,
                progress = 0.25f
            ),
            activeVerseText = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
            onBackClick = {},
            onSeek = {},
            onPlayPause = {},
            onLyricsClick = {}
        )
    }
}
