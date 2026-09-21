package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.reciter.ReciterDto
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
}
