package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ReciterRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchTrendingReciters(page: Int, pageSize: Int): List<ReciterDto> {
        val offset = (page - 1) * pageSize
        return safeCall {
            supabaseClient.postgrest.rpc("get_trending_reciters", buildJsonObject {
                put("p_limit", pageSize)
                put("p_offset", offset)
            }).decodeList<ReciterDto>()
        }
    }

    suspend fun searchReciters(query: String, page: Int, pageSize: Int): List<ReciterDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("reciters")
                .select(columns = Columns.ALL) {
                    filter {
                        or {
                            ilike("nameArabic", "%$query%")
                            ilike("nameEnglish", "%$query%")
                        }
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<ReciterDto>()
        }
    }

    suspend fun fetchReciterById(reciterId: String): ReciterDto? {
        return safeCall {
            supabaseClient.postgrest.from("reciters")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("id", reciterId)
                    }
                }
                .decodeSingleOrNull<ReciterDto>()
        }
    }
}
