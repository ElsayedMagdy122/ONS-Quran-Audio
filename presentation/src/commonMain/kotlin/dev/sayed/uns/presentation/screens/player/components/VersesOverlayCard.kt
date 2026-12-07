package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Dynamic Verse-by-Verse (آية آية) ONLY - Pure White when wallpaper background is active
        AnimatedContent(
            targetState = activeVerse,
            transitionSpec = {
                fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "verse_animation"
        ) { verse ->
            if (verse != null) {
                Text(
                    text = verse.text,
                    style = Theme.textStyle.quran.copy(
                        fontSize = 28.sp,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.Center
                    ),
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "استمع للآيات الكريمة...",
                    style = Theme.textStyle.body.smallRegular16,
                    color = subTextColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
