package dev.sayed.uns.di

import dev.sayed.uns.data.di.playerModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(playerModule)
    }

// For iOS
fun initKoin() = initKoin {}
