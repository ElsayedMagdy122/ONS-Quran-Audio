package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.remote.WallpaperRemoteDataSource
import dev.sayed.uns.entity.Wallpaper
import dev.sayed.uns.repository.WallpaperRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WallpaperRepositoryImpl(
    private val remoteDataSource: WallpaperRemoteDataSource
) : WallpaperRepository {
    override fun getWallpapers(): Flow<List<Wallpaper>> = flow {
        val wallpapers = remoteDataSource.getWallpapers()
        emit(wallpapers)
    }
}
