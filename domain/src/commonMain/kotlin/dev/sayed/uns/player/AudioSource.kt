package dev.sayed.uns.player

import dev.sayed.uns.entity.VerseTiming
import kotlinx.serialization.Serializable

@Serializable
data class AudioMetadata(
    val id: String? = null,
    val title: String,
    val artist: String,
    val albumId: String? = null,
    val albumName: String? = null,
    val imageUrl: String? = null,
    val reciterId: String? = null,
    val surahId: Int? = null,
    val verseTimings: List<VerseTiming> = emptyList()
)

@Serializable
sealed interface AudioSource {
    val metadata: AudioMetadata

    @Serializable
    data class RemoteUrl(
        val url: String,
        override val metadata: AudioMetadata
    ) : AudioSource

    @Serializable
    data class LocalFile(
        val path: String,
        override val metadata: AudioMetadata
    ) : AudioSource

    @Serializable
    data class LocalResource(
        val name: String,
        override val metadata: AudioMetadata
    ) : AudioSource
}
