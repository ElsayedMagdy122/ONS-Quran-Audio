package dev.sayed.uns.repository

import dev.sayed.uns.entity.RecitationAlbum
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {
    fun getRecommendedAlbums(page: Int = 1, pageSize: Int = 20): Flow<List<RecitationAlbum>>
    fun getAlbumsByType(type: String, limit: Int = 20): Flow<List<RecitationAlbum>>
    fun getMurattalAlbums(limit: Int = 20): Flow<List<RecitationAlbum>>
    fun getMujawwadAlbums(limit: Int = 20): Flow<List<RecitationAlbum>>
    fun searchAlbums(query: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>>
    fun getAlbumsByReciter(reciterId: String, page: Int = 1, pageSize: Int = 20): Flow<List<RecitationAlbum>>
    fun getAlbumDetails(albumId: String): Flow<RecitationAlbum?>
}
