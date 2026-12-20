package dev.sayed.uns.data.di

import dev.sayed.uns.data.datasources.local.DatabaseFactory
import dev.sayed.uns.data.datasources.local.DataStoreFactory
import dev.sayed.uns.data.datasources.local.UnsDatabase
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

actual val databaseModule: Module = module {
    includes(databaseDaosModule)
    single<UnsDatabase> {
        DatabaseFactory().create()
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single { DataStoreFactory().create() }
}
