package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.remote.WallpaperRemoteDataSource
import dev.sayed.uns.entity.Wallpaper
import dev.sayed.uns.repository.WallpaperRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WallpaperRepositoryImpl(
    private val remoteDataSource: WallpaperRemoteDataSource,
    private val preferencesManager: PreferencesManager
) : WallpaperRepository {
    override fun getWallpapers(): Flow<List<Wallpaper>> = flow {
        val isArabic = preferencesManager.isArabic()
        val wallpapers = remoteDataSource.getWallpapers(isArabic)
        emit(wallpapers)
    }

    override fun getSelectedWallpaper(): Flow<String?> = preferencesManager.selectedWallpaperFlow

    override suspend fun saveSelectedWallpaper(wallpaperUrl: String?) {
        preferencesManager.setSelectedWallpaper(wallpaperUrl)
    }
}
