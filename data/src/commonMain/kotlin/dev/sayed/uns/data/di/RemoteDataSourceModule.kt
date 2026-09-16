package dev.sayed.uns.data.di

import dev.sayed.uns.data.remote.PlaylistRemoteDataSource
import dev.sayed.uns.data.remote.RecitationRemoteDataSource
import dev.sayed.uns.data.remote.ReciterRemoteDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val remoteDataSourceModule = module {
    singleOf(::RecitationRemoteDataSource)
    singleOf(::ReciterRemoteDataSource)
    singleOf(::PlaylistRemoteDataSource)
}
