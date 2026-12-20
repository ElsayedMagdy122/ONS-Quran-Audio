package dev.sayed.uns.presentation.screens.lyrics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsSurahUiState

@Composable
fun LyricsVersesSection(
    currentSurah: LyricsSurahUiState?,
    isSurahLoading: Boolean,
    activeVerseNumber: Int,
    lazyListState: LazyListState,
    onVerseClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        if (isSurahLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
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
                                onVerseClick(verse.verseNumber.toLong())
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = verse.text,
                            style = if (isActive) Theme.textStyle.quran.copy(fontSize = 26.sp) else Theme.textStyle.quran,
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
}

@Preview
@Composable
private fun LyricsVersesSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        LyricsVersesSection(
            currentSurah = null,
            isSurahLoading = false,
            activeVerseNumber = 1,
            lazyListState = rememberLazyListState(),
            onVerseClick = {}
        )
    }
}
