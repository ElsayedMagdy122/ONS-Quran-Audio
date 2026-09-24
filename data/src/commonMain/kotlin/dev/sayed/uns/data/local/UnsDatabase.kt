package dev.sayed.uns.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import dev.sayed.uns.data.local.dao.FavoriteTrackDao
import dev.sayed.uns.data.local.dao.LastPlayedTrackDao
import dev.sayed.uns.data.local.dao.SearchHistoryDao
import dev.sayed.uns.data.local.entity.FavoriteTrackEntity
import dev.sayed.uns.data.local.entity.LastPlayedTrackEntity
import dev.sayed.uns.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        LastPlayedTrackEntity::class,
        FavoriteTrackEntity::class
    ],
    version = 3
)
@ConstructedBy(UnsDatabaseConstructor::class)
abstract class UnsDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun lastPlayedTrackDao(): LastPlayedTrackDao
    abstract fun favoriteTrackDao(): FavoriteTrackDao
}

@Suppress("KotlinNoActualForExpect")
expect object UnsDatabaseConstructor : RoomDatabaseConstructor<UnsDatabase> {
    override fun initialize(): UnsDatabase
}
