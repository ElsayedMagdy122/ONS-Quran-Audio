package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_playlists")
data class CustomPlaylistEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val itemCount: Int,
    val timestamp: Long
)
