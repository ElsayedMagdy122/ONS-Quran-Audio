package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.reciter.ReciterDto
import dev.sayed.uns.data.dto.track.RiwayaDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

class ReciterRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchReciters(page: Int, pageSize: Int): List<ReciterDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("reciters")
                .select(columns = Columns.ALL) {
                    range(from.toLong(), to.toLong())
                }
                .decodeList<ReciterDto>()
        }
    }

    suspend fun fetchRiwayas(page: Int, pageSize: Int): List<RiwayaDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("riwayas")
                .select(columns = Columns.ALL) {
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RiwayaDto>()
        }
    }
}
