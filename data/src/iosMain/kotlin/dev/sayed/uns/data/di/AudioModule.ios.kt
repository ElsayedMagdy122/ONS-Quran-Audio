package dev.sayed.uns.data.di

import dev.sayed.uns.data.player.IosAudioPlayer
import dev.sayed.uns.player.AudioPlayer
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val audioModule: Module = module {
    singleOf(::IosAudioPlayer) { bind<AudioPlayer>() }
}
