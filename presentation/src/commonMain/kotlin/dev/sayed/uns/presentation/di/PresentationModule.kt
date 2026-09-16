package dev.sayed.uns.presentation.di

import dev.sayed.uns.presentation.player.PlayerViewModel
import dev.sayed.uns.presentation.lyrics.LyricsViewModel
import dev.sayed.uns.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::PlayerViewModel)
    viewModelOf(::LyricsViewModel)
    viewModelOf(::HomeViewModel)
}
