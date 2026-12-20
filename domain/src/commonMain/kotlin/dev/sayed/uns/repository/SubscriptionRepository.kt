package dev.sayed.uns.repository

import dev.sayed.uns.billing.RestoreResult
import kotlinx.coroutines.flow.StateFlow

interface SubscriptionRepository {
    val isSubscribed: StateFlow<Boolean>
    val subscriptionExpiry: StateFlow<Long?>

    suspend fun isUserSubscribed(): Boolean
    suspend fun subscribe(activity: Any)
    suspend fun restorePurchases(): RestoreResult
}
