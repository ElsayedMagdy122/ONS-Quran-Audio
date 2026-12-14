package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsUiState
import dev.sayed.uns.presentation.utils.toLocalizedNumber

@Composable
fun VersesOverlayCard(
    lyricsState: LyricsUiState,
    selectedStartVerse: Int = 1,
    selectedEndVerse: Int = 1,
    isVerseRangeActive: Boolean = false,
    onSetVerseRange: (start: Int, end: Int) -> Unit = { _, _ -> },
    onClearVerseRange: () -> Unit = {},
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false
) {
    val surah = lyricsState.currentSurah
    val activeVerseNo = lyricsState.activeVerseNumber
    val totalVerses = surah?.verses?.size ?: 114

    var startVerse by remember(surah?.id, selectedStartVerse) {
        mutableStateOf(if (selectedStartVerse in 1..totalVerses) selectedStartVerse else 1)
    }
    var endVerse by remember(surah?.id, selectedEndVerse) {
        mutableStateOf(if (selectedEndVerse in 1..totalVerses) selectedEndVerse else totalVerses.coerceAtLeast(1))
    }
    var isRangePickerOpen by remember { mutableStateOf(false) }

    val activeVerse = surah?.verses?.find { it.verseNumber == activeVerseNo } ?: surah?.verses?.firstOrNull()

    val containerBg = if (hasCustomBackground) {
        Theme.color.surfaces.surfaceContainer.copy(alpha = 0.65f)
    } else {
        Theme.color.surfaces.surfaceContainer
    }
    val textColor = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface
    val subTextColor = if (hasCustomBackground) Color.White.copy(alpha = 0.85f) else Theme.color.surfaces.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(containerBg)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Verse Range Header Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Range Picker Toggle Chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isVerseRangeActive) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant)
                        .clickable { isRangePickerOpen = !isRangePickerOpen }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isVerseRangeActive) {
                            "نطاق: آية ${startVerse.toLocalizedNumber()} إلى ${endVerse.toLocalizedNumber()} 🔁"
                        } else {
                            "تحديد نطاق الآيات ⚙️"
                        },
                        style = Theme.textStyle.label.smallRegular12.copy(fontWeight = FontWeight.Bold),
                        color = if (isVerseRangeActive) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
                    )
                }

                if (isVerseRangeActive) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Theme.color.surfaces.surfaceVariant)
                            .clickable {
                                onClearVerseRange()
                                isRangePickerOpen = false
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "إلغاء ✕",
                            style = Theme.textStyle.label.smallRegular12,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }
                }
            }

            // Expanded Verse Range Selection Box
            if (isRangePickerOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.7f))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start Verse Controls
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "من الآية",
                                style = Theme.textStyle.label.smallRegular12,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.surfaces.surfaceContainer)
                                        .clickable {
                                            if (startVerse > 1) {
                                                startVerse--
                                                if (startVerse > endVerse) endVerse = startVerse
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("-", style = Theme.textStyle.title.largeBold16, color = textColor)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = startVerse.toLocalizedNumber(),
                                    style = Theme.textStyle.title.largeBold16,
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.surfaces.surfaceContainer)
                                        .clickable {
                                            if (startVerse < totalVerses) {
                                                startVerse++
                                                if (startVerse > endVerse) endVerse = startVerse
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", style = Theme.textStyle.title.largeBold16, color = textColor)
                                }
                            }
                        }

                        // End Verse Controls
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "إلى الآية",
                                style = Theme.textStyle.label.smallRegular12,
                                color = Theme.color.surfaces.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.surfaces.surfaceContainer)
                                        .clickable {
                                            if (endVerse > startVerse) endVerse--
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("-", style = Theme.textStyle.title.largeBold16, color = textColor)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = endVerse.toLocalizedNumber(),
                                    style = Theme.textStyle.title.largeBold16,
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.surfaces.surfaceContainer)
                                        .clickable {
                                            if (endVerse < totalVerses) endVerse++
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", style = Theme.textStyle.title.largeBold16, color = textColor)
                                }
                            }
                        }
                    }

                    // Apply Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Theme.color.brand.primary)
                            .clickable {
                                onSetVerseRange(startVerse, endVerse)
                                isRangePickerOpen = false
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "حفظ وتكرار النطاق 🔁",
                            style = Theme.textStyle.label.mediumMedium14,
                            color = Theme.color.brand.onPrimary
                        )
                    }
                }
            }

            // Dynamic Verse Text
            AnimatedContent(
                targetState = activeVerse,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "verse_animation"
            ) { verse ->
                if (verse != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = verse.text,
                            style = Theme.textStyle.quran.copy(
                                fontSize = 24.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.Center
                            ),
                            color = textColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الآية ${verse.verseNumber.toLocalizedNumber()}",
                            style = Theme.textStyle.label.smallRegular12,
                            color = subTextColor
                        )
                    }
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
}
