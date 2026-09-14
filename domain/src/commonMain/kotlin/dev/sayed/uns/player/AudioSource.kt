package dev.sayed.uns.player

import kotlinx.serialization.Serializable

@Serializable
data class AudioMetadata(
    val title: String,
    val artist: String,
    val imageUrl: String? = null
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
