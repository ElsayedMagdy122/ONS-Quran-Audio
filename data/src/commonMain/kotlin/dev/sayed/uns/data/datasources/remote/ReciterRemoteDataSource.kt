package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ReciterRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchTrendingReciters(page: Int, pageSize: Int): List<ReciterDto> {
        val offset = (page - 1) * pageSize
        return safeCall {
            val result = supabaseClient.postgrest.rpc("get_trending_reciters", buildJsonObject {
                put("p_limit", pageSize)
                put("p_offset", offset)
            }).decodeList<ReciterDto>()
            println("UNS_DEBUG: fetchTrendingReciters count: ${result.size}")
            result
        }
    }

    suspend fun fetchMujawwadReciters(page: Int, pageSize: Int): List<ReciterDto> {
        val offset = (page - 1) * pageSize
        return safeCall {
            try {
                val result = supabaseClient.postgrest.rpc("get_mujawwad_reciters", buildJsonObject {
                    put("p_limit", pageSize)
                    put("p_offset", offset)
                }).decodeList<ReciterDto>()
                println("UNS_DEBUG: fetchMujawwadReciters via RPC count: ${result.size}")
                result
            } catch (e: Exception) {
                println("UNS_DEBUG: fetchMujawwadReciters RPC failed, trying direct select: ${e.message}")
                val result = supabaseClient.postgrest.from("reciters")
                    .select(columns = Columns.ALL) {
                        range(offset.toLong(), (offset + pageSize - 1).toLong())
                    }
                    .decodeList<ReciterDto>()
                println("UNS_DEBUG: fetchMujawwadReciters direct count: ${result.size}")
                result
            }
        }
    }

    suspend fun searchReciters(query: String, page: Int, pageSize: Int): List<ReciterDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val result = supabaseClient.postgrest.from("reciters")
                .select(columns = Columns.ALL) {
                    filter {
                        or {
                            ilike("name_arabic", "%$query%")
                            ilike("name_english", "%$query%")
                        }
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<ReciterDto>()
            println("UNS_DEBUG: searchReciters count: ${result.size}")
            result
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

    suspend fun recordReciterView(reciterId: String) {
        safeCall {
            val userId = try {
                supabaseClient.auth.currentUserOrNull()?.id
            } catch (_: Exception) {
                null
            }
            val jsonObject = buildJsonObject {
                put("reciter_id", JsonPrimitive(reciterId))
                if (userId != null) {
                    put("user_id", JsonPrimitive(userId))
                }
            }
            supabaseClient.postgrest.from("reciter_views").insert(jsonObject)
        }
    }
}
