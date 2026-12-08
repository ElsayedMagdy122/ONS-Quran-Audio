package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.BuildKonfig
import dev.sayed.uns.entity.Wallpaper
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage

class WallpaperRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getWallpapers(): List<Wallpaper> {
        return try {
            println("UNS_WALLPAPER_DEBUG: Requesting files from Supabase Storage bucket 'backgrounds'...")
            val bucket = supabaseClient.storage.from("backgrounds")
            val files = bucket.list()
            println("UNS_WALLPAPER_DEBUG: Raw files received from bucket.list(): size=${files.size}, files=${files.map { it.name }}")

            val aspectRatios = listOf(0.85f, 1.25f, 1.10f, 0.75f, 1.30f, 0.90f)

            val filteredFiles = files.filter { item ->
                !item.name.startsWith(".")
            }
            println("UNS_WALLPAPER_DEBUG: Filtered valid image files: count=${filteredFiles.size}")

            val baseUrl = BuildKonfig.SUPABASE_URL.trimEnd('/')
            val result = filteredFiles.mapIndexed { index, item ->
                // Construct the full public URL programmatically using protected BuildKonfig configuration
                val publicUrl = "$baseUrl/storage/v1/object/public/backgrounds/${item.name}"
                println("UNS_WALLPAPER_DEBUG: File #$index: name='${item.name}', publicUrl='$publicUrl'")
                val aspectRatio = aspectRatios[index % aspectRatios.size]
                Wallpaper(
                    id = item.name,
                    url = publicUrl,
                    aspectRatio = aspectRatio
                )
            }
            println("UNS_WALLPAPER_DEBUG: Final mapped wallpapers list size = ${result.size}")
            result
        } catch (e: Exception) {
            println("UNS_WALLPAPER_DEBUG: ERROR fetching wallpapers from Supabase Storage: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }
}
