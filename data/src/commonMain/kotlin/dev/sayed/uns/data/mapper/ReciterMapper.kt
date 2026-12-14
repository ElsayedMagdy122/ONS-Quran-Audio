package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.local.entity.ReciterCacheEntity
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.Reciter

fun ReciterDto.toReciterCacheEntity(isArabic: Boolean): ReciterCacheEntity {
    val reciterName = if (isArabic) nameArabic.ifEmpty { nameEnglish?.ifEmpty { nameArabic } ?: nameArabic } else nameEnglish?.ifEmpty { nameArabic } ?: nameArabic
    val createdMillis = parseTimestamp(createdAt)
    return ReciterCacheEntity(
        id = id,
        name = reciterName,
        photoUrl = formatStorageUrl(photoUrl, "reciters"),
        bio = bio,
        country = country,
        createdAt = createdMillis,
        cachedAt = getCurrentTimeMillis()
    )
}

fun ReciterCacheEntity.toReciter(): Reciter {
    return Reciter(
        id = id,
        name = name,
        photoUrl = photoUrl,
        bio = bio,
        country = country,
        createdAt = createdAt
    )
}

private fun parseTimestamp(timestampStr: String?): Long {
    if (timestampStr.isNullOrBlank()) return getCurrentTimeMillis()
    timestampStr.toLongOrNull()?.let { return it }
    return try {
        val clean = timestampStr.replace("Z", "").split("+")[0]
        val parts = clean.split("T")
        if (parts.size != 2) return getCurrentTimeMillis()
        val dateParts = parts[0].split("-")
        if (dateParts.size < 3) return getCurrentTimeMillis()

        val year = dateParts[0].toInt()
        val month = dateParts[1].toInt()
        val day = dateParts[2].toInt()

        val approxDays = (year * 365L) + (month * 30L) + day
        approxDays * 24L * 60L * 60L * 1000L
    } catch (_: Exception) {
        getCurrentTimeMillis()
    }
}
