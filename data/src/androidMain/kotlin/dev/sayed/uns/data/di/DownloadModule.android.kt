package dev.sayed.uns.data.di

import dev.sayed.uns.data.repository.DownloadRepositoryImpl
import dev.sayed.uns.repository.DownloadRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual val downloadModule: Module = module {
    single<DownloadRepository> {
        DownloadRepositoryImpl(
            context = get(),
            downloadedTrackDao = get(),
            preferencesManager = get()
        )
    }
}
