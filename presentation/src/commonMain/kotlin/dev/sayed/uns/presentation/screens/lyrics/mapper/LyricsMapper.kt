package dev.sayed.uns.presentation.screens.lyrics.mapper

import dev.sayed.uns.entity.Surah
import dev.sayed.uns.entity.Verse
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsSurahUiState
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsVerseTimingUiState
import dev.sayed.uns.presentation.screens.lyrics.model.LyricsVerseUiState

fun VerseTiming.toLyricsVerseTimingUiState(): LyricsVerseTimingUiState = LyricsVerseTimingUiState(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun Verse.toLyricsVerseUiState(): LyricsVerseUiState = LyricsVerseUiState(
    verseNumber = aya_no,
    text = text
)

fun Surah.toLyricsSurahUiState(): LyricsSurahUiState = LyricsSurahUiState(
    id = id,
    verses = verses.map { it.toLyricsVerseUiState() }
)
