package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.sayed.uns.data.datasources.local.entity.AlbumCacheEntity
import dev.sayed.uns.data.datasources.local.entity.PlaylistCacheEntity
import dev.sayed.uns.data.datasources.local.entity.ReciterCacheEntity

@Dao
interface CatalogCacheDao {
    @Query("SELECT * FROM reciter_cache ORDER BY name ASC")
    suspend fun getCachedReciters(): List<ReciterCacheEntity>

    @Query("SELECT * FROM reciter_cache WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchCachedReciters(query: String): List<ReciterCacheEntity>

    @Upsert
    suspend fun upsertReciters(reciters: List<ReciterCacheEntity>)

    @Query("SELECT * FROM album_cache ORDER BY playCount DESC")
    suspend fun getCachedAlbums(): List<AlbumCacheEntity>

    @Query("SELECT * FROM album_cache WHERE title LIKE '%' || :query || '%' ORDER BY playCount DESC")
    suspend fun searchCachedAlbums(query: String): List<AlbumCacheEntity>

    @Query("SELECT * FROM album_cache WHERE reciterId = :reciterId ORDER BY playCount DESC")
    suspend fun getCachedAlbumsByReciter(reciterId: String): List<AlbumCacheEntity>

    @Query("SELECT * FROM album_cache WHERE type LIKE '%' || :type || '%' ORDER BY playCount DESC")
    suspend fun getCachedAlbumsByType(type: String): List<AlbumCacheEntity>

    @Upsert
    suspend fun upsertAlbums(albums: List<AlbumCacheEntity>)

    @Query("SELECT * FROM playlist_cache WHERE isSystemCurated = 1")
    suspend fun getCachedSystemPlaylists(): List<PlaylistCacheEntity>

    @Upsert
    suspend fun upsertPlaylists(playlists: List<PlaylistCacheEntity>)

    @Query("DELETE FROM reciter_cache WHERE cachedAt < :threshold")
    suspend fun clearExpiredReciters(threshold: Long)

    @Query("DELETE FROM album_cache WHERE cachedAt < :threshold")
    suspend fun clearExpiredAlbums(threshold: Long)

    @Query("DELETE FROM playlist_cache WHERE cachedAt < :threshold")
    suspend fun clearExpiredPlaylists(threshold: Long)

    @Query("DELETE FROM reciter_cache")
    suspend fun clearRecitersCache()

    @Query("DELETE FROM album_cache")
    suspend fun clearAlbumsCache()

    @Query("DELETE FROM playlist_cache")
    suspend fun clearPlaylistsCache()

    @Transaction
    suspend fun clearAllCatalogCache() {
        clearRecitersCache()
        clearAlbumsCache()
        clearPlaylistsCache()
    }
}
