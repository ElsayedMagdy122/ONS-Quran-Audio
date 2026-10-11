package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.local.entity.FavoriteTrackEntity
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack

fun FavoriteTrackEntity.toSurahTrack(isArabic: Boolean): SurahTrack {
    val chosenTitle = if (isArabic) titleArabic.ifEmpty { titleEnglish } else titleEnglish.ifEmpty { titleArabic }
    val chosenReciter = if (isArabic) reciterNameArabic.ifEmpty { reciterNameEnglish } else reciterNameEnglish.ifEmpty { reciterNameArabic }
    val chosenAlbum = if (isArabic) albumNameArabic?.ifEmpty { albumNameEnglish } ?: chosenTitle else albumNameEnglish?.ifEmpty { albumNameArabic } ?: chosenTitle

    return SurahTrack(
        id = trackId,
        albumId = albumId,
        surahNumber = surahNumber,
        title = chosenTitle,
        audioUrl = audioUrl,
        durationMs = durationMs,
        hasVerseTiming = false,
        verseTimings = null,
        album = RecitationAlbum(
            id = albumId,
            reciterId = "",
            riwaya = Riwaya("", "", "", null),
            title = chosenAlbum,
            coverImageUrl = imageUrl,
            surahsCount = 114,
            type = "",
            externalId = null,
            reciter = Reciter(
                id = "",
                name = chosenReciter,
                photoUrl = imageUrl,
                bio = null,
                country = null
            )
        )
    )
}

fun SurahTrack.toFavoriteTrackEntity(timestamp: Long): FavoriteTrackEntity = FavoriteTrackEntity(
    trackId = id,
    albumId = albumId,
    surahNumber = surahNumber,
    titleArabic = title,
    titleEnglish = title,
    audioUrl = audioUrl,
    durationMs = durationMs,
    reciterNameArabic = album?.reciter?.name ?: "",
    reciterNameEnglish = album?.reciter?.name ?: "",
    albumNameArabic = album?.title,
    albumNameEnglish = album?.title,
    imageUrl = album?.coverImageUrl ?: album?.reciter?.photoUrl ?: "",
    timestamp = timestamp
)
