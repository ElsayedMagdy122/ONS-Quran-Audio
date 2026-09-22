package dev.sayed.uns.presentation.screens.album_detail.mapper

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailAlbumUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailVerseTimingUiState
import dev.sayed.uns.presentation.utils.formatTime

fun RecitationAlbum.toAlbumDetailAlbumUiState(): AlbumDetailAlbumUiState = AlbumDetailAlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.nameArabic ?: titleArabic,
    riwayaName = riwaya.nameArabic,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)

fun VerseTiming.toAlbumDetailVerseTimingUiState(): AlbumDetailVerseTimingUiState = AlbumDetailVerseTimingUiState(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun SurahTrack.toAlbumDetailTrackUiState(): AlbumDetailTrackUiState {
    val reciter = album?.reciter
    return toAlbumDetailTrackUiState(
        reciterName = reciter?.nameArabic ?: album?.titleArabic ?: "قارئ غير معروف",
        reciterImage = reciter?.photoUrl ?: album?.coverImageUrl ?: ""
    )
}

fun SurahTrack.toAlbumDetailTrackUiState(reciterName: String, reciterImage: String): AlbumDetailTrackUiState = AlbumDetailTrackUiState(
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
    verseTimings = verseTimings?.map { it.toAlbumDetailVerseTimingUiState() } ?: emptyList()
)
