package dev.sayed.uns.data.di

import dev.sayed.uns.data.datasources.remote.PlaylistRemoteDataSource
import dev.sayed.uns.data.datasources.remote.RecitationRemoteDataSource
import dev.sayed.uns.data.datasources.remote.ReciterRemoteDataSource
import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.datasources.remote.WallpaperRemoteDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val remoteDataSourceModule = module {
    singleOf(::RecitationRemoteDataSource)
    singleOf(::ReciterRemoteDataSource)
    singleOf(::PlaylistRemoteDataSource)
    singleOf(::UserRemoteDataSource)
    singleOf(::WallpaperRemoteDataSource)
}
