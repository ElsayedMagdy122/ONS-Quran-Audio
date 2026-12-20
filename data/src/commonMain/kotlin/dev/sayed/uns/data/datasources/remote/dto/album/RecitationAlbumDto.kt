package dev.sayed.uns.data.datasources.remote.dto.album

import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.remote.dto.track.RiwayaDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecitationAlbumDto(
    @SerialName("id") val id: String,
    @SerialName("reciter_id") val reciterId: String,
    @SerialName("riwaya_id") val riwayaId: String?,
    @SerialName("riwayas") val riwaya: RiwayaDto? = null,
    @SerialName("reciters") val reciter: ReciterDto? = null,
    @SerialName("title_arabic") val titleArabic: String,
    @SerialName("title_english") val titleEnglish: String? = null,
    @SerialName("type") val type: String,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("surahs_count") val surahsCount: Int = 0,
    @SerialName("play_count") val playCount: Long = 0,
    @SerialName("external_id") val externalId: String? = null
)
