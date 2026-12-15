package dev.sayed.uns.repository

import kotlinx.coroutines.flow.StateFlow

interface SubscriptionRepository {
    val isSubscribed: StateFlow<Boolean>

    suspend fun isUserSubscribed(): Boolean
    suspend fun setSubscribed(isSubscribed: Boolean)
    suspend fun subscribe(activity: Any)
    suspend fun restorePurchases()
}
