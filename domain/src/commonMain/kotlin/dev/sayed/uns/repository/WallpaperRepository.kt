package dev.sayed.uns.repository

import dev.sayed.uns.entity.Wallpaper
import kotlinx.coroutines.flow.Flow

interface WallpaperRepository {
    fun getWallpapers(): Flow<List<Wallpaper>>
    fun getSelectedWallpaper(): Flow<String?>
    suspend fun saveSelectedWallpaper(wallpaperUrl: String?)
}
