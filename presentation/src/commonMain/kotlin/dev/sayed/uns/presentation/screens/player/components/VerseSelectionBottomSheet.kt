package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.text_style.Hafs
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.Surah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseSelectionBottomSheet(
    isBottomSheetOpen: Boolean,
    currentSurah: Surah?,
    selectedStartVerse: Int?,
    selectedEndVerse: Int?,
    onSelectStartVerse: (Int) -> Unit,
    onSelectEndVerse: (Int) -> Unit,
    onPlayVerseRange: (Int, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val verses = currentSurah?.verses ?: emptyList()
    val filteredVerses = remember(verses, searchQuery) {
        if (searchQuery.isBlank()) verses
        else verses.filter {
            it.text.contains(searchQuery, ignoreCase = true) ||
                    it.aya_no.toString().contains(searchQuery)
        }
    }

    BottomSheet(
        isVisible = isBottomSheetOpen,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header matching QueueBottomSheet and other design system sheets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.select_verses),
                    style = Theme.textStyle.display.largeBold20,
                    color = Theme.color.surfaces.onSurface
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.surfaceContainer)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        style = Theme.textStyle.label.mediumMedium12,
                        color = Theme.color.surfaces.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selection summary if any
            if (selectedStartVerse != null) {
                Text(
                    text = "البداية: آية $selectedStartVerse" + if (selectedEndVerse != null) " | النهاية: آية $selectedEndVerse" else "",
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.brand.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Search verses input field
            InputField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(Res.string.search_verse_placeholder),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (verses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_verses_available),
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                ) {
                    items(filteredVerses, key = { it.aya_no }) { verse ->
                        val isStart = selectedStartVerse == verse.aya_no
                        val isEnd = selectedEndVerse == verse.aya_no

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isStart -> Theme.color.brand.primary.copy(alpha = 0.2f)
                                        isEnd -> Theme.color.brand.primary.copy(alpha = 0.1f)
                                        else -> Theme.color.surfaces.surfaceContainer
                                    }
                                )
                                .border(
                                    width = if (isStart || isEnd) 1.5.dp else 0.dp,
                                    color = if (isStart || isEnd) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    onSelectStartVerse(verse.aya_no)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Verse number badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isStart) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = verse.aya_no.toString(),
                                    style = Theme.textStyle.label.smallRegular12,
                                    color = if (isStart) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Verse text
                            Text(
                                text = verse.text,
                                style = Theme.textStyle.body.smallRegular16.copy(fontFamily = Hafs),
                                color = Theme.color.surfaces.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Action buttons (Start / End)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Start button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isStart) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant)
                                        .clickable {
                                            onSelectStartVerse(verse.aya_no)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isStart) stringResource(Res.string.start_verse_label) + " ✓" else stringResource(Res.string.start_verse_label),
                                        style = Theme.textStyle.label.smallRegular12,
                                        color = if (isStart) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurfaceVariant
                                    )
                                }

                                // End button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isEnd) Theme.color.brand.primary else Theme.color.surfaces.surfaceVariant)
                                        .clickable {
                                            onSelectEndVerse(verse.aya_no)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isEnd) stringResource(Res.string.end_verse_label) + " ✓" else stringResource(Res.string.end_verse_label),
                                        style = Theme.textStyle.label.smallRegular12,
                                        color = if (isEnd) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Play confirmation button using Design System Button
            if (selectedStartVerse != null) {
                Button(
                    text = stringResource(Res.string.action_play),
                    onClick = {
                        onPlayVerseRange(selectedStartVerse, selectedEndVerse)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
