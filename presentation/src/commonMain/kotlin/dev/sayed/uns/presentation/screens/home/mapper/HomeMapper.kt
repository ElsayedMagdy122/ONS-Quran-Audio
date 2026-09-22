package dev.sayed.uns.presentation.screens.home.mapper

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.screens.home.model.AlbumUiState
import dev.sayed.uns.presentation.screens.home.model.PlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.ReciterUiState
import dev.sayed.uns.presentation.screens.home.model.TrackUiState
import dev.sayed.uns.presentation.utils.formatTime

fun Reciter.toUiState(): ReciterUiState = ReciterUiState(
    id = id,
    name = nameArabic,
    imageUrl = photoUrl
)

fun Playlist.toUiState(): PlaylistUiState = PlaylistUiState(
    id = id,
    title = title,
    description = description ?: "قائمة تشغيل القرآن الكريم",
    imageUrl = coverImageUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
)

fun RecitationAlbum.toUiState(): AlbumUiState = AlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.nameArabic ?: titleArabic,
    riwayaName = riwaya.nameArabic,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)

fun SurahTrack.toUiState(): TrackUiState {
    val reciter = album?.reciter
    return toUiState(
        reciterName = reciter?.nameArabic ?: album?.titleArabic ?: "قارئ غير معروف",
        reciterImage = reciter?.photoUrl ?: album?.coverImageUrl ?: ""
    )
}

fun SurahTrack.toUiState(reciterName: String, reciterImage: String): TrackUiState = TrackUiState(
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
    verseTimings = verseTimings ?: emptyList()
)
