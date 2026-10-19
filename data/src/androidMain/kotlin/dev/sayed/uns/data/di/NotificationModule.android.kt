package dev.sayed.uns.data.di

import dev.sayed.uns.data.notification.AlarmScheduler
import org.koin.core.module.Module
import org.koin.dsl.module

actual val notificationModule: Module = module {
    single { AlarmScheduler(get()) }
}
