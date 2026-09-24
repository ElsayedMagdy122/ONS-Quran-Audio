package dev.sayed.uns.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.sayed.uns.data.local.entity.FavoriteTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteTrackDao {
    @Query("SELECT * FROM favorite_tracks ORDER BY timestamp DESC")
    fun getFavoriteTracksPagingSource(): PagingSource<Int, FavoriteTrackEntity>

    @Query("SELECT * FROM favorite_tracks ORDER BY timestamp DESC")
    fun getFavoriteTracks(): Flow<List<FavoriteTrackEntity>>

    @Query("SELECT * FROM favorite_tracks ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getFavoriteTracksPage(limit: Int, offset: Int): List<FavoriteTrackEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_tracks WHERE trackId = :trackId AND albumId = :albumId)")
    fun isFavorite(trackId: String, albumId: String): Flow<Boolean>

    @Upsert
    suspend fun upsertFavoriteTrack(track: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE trackId = :trackId AND albumId = :albumId")
    suspend fun deleteFavoriteTrack(trackId: String, albumId: String)
}
