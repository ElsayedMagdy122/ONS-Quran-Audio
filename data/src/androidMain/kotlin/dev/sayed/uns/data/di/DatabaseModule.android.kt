package dev.sayed.uns.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.sayed.uns.data.local.DatabaseFactory
import dev.sayed.uns.data.local.UnsDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

actual val databaseModule: Module = module {
    single<UnsDatabase> {
        DatabaseFactory(get()).create()
            .setDriver(BundledSQLiteDriver())
            .build()
    }
}
