package dev.sayed.uns.data.di

import dev.sayed.uns.data.repository.AlbumRepositoryImpl
import dev.sayed.uns.data.repository.FavoriteRepositoryImpl
import dev.sayed.uns.data.repository.HistoryRepositoryImpl
import dev.sayed.uns.data.repository.PlaylistRepositoryImpl
import dev.sayed.uns.data.repository.ReciterRepositoryImpl
import dev.sayed.uns.data.repository.SearchHistoryRepositoryImpl
import dev.sayed.uns.data.repository.SettingsRepositoryImpl
import dev.sayed.uns.data.repository.TrackRepositoryImpl
import dev.sayed.uns.data.repository.UserRepositoryImpl
import dev.sayed.uns.data.repository.NotificationRepositoryImpl
import dev.sayed.uns.data.repository.WallpaperRepositoryImpl
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.SearchHistoryRepository
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.TrackRepository
import dev.sayed.uns.repository.UserRepository
import dev.sayed.uns.repository.NotificationRepository
import dev.sayed.uns.repository.WallpaperRepository
import dev.sayed.uns.data.repository.ReminderSettingsRepositoryImpl
import dev.sayed.uns.repository.ReminderSettingsRepository
import dev.sayed.uns.data.repository.ListeningStatsRepositoryImpl
import dev.sayed.uns.repository.ListeningStatsRepository
import dev.sayed.uns.data.repository.SubscriptionRepositoryImpl
import dev.sayed.uns.repository.SubscriptionRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::AlbumRepositoryImpl) { bind<AlbumRepository>() }
    singleOf(::TrackRepositoryImpl) { bind<TrackRepository>() }
    singleOf(::ReciterRepositoryImpl) { bind<ReciterRepository>() }
    singleOf(::PlaylistRepositoryImpl) { bind<PlaylistRepository>() }
    singleOf(::SearchHistoryRepositoryImpl) { bind<SearchHistoryRepository>() }
    singleOf(::FavoriteRepositoryImpl) { bind<FavoriteRepository>() }
    singleOf(::HistoryRepositoryImpl) { bind<HistoryRepository>() }
    singleOf(::SettingsRepositoryImpl) { bind<SettingsRepository>() }
    singleOf(::UserRepositoryImpl) { bind<UserRepository>() }
    singleOf(::NotificationRepositoryImpl) { bind<NotificationRepository>() }
    singleOf(::WallpaperRepositoryImpl) { bind<WallpaperRepository>() }
    singleOf(::ReminderSettingsRepositoryImpl) { bind<ReminderSettingsRepository>() }
    singleOf(::ListeningStatsRepositoryImpl) { bind<ListeningStatsRepository>() }
    singleOf(::SubscriptionRepositoryImpl) { bind<SubscriptionRepository>() }
}
