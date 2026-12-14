package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.datasources.local.entity.AlbumCacheEntity
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya

fun RecitationAlbumDto.toAlbumCacheEntity(isArabic: Boolean): AlbumCacheEntity {
    val albumTitle = if (isArabic) titleArabic.ifEmpty { titleEnglish ?: titleArabic } else titleEnglish?.ifEmpty { titleArabic } ?: titleArabic
    val reciterObj = reciter
    val rName = if (reciterObj != null) {
        if (isArabic) reciterObj.nameArabic.ifEmpty { reciterObj.nameEnglish ?: reciterObj.nameArabic } else reciterObj.nameEnglish?.ifEmpty { reciterObj.nameArabic } ?: reciterObj.nameArabic
    } else ""
    val rPhoto = formatStorageUrl(reciterObj?.photoUrl, "reciters")

    return AlbumCacheEntity(
        id = id,
        reciterId = reciterId,
        riwayaId = riwayaId,
        title = albumTitle,
        type = type,
        coverImageUrl = formatStorageUrl(coverImageUrl, "album_cover"),
        surahsCount = surahsCount,
        playCount = playCount,
        externalId = externalId,
        reciterName = rName,
        reciterPhotoUrl = rPhoto,
        cachedAt = getCurrentTimeMillis()
    )
}

fun AlbumCacheEntity.toRecitationAlbum(): RecitationAlbum {
    return RecitationAlbum(
        id = id,
        reciterId = reciterId,
        riwaya = Riwaya(riwayaId ?: "", ""),
        title = title,
        coverImageUrl = coverImageUrl ?: "",
        surahsCount = surahsCount,
        type = type,
        externalId = externalId,
        reciter = Reciter(
            id = reciterId,
            name = reciterName,
            photoUrl = reciterPhotoUrl,
            bio = null,
            country = null
        )
    )
}
