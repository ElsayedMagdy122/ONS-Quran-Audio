package dev.sayed.uns.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import dev.sayed.uns.data.local.dao.CatalogCacheDao
import dev.sayed.uns.data.local.dao.CustomPlaylistDao
import dev.sayed.uns.data.local.dao.CustomPlaylistTrackDao
import dev.sayed.uns.data.local.dao.FavoriteTrackDao
import dev.sayed.uns.data.local.dao.HistoryDao
import dev.sayed.uns.data.local.dao.SearchHistoryDao
import dev.sayed.uns.data.local.entity.AlbumCacheEntity
import dev.sayed.uns.data.local.entity.CustomPlaylistEntity
import dev.sayed.uns.data.local.entity.CustomPlaylistTrackEntity
import dev.sayed.uns.data.local.entity.FavoriteTrackEntity
import dev.sayed.uns.data.local.entity.HistoryEntity
import dev.sayed.uns.data.local.entity.PlaylistCacheEntity
import dev.sayed.uns.data.local.entity.ReciterCacheEntity
import dev.sayed.uns.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        FavoriteTrackEntity::class,
        HistoryEntity::class,
        CustomPlaylistEntity::class,
        CustomPlaylistTrackEntity::class,
        ReciterCacheEntity::class,
        AlbumCacheEntity::class,
        PlaylistCacheEntity::class
    ],
    version = 3
)
@ConstructedBy(UnsDatabaseConstructor::class)
abstract class UnsDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun favoriteTrackDao(): FavoriteTrackDao
    abstract fun historyDao(): HistoryDao
    abstract fun customPlaylistDao(): CustomPlaylistDao
    abstract fun customPlaylistTrackDao(): CustomPlaylistTrackDao
    abstract fun catalogCacheDao(): CatalogCacheDao
}

@Suppress("KotlinNoActualForExpect")
expect object UnsDatabaseConstructor : RoomDatabaseConstructor<UnsDatabase> {
    override fun initialize(): UnsDatabase
}
