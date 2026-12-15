package dev.sayed.uns.data.billing

import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class IosBillingService : BillingService {
    override val products: StateFlow<List<DonationProduct>> = MutableStateFlow(emptyList())
    override val subscriptionProducts: StateFlow<List<DonationProduct>> = MutableStateFlow(emptyList())
    override val events: SharedFlow<BillingEvent> = MutableSharedFlow()
    override val isBillingConnected: StateFlow<Boolean> = MutableStateFlow(false)

    override fun refresh() {}
    override fun donate(activity: Any, productId: String, quantity: Int) {}
    override fun subscribe(activity: Any, productId: String) {}
    override suspend fun checkActiveSubscriptions(): Boolean = false
}
