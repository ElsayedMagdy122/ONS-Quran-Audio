package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listening_sessions")
data class ListeningSessionDbEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val surahName: String,
    val reciterId: String,
    val reciterName: String,
    val reciterImageUrl: String,
    val durationSeconds: Int,
    val timestamp: Long,
    val hourOfDay: Int,
    val dayOfWeek: Int
)
