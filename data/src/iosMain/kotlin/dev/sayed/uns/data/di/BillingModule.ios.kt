package dev.sayed.uns.data.di

import dev.sayed.uns.data.billing.IosBillingService
import dev.sayed.uns.billing.BillingService
import org.koin.core.module.Module
import org.koin.dsl.module

actual val billingModule: Module = module {
    single<BillingService> { IosBillingService() }
}
