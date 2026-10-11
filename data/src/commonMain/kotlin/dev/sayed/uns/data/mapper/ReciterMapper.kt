package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.local.entity.ReciterCacheEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.Reciter

fun ReciterDto.toReciterCacheEntity(isArabic: Boolean): ReciterCacheEntity {
    val reciterName = if (isArabic) nameArabic.ifEmpty { nameEnglish?.ifEmpty { nameArabic } ?: nameArabic } else nameEnglish?.ifEmpty { nameArabic } ?: nameArabic
    return ReciterCacheEntity(
        id = id,
        name = reciterName,
        photoUrl = photoUrl ?: "",
        bio = bio,
        country = country,
        viewCount = viewCount,
        cachedAt = getCurrentTimeMillis()
    )
}

fun ReciterCacheEntity.toReciter(): Reciter {
    return Reciter(
        id = id,
        name = name,
        photoUrl = photoUrl,
        bio = bio,
        country = country
    )
}
