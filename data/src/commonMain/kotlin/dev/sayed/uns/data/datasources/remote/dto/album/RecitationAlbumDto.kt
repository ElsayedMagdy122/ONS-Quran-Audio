package dev.sayed.uns.data.datasources.remote.dto.album

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.remote.dto.track.RiwayaDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecitationAlbumDto(
    @SerialName("id") val id: String,
    @SerialName("reciterId") val reciterId: String,
    @SerialName("riwayaId") val riwayaId: String,
    @SerialName("riwayas") val riwaya: RiwayaDto? = null,
    @SerialName("reciters") val reciter: ReciterDto? = null,
    @SerialName("titleArabic") val titleArabic: String,
    @SerialName("titleEnglish") val titleEnglish: String,
    @SerialName("type") val type: String,
    @SerialName("coverImageUrl") val coverImageUrl: String,
    @SerialName("surahsCount") val surahsCount: Int,
    @SerialName("playCount") val playCount: Long = 0,
    @SerialName("serverApiId") val serverApiId: String? = null
)