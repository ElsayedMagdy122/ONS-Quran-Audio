package dev.sayed.uns.presentation.screens.search.mapper

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.presentation.screens.search.model.SearchAlbumUiState
import dev.sayed.uns.presentation.screens.search.model.SearchReciterUiState
import dev.sayed.uns.presentation.screens.search.model.SearchTrackUiState
import dev.sayed.uns.presentation.screens.search.model.SearchVerseTimingUiState
import dev.sayed.uns.presentation.utils.formatTime

fun Reciter.toSearchReciterUiState(): SearchReciterUiState = SearchReciterUiState(
    id = id,
    name = nameArabic,
    imageUrl = photoUrl
)

fun RecitationAlbum.toSearchAlbumUiState(): SearchAlbumUiState = SearchAlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.nameArabic ?: titleArabic,
    riwayaName = riwaya.nameArabic,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)

fun VerseTiming.toSearchVerseTimingUiState(): SearchVerseTimingUiState = SearchVerseTimingUiState(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun SurahTrack.toSearchTrackUiState(): SearchTrackUiState {
    val reciter = album?.reciter
    return toSearchTrackUiState(
        reciterName = reciter?.nameArabic ?: album?.titleArabic ?: "قارئ غير معروف",
        reciterImage = reciter?.photoUrl ?: album?.coverImageUrl ?: ""
    )
}

fun SurahTrack.toSearchTrackUiState(reciterName: String, reciterImage: String): SearchTrackUiState = SearchTrackUiState(
    id = id,
    albumId = albumId,
    surahNumber = surahNumber,
    title = surahNameArabic,
    artist = reciterName,
    imageUrl = reciterImage,
    audioUrl = audioUrl,
    durationText = formatTime(durationMs),
    durationMs = durationMs,
    albumName = album?.titleArabic,
    verseTimings = verseTimings?.map { it.toSearchVerseTimingUiState() } ?: emptyList()
)
