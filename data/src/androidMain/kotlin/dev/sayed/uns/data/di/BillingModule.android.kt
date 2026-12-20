package dev.sayed.uns.data.di

import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.data.billing.BillingManager
import org.koin.core.module.Module
import org.koin.dsl.module

actual val billingModule: Module = module {
    single<BillingService> { BillingManager(get()) }
}
