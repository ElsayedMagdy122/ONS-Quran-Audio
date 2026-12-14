package dev.sayed.uns.data.datasources.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
import dev.sayed.uns.data.datasources.local.dao.CustomPlaylistDao
import dev.sayed.uns.data.datasources.local.dao.CustomPlaylistTrackDao
import dev.sayed.uns.data.datasources.local.dao.FavoriteTrackDao
import dev.sayed.uns.data.datasources.local.dao.HistoryDao
import dev.sayed.uns.data.datasources.local.dao.SearchHistoryDao
import dev.sayed.uns.data.datasources.local.dao.NotificationDao
import dev.sayed.uns.data.datasources.local.entity.AlbumCacheEntity
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistEntity
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistTrackEntity
import dev.sayed.uns.data.datasources.local.entity.FavoriteTrackEntity
import dev.sayed.uns.data.datasources.local.entity.HistoryEntity
import dev.sayed.uns.data.datasources.local.entity.PlaylistCacheEntity
import dev.sayed.uns.data.datasources.local.entity.ReciterCacheEntity
import dev.sayed.uns.data.datasources.local.dao.DownloadedTrackDao
import dev.sayed.uns.data.datasources.local.entity.DownloadedTrackEntity
import dev.sayed.uns.data.datasources.local.entity.NotificationDbEntity
import dev.sayed.uns.data.datasources.local.entity.SearchHistoryEntity

import dev.sayed.uns.data.datasources.local.dao.ReminderDao
import dev.sayed.uns.data.datasources.local.entity.ReminderDbEntity
import dev.sayed.uns.data.datasources.local.dao.ListeningStatsDao
import dev.sayed.uns.data.datasources.local.entity.ListeningSessionDbEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        FavoriteTrackEntity::class,
        HistoryEntity::class,
        CustomPlaylistEntity::class,
        CustomPlaylistTrackEntity::class,
        ReciterCacheEntity::class,
        AlbumCacheEntity::class,
        PlaylistCacheEntity::class,
        DownloadedTrackEntity::class,
        NotificationDbEntity::class,
        ReminderDbEntity::class,
        ListeningSessionDbEntity::class
    ],
    version = 9
)
@ConstructedBy(UnsDatabaseConstructor::class)
abstract class UnsDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun favoriteTrackDao(): FavoriteTrackDao
    abstract fun historyDao(): HistoryDao
    abstract fun customPlaylistDao(): CustomPlaylistDao
    abstract fun customPlaylistTrackDao(): CustomPlaylistTrackDao
    abstract fun catalogCacheDao(): CatalogCacheDao
    abstract fun downloadedTrackDao(): DownloadedTrackDao
    abstract fun notificationDao(): NotificationDao
    abstract fun reminderDao(): ReminderDao
    abstract fun listeningStatsDao(): ListeningStatsDao
}

@Suppress("KotlinNoActualForExpect")
expect object UnsDatabaseConstructor : RoomDatabaseConstructor<UnsDatabase> {
    override fun initialize(): UnsDatabase
}
