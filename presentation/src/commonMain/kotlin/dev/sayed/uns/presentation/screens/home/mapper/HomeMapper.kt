package dev.sayed.uns.presentation.screens.home.mapper

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.presentation.screens.home.model.HomeTrackUiState
import dev.sayed.uns.presentation.screens.home.model.HomeVerseTimingUiState
import dev.sayed.uns.presentation.utils.formatTime

fun Reciter.toUiState(): HomeReciterUiState = HomeReciterUiState(
    id = id,
    name = nameArabic,
    imageUrl = photoUrl
)

fun Playlist.toUiState(): HomePlaylistUiState = HomePlaylistUiState(
    id = id,
    title = title,
    description = description ?: "قائمة تشغيل القرآن الكريم",
    imageUrl = coverImageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
)

fun RecitationAlbum.toUiState(): HomeAlbumUiState = HomeAlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.nameArabic ?: titleArabic,
    riwayaName = riwaya.nameArabic,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)

fun VerseTiming.toUiState(): HomeVerseTimingUiState = HomeVerseTimingUiState(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun SurahTrack.toUiState(): HomeTrackUiState {
    val reciter = album?.reciter
    return toUiState(
        reciterName = reciter?.nameArabic ?: album?.titleArabic ?: "قارئ غير معروف",
        reciterImage = reciter?.photoUrl ?: album?.coverImageUrl ?: ""
    )
}

fun SurahTrack.toUiState(reciterName: String, reciterImage: String): HomeTrackUiState = HomeTrackUiState(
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
    verseTimings = verseTimings?.map { it.toUiState() } ?: emptyList()
)
