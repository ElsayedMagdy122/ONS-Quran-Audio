package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.dto.track.SurahTrackDto
import dev.sayed.uns.data.dto.track.VerseTimingDto
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.VerseTiming
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RecitationRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getVerseTimings(surahId: Int, albumId: String): List<VerseTiming> {
        return safeCall {
            val tracks = supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("surahNumber", surahId)
                        eq("albumId", albumId)
                    }
                }
                .decodeList<SurahTrackDto>()
            
            val trackId = tracks.firstOrNull()?.id ?: return@safeCall emptyList()

            val timingDtos = supabaseClient.postgrest.from("verse_timings")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("trackId", trackId)
                    }
                    order("verseNumber", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                }
                .decodeList<VerseTimingDto>()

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
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    order("play_count", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                    limit(limit.toLong())
                }
                .decodeList<RecitationAlbumDto>()
        }
    }

    suspend fun fetchAlbumsByType(type: String, limit: Int): List<RecitationAlbumDto> {
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        ilike("type", "%$type%")
                    }
                    order("play_count", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                    limit(limit.toLong())
                }
                .decodeList<RecitationAlbumDto>()
        }
    }

    suspend fun fetchTrendingTracks(page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, albums(*, reciters(*), riwayas(*))")) {
                    order("play_count", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
        }
    }

    suspend fun fetchTracksByAlbum(albumId: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, albums(*, reciters(*), riwayas(*))")) {
                    filter {
                        eq("albumId", albumId)
                    }
                    order("surahNumber", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
        }
    }

    suspend fun searchAlbums(query: String, page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        or {
                            ilike("titleArabic", "%$query%")
                            ilike("titleEnglish", "%$query%")
                        }
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
        }
    }

    suspend fun searchTracks(query: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.raw("*, albums(*, reciters(*), riwayas(*))")) {
                    filter {
                        or {
                            ilike("surahNameArabic", "%$query%")
                            ilike("surahNameEnglish", "%$query%")
                        }
                    }
                    order("surahNumber", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
        }
    }

    suspend fun fetchAlbumsByReciter(reciterId: String, page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*), reciters(*)")) {
                    filter {
                        eq("reciterId", reciterId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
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
