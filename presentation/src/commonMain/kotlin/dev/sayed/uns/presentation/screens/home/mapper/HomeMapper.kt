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
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis

fun Reciter.toUiState(isArabic: Boolean = true): HomeReciterUiState {
    val twoMonthsInMillis = 60L * 24L * 60L * 60L * 1000L
    val isNew = createdAt > 0L && (getCurrentTimeMillis() - createdAt) <= twoMonthsInMillis
    return HomeReciterUiState(
        id = id,
        name = name,
        imageUrl = photoUrl,
        isNew = isNew,
        newBadgeText = ""
    )
}

fun Playlist.toUiState(): HomePlaylistUiState = HomePlaylistUiState(
    id = id,
    title = title,
    description = description?.takeIf { it.isNotBlank() }.orEmpty(),
    imageUrl = coverImageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
)

fun RecitationAlbum.toUiState(): HomeAlbumUiState = HomeAlbumUiState(
    id = id,
    title = title,
    imageUrl = coverImageUrl,
    reciterName = reciter?.name ?: title,
    riwayaName = riwaya.name,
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
        reciterName = reciter?.name ?: album?.title.orEmpty(),
        reciterImage = reciter?.photoUrl ?: album?.coverImageUrl.orEmpty()
    )
}

fun SurahTrack.toUiState(reciterName: String, reciterImage: String): HomeTrackUiState = HomeTrackUiState(
    id = id,
    albumId = albumId,
    surahNumber = surahNumber,
    title = title,
    artist = reciterName,
    imageUrl = reciterImage,
    audioUrl = audioUrl,
    durationText = formatTime(durationMs),
    durationMs = durationMs,
    albumName = album?.title,
    verseTimings = verseTimings?.map { t -> t.toUiState() } ?: emptyList()
)
