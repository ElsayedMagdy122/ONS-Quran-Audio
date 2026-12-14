package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.datasources.remote.dto.track.VerseTimingDto
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.VerseTiming
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RecitationRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getVerseTimings(surahId: Int, albumId: String): List<VerseTiming> {
        return safeCall {
            val tracks = supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, verse_timings(*)")) {
                    filter {
                        eq("surah_number", surahId)
                        eq("album_id", albumId)
                    }
                }
                .decodeList<SurahTrackDto>()
            
            val trackDto = tracks.firstOrNull()
            val timingDtos = trackDto?.verseTimings ?: emptyList()

            timingDtos.map {
                VerseTiming(
                    verseNumber = it.verseNumber,
                    startTimeMs = it.startTimeMs,
                    endTimeMs = it.endTimeMs
                )
            }
        }
    }

    suspend fun fetchRecommendedAlbums(limit: Int): List<RecitationAlbumDto> {
        return safeCall {
            val result = supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    order("created_at", Order.DESCENDING)
                    limit(limit.toLong())
                }
                .decodeList<RecitationAlbumDto>()
            println("UNS_DEBUG: fetchRecommendedAlbums count: ${result.size}")
            result
        }
    }

    suspend fun fetchAlbumsByType(type: String, limit: Int): List<RecitationAlbumDto> {
        val enumType = when {
            type.contains("مجود") || type.contains("mujawwad") -> "mujawwad"
            type.contains("معلم") || type.contains("تعليم") || type.contains("teaching") -> "teaching"
            else -> "murattal"
        }
        return safeCall {
            try {
                val result = supabaseClient.postgrest.rpc("get_random_albums_by_type", buildJsonObject {
                    put("p_type", enumType)
                    put("p_limit", limit)
                }).decodeList<RecitationAlbumDto>()
                println("UNS_DEBUG: fetchAlbumsByType via RPC ($enumType) count: ${result.size}")
                result
            } catch (e: Exception) {
                println("UNS_DEBUG: fetchAlbumsByType RPC failed, trying direct select: ${e.message}")
                val result = supabaseClient.postgrest.from("albums")
                    .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                        filter {
                            eq("type", enumType)
                        }
                        order("created_at", Order.DESCENDING)
                        limit(limit.toLong())
                    }
                    .decodeList<RecitationAlbumDto>()
                println("UNS_DEBUG: fetchAlbumsByType via direct query ($enumType) count: ${result.size}")
                result
            }
        }
    }

    suspend fun fetchTracksByAlbum(albumId: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val result = supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, albums(*, reciters(*), riwayas(*)), surahs(name_arabic, name_english), verse_timings(*)")) {
                    filter {
                        eq("album_id", albumId)
                    }
                    order("surah_number", Order.ASCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
            println("UNS_DEBUG: fetchTracksByAlbum ($albumId) count: ${result.size}")
            result
        }
    }

    suspend fun searchAlbums(query: String, page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val result = supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        or {
                            ilike("title_arabic", "%$query%")
                            ilike("title_english", "%$query%")
                        }
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
            println("UNS_DEBUG: searchAlbums ($query) count: ${result.size}")
            result
        }
    }

    suspend fun searchTracks(query: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val result = supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, albums(*, reciters(*), riwayas(*)), surahs!inner(name_arabic, name_english), verse_timings(*)")) {
                    filter {
                        or {
                            ilike("surahs.name_arabic", "%$query%")
                            ilike("surahs.name_english", "%$query%")
                        }
                    }
                    order("surah_number", Order.ASCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
            println("UNS_DEBUG: searchTracks ($query) count: ${result.size}")
            result
        }
    }

    suspend fun fetchAlbumsByReciter(reciterId: String, page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val result = supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        eq("reciter_id", reciterId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
            println("UNS_DEBUG: fetchAlbumsByReciter ($reciterId) count: ${result.size}")
            result
        }
    }

    suspend fun fetchAlbumById(albumId: String): RecitationAlbumDto? {
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        eq("id", albumId)
                    }
                    }
                .decodeSingleOrNull<RecitationAlbumDto>()
        }
    }

}
