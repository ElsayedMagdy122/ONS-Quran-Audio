package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.BuildKonfig
import dev.sayed.uns.data.datasources.remote.dto.wallpaper.CategoryDto
import dev.sayed.uns.data.datasources.remote.dto.wallpaper.WallpaperDto
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.Wallpaper
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

class WallpaperRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getWallpapers(isArabic: Boolean = true): List<Wallpaper> {
        return safeCall {
            val categoriesMap = try {
                val catList = supabaseClient.postgrest["wallpaper_categories"]
                    .select(columns = Columns.ALL)
                    .decodeList<CategoryDto>()
                catList.associateBy { it.id }
            } catch (_: Exception) {
                emptyMap()
            }

            val dtos = supabaseClient.postgrest["wallpapers"]
                .select(columns = Columns.ALL)
                .decodeList<WallpaperDto>()

            if (dtos.isNotEmpty()) {
                val baseUrl = BuildKonfig.SUPABASE_URL.trimEnd('/')
                dtos.map { dto ->
                    val catDto = categoriesMap[dto.categoryId]
                    val catAr = catDto?.nameAr ?: ""
                    val catEn = catDto?.nameEn ?: ""
                    val categoryName = resolveCategoryName(catAr, catEn, isArabic)

                    val fullUrl = buildPublicWallpaperUrl(dto.url, baseUrl)

                    Wallpaper(
                        id = dto.id.ifBlank { dto.url },
                        title = categoryName,
                        category = categoryName,
                        url = fullUrl,
                        isVideo = dto.isVideo,
                        isFree = dto.isFree,
                        aspectRatio = if (dto.aspectRatio > 0f) dto.aspectRatio else 1.0f
                    )
                }.sortedByDescending { it.isFree }
            } else {
                emptyList()
            }
        }
    }

    private fun resolveCategoryName(catAr: String, catEn: String, isArabic: Boolean): String {
        return if (isArabic) {
            catAr.ifBlank { catEn.ifBlank { "عام" } }
        } else {
            catEn.ifBlank { catAr.ifBlank { "General" } }
        }
    }

    private fun buildPublicWallpaperUrl(rawUrl: String, baseUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return ""

        val filename = when {
            trimmed.contains("preview=") -> trimmed.substringAfter("preview=").substringBefore("&")
            trimmed.contains("/backgrounds/") -> trimmed.substringAfter("/backgrounds/").substringBefore("?")
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> return trimmed
            else -> trimmed
        }.trimStart('/')

        return "$baseUrl/storage/v1/object/public/backgrounds/$filename"
    }
}
