package dev.sayed.uns.data.di

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import dev.sayed.uns.data.player.AndroidAudioPlayer
import dev.sayed.uns.player.AudioPlayer
import org.koin.dsl.module
import org.koin.core.module.Module

actual val audioModule: Module = module {
    single {
        ExoPlayer.Builder(get())
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
    }
    single<AudioPlayer> { AndroidAudioPlayer(get(), get()) }
}
