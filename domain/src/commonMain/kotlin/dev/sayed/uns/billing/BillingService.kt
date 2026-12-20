package dev.sayed.uns.billing

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface BillingService {
    val products: StateFlow<List<DonationProduct>>
    val subscriptionProducts: StateFlow<List<DonationProduct>>
    val donationEvents: SharedFlow<BillingEvent>
    val subscriptionEvents: SharedFlow<BillingEvent>
    val isBillingConnected: StateFlow<Boolean>
    val isPlatformSupported: Boolean

    fun refresh()
    fun donate(activity: Any, productId: String, quantity: Int = 1)
    fun subscribe(activity: Any, productId: String, accountId: String? = null)
    suspend fun checkActiveSubscriptions(): SubscriptionCheckResult
}
