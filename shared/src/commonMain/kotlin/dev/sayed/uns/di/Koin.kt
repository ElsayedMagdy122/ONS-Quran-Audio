package dev.sayed.uns.di

import dev.sayed.uns.data.di.audioModule
import dev.sayed.uns.data.di.billingModule
import dev.sayed.uns.data.di.databaseModule
import dev.sayed.uns.data.di.downloadModule
import dev.sayed.uns.data.di.networkModule
import dev.sayed.uns.data.di.notificationModule
import dev.sayed.uns.data.di.remoteDataSourceModule
import dev.sayed.uns.data.di.repositoryModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(
            databaseModule,
            networkModule,
            remoteDataSourceModule,
            repositoryModule,
            downloadModule,
            audioModule,
            billingModule,
            notificationModule,
            dev.sayed.uns.presentation.di.presentationModule
        )
    }

// For iOS
fun initKoin() = initKoin {}
