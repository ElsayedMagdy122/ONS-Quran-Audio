package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_playlist_tracks")
data class CustomPlaylistTrackEntity(
    @PrimaryKey
    val id: String,
    val playlistId: String,
    val trackId: String,
    val title: String,
    val subtitle: String,
    val albumId: String,
    val surahNumber: Int,
    val audioUrl: String,
    val durationMs: Long,
    val coverImageUrl: String?,
    val addedAt: Long
)
