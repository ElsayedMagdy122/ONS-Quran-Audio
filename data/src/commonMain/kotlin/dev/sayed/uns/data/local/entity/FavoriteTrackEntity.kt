package dev.sayed.uns.data.local.entity

import androidx.room.Entity
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack

@Entity(
    tableName = "favorite_tracks",
    primaryKeys = ["trackId", "albumId"]
)
data class FavoriteTrackEntity(
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val titleArabic: String,
    val titleEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val reciterNameArabic: String,
    val reciterNameEnglish: String,
    val albumNameArabic: String?,
    val albumNameEnglish: String?,
    val imageUrl: String,
    val timestamp: Long
)

fun FavoriteTrackEntity.toDomain(isArabic: Boolean): SurahTrack {
    val chosenTitle = if (isArabic) titleArabic.ifEmpty { titleEnglish } else titleEnglish.ifEmpty { titleArabic }
    val chosenReciter = if (isArabic) reciterNameArabic.ifEmpty { reciterNameEnglish } else reciterNameEnglish.ifEmpty { reciterNameArabic }
    val chosenAlbum = if (isArabic) albumNameArabic?.ifEmpty { albumNameEnglish } ?: chosenTitle else albumNameEnglish?.ifEmpty { albumNameArabic } ?: chosenTitle

    return SurahTrack(
        id = trackId,
        albumId = albumId,
        surahNumber = surahNumber,
        titleArabic = chosenTitle,
        titleEnglish = titleEnglish,
        audioUrl = audioUrl,
        durationMs = durationMs,
        hasVerseTiming = false,
        verseTimings = null,
        album = RecitationAlbum(
            id = albumId,
            reciterId = "",
            riwaya = Riwaya("", "", "", null),
            titleArabic = chosenAlbum,
            titleEnglish = albumNameEnglish ?: chosenTitle,
            coverImageUrl = imageUrl,
            surahsCount = 114,
            type = "",
            serverApiId = null,
            reciter = Reciter(
                id = "",
                nameArabic = chosenReciter,
                nameEnglish = reciterNameEnglish.ifEmpty { chosenReciter },
                photoUrl = imageUrl,
                bio = null,
                country = null
            )
        )
    )
}

fun SurahTrack.toFavoriteEntity(timestamp: Long): FavoriteTrackEntity = FavoriteTrackEntity(
    trackId = id,
    albumId = albumId,
    surahNumber = surahNumber,
    titleArabic = titleArabic,
    titleEnglish = titleEnglish,
    audioUrl = audioUrl,
    durationMs = durationMs,
    reciterNameArabic = album?.reciter?.nameArabic ?: album?.reciter?.name ?: "",
    reciterNameEnglish = album?.reciter?.nameEnglish ?: album?.reciter?.name ?: "",
    albumNameArabic = album?.titleArabic,
    albumNameEnglish = album?.titleEnglish,
    imageUrl = album?.coverImageUrl ?: album?.reciter?.photoUrl ?: "",
    timestamp = timestamp
)
