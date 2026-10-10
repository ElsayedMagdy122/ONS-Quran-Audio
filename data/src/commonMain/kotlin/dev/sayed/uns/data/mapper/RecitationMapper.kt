package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.remote.dto.track.RiwayaDto
import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.datasources.remote.dto.track.VerseTimingDto
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming

fun RiwayaDto?.toRiwaya(isArabic: Boolean = true): Riwaya? {
    if (this == null) return null
    val aName = nameArabic
    val eName = nameEnglish ?: ""
    val chosenName = if (isArabic) aName.ifEmpty { eName.ifEmpty { aName } } else eName.ifEmpty { aName }
    return Riwaya(
        id = id,
        name = chosenName,
        imageUrl = imageUrl ?: "",
        description = description
    )
}

fun ReciterDto?.toReciter(isArabic: Boolean = true): Reciter? {
    if (this == null) return null
    val aName = nameArabic
    val eName = nameEnglish ?: ""
    val chosenName = if (isArabic) aName.ifEmpty { eName.ifEmpty { aName } } else eName.ifEmpty { aName }
    return Reciter(
        id = id,
        name = chosenName,
        photoUrl = photoUrl ?: "",
        bio = bio,
        country = country
    )
}

fun RecitationAlbumDto?.toRecitationAlbum(isArabic: Boolean = true): RecitationAlbum? {
    if (this == null) return null
    val mappedRiwaya = riwaya.toRiwaya(isArabic) ?: Riwaya(riwayaId ?: "", "", "", null)
    val aTitle = titleArabic
    val eTitle = titleEnglish ?: ""
    val albumTitle = if (isArabic) aTitle.ifEmpty { eTitle.ifEmpty { aTitle } } else eTitle.ifEmpty { aTitle }
    return RecitationAlbum(
        id = id,
        reciterId = reciterId,
        riwaya = mappedRiwaya,
        title = albumTitle,
        coverImageUrl = coverImageUrl ?: "",
        surahsCount = surahsCount,
        type = type,
        externalId = externalId,
        reciter = reciter.toReciter(isArabic)
    )
}

fun SurahTrackDto?.toSurahTrack(isArabic: Boolean = true): SurahTrack? {
    if (this == null) return null
    val aName = surahNameArabic ?: ""
    val eName = surahNameEnglish ?: ""
    val trackTitle = if (isArabic) aName.ifEmpty { eName } else eName.ifEmpty { aName }
    return SurahTrack(
        id = id,
        albumId = albumId,
        surahNumber = surahNumber,
        title = trackTitle,
        audioUrl = audioUrl,
        durationMs = durationMs,
        hasVerseTiming = hasVerseTiming,
        verseTimings = verseTimings?.mapNotNull { it.toVerseTiming() } ?: emptyList(),
        album = album.toRecitationAlbum(isArabic)
    )
}

fun VerseTimingDto?.toVerseTiming(): VerseTiming? {
    if (this == null) return null
    return VerseTiming(
        verseNumber = verseNumber,
        startTimeMs = startTimeMs,
        endTimeMs = endTimeMs
    )
}
