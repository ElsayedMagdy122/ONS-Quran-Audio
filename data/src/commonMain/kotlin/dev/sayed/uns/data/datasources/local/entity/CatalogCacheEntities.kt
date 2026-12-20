package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reciter_cache")
data class ReciterCacheEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val photoUrl: String,
    val bio: String?,
    val country: String?,
    val createdAt: Long = 0L,
    val cachedAt: Long
)

@Entity(tableName = "album_cache")
data class AlbumCacheEntity(
    @PrimaryKey
    val id: String,
    val reciterId: String,
    val riwayaId: String?,
    val title: String,
    val type: String,
    val coverImageUrl: String?,
    val surahsCount: Int,
    val playCount: Long,
    val externalId: String?,
    val reciterName: String,
    val reciterPhotoUrl: String,
    val cachedAt: Long
)

@Entity(tableName = "playlist_cache")
data class PlaylistCacheEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val coverImageUrl: String?,
    val ownerId: String?,
    val isSystemCurated: Boolean,
    val cachedAt: Long
)
