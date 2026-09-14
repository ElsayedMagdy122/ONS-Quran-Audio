package dev.sayed.uns.data.di

import dev.sayed.uns.data.player.AndroidAudioPlayer
import dev.sayed.uns.player.AudioPlayer
import org.koin.dsl.module
import org.koin.core.module.Module

actual val playerModule: Module = module {
    single<AudioPlayer> { AndroidAudioPlayer(get()) }
}
