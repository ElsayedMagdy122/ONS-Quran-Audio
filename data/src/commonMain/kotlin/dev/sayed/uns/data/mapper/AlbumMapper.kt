package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.datasources.local.entity.AlbumCacheEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya

fun RecitationAlbumDto.toCacheEntity(isArabic: Boolean): AlbumCacheEntity {
    val albumTitle = if (isArabic) titleArabic.ifEmpty { titleEnglish } else titleEnglish.ifEmpty { titleArabic }
    val reciterObj = reciter
    val rName = if (reciterObj != null) {
        if (isArabic) reciterObj.nameArabic.ifEmpty { reciterObj.nameEnglish } else reciterObj.nameEnglish.ifEmpty { reciterObj.nameArabic }
    } else ""
    val rPhoto = reciterObj?.photoUrl ?: ""

    return AlbumCacheEntity(
        id = id,
        reciterId = reciterId,
        riwayaId = riwayaId,
        title = albumTitle,
        type = type,
        coverImageUrl = coverImageUrl,
        surahsCount = surahsCount,
        playCount = playCount,
        serverApiId = serverApiId,
        reciterName = rName,
        reciterPhotoUrl = rPhoto,
        cachedAt = getCurrentTimeMillis()
    )
}

fun AlbumCacheEntity.toDomain(): RecitationAlbum {
    return RecitationAlbum(
        id = id,
        reciterId = reciterId,
        riwaya = Riwaya(riwayaId, "", "", null),
        title = title,
        coverImageUrl = coverImageUrl,
        surahsCount = surahsCount,
        type = type,
        serverApiId = serverApiId,
        reciter = Reciter(
            id = reciterId,
            name = reciterName,
            photoUrl = reciterPhotoUrl,
            bio = null,
            country = null
        )
    )
}
