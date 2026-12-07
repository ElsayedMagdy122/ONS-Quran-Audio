package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState

@Composable
fun VersesOverlayCard(
    lyricsState: LyricsUiState,
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false
) {
    val surah = lyricsState.currentSurah
    val activeVerseNo = lyricsState.activeVerseNumber

    val activeVerse = surah?.verses?.find { it.verseNumber == activeVerseNo } ?: surah?.verses?.firstOrNull()

    val textColor = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface
    val subTextColor = if (hasCustomBackground) Color.White.copy(alpha = 0.85f) else Theme.color.surfaces.onSurfaceVariant

    var displayedVerse by remember { mutableStateOf(activeVerse) }
    var targetAlpha by remember { mutableStateOf(1f) }

    LaunchedEffect(activeVerse) {
        if (activeVerse != displayedVerse) {
            targetAlpha = 0f
            kotlinx.coroutines.delay(180)
            displayedVerse = activeVerse
            targetAlpha = 1f
        }
    }

    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(200),
        label = "verse_fade"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        val verse = displayedVerse
        if (verse != null) {
            Text(
                text = verse.text,
                style = Theme.textStyle.quran.copy(
                    fontSize = 28.sp,
                    lineHeight = 44.sp,
                    textAlign = TextAlign.Center
                ),
                color = textColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { this.alpha = alpha }
            )
        } else {
            Text(
                text = "استمع للآيات الكريمة...",
                style = Theme.textStyle.body.smallRegular16,
                color = subTextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { this.alpha = alpha }
            )
        }
    }
}
