package dev.sayed.uns.data.billing

import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.billing.SubscriptionCheckResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class IosBillingService : BillingService {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val products: StateFlow<List<DonationProduct>> = MutableStateFlow(emptyList())
    override val subscriptionProducts: StateFlow<List<DonationProduct>> = MutableStateFlow(emptyList())

    private val _donationEvents = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 2)
    override val donationEvents: SharedFlow<BillingEvent> = _donationEvents.asSharedFlow()

    private val _subscriptionEvents = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 2)
    override val subscriptionEvents: SharedFlow<BillingEvent> = _subscriptionEvents.asSharedFlow()

    override val isBillingConnected: StateFlow<Boolean> = MutableStateFlow(false)
    override val isPlatformSupported: Boolean = false

    override fun refresh() {}

    override fun donate(activity: Any, productId: String, quantity: Int) {
        scope.launch { _donationEvents.emit(BillingEvent.NotSupported) }
    }

    override fun subscribe(activity: Any, productId: String, accountId: String?) {
        scope.launch { _subscriptionEvents.emit(BillingEvent.NotSupported) }
    }

    override suspend fun checkActiveSubscriptions(): SubscriptionCheckResult {
        return SubscriptionCheckResult.Error
    }
}
