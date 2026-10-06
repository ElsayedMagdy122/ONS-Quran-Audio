package dev.sayed.uns.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.sayed.uns.data.datasources.local.DatabaseFactory
import dev.sayed.uns.data.datasources.local.DataStoreFactory
import dev.sayed.uns.data.datasources.local.UnsDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

actual val databaseModule: Module = module {
    includes(databaseDaosModule)
    single<UnsDatabase> {
        DatabaseFactory().create()
            .setDriver(BundledSQLiteDriver())
            .build()
    }
    single { DataStoreFactory().create() }
}
