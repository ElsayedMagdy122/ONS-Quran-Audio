package dev.sayed.uns.repository

import dev.sayed.uns.entity.SurahTrack
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getFavoriteTracks(): Flow<List<SurahTrack>>
    fun isFavorite(trackId: String, albumId: String = ""): Flow<Boolean>
    suspend fun addToFavorites(track: SurahTrack)
    suspend fun removeFromFavorites(trackId: String, albumId: String = "")
    suspend fun getFavoriteTracksPage(page: Int, pageSize: Int): List<SurahTrack>
}
