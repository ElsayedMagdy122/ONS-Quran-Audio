package dev.sayed.uns.data.di

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.UnsDatabase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val databaseDaosModule = module {
    singleOf(::PreferencesManager)
    single { get<UnsDatabase>().favoriteTrackDao() }
    single { get<UnsDatabase>().historyDao() }
    single { get<UnsDatabase>().customPlaylistDao() }
    single { get<UnsDatabase>().customPlaylistTrackDao() }
    single { get<UnsDatabase>().searchHistoryDao() }
    single { get<UnsDatabase>().catalogCacheDao() }
    single { get<UnsDatabase>().downloadedTrackDao() }
    single { get<UnsDatabase>().notificationDao() }
    single { get<UnsDatabase>().reminderDao() }
    single { get<UnsDatabase>().listeningStatsDao() }
}
