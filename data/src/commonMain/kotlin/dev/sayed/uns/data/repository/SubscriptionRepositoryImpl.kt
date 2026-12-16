package dev.sayed.uns.data.repository

import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.repository.SubscriptionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SubscriptionRepositoryImpl(
    private val preferencesManager: PreferencesManager,
    private val billingService: BillingService,
    private val userRemoteDataSource: UserRemoteDataSource
) : SubscriptionRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val isSubscribed: StateFlow<Boolean> = preferencesManager.isSubscribedFlow

    init {
        scope.launch {
            try {
                isUserSubscribed()
            } catch (_: Exception) {}
        }
        scope.launch {
            billingService.events.collect { event ->
                if (event == BillingEvent.Success) {
                    setSubscribed(true)
                }
            }
        }
    }

    override suspend fun isUserSubscribed(): Boolean {
        // Check remote user status first if available
        try {
            val user = userRemoteDataSource.getCurrentUser()
            if (user != null) {
                val currentTime = getCurrentTimeMillis()
                val expiry = user.subscriptionExpiry

                if (user.isSubscribed) {
                    if (expiry != null && expiry > 0L && currentTime > expiry) {
                        // Subscription expired! Auto-revoke
                        setSubscribed(false)
                        return false
                    } else {
                        preferencesManager.setSubscribed(true)
                        return true
                    }
                } else {
                    preferencesManager.setSubscribed(false)
                }
            }
        } catch (_: Exception) {}

        // Also verify with BillingService if connected
        try {
            val activeBillingSub = billingService.checkActiveSubscriptions()
            if (activeBillingSub) {
                setSubscribed(true)
                return true
            }
        } catch (_: Exception) {}

        return preferencesManager.isSubscribedFlow.first()
    }

    override suspend fun setSubscribed(isSubscribed: Boolean) {
        preferencesManager.setSubscribed(isSubscribed)
        try {
            val cachedUser = preferencesManager.getCachedUser()
            if (cachedUser != null) {
                userRemoteDataSource.updateSubscriptionStatus(cachedUser.id, isSubscribed)
            }
        } catch (_: Exception) {}
    }

    override suspend fun subscribe(activity: Any) {
        billingService.subscribe(activity, "uns_monthly_sub")
    }

    override suspend fun restorePurchases() {
        val hasActiveSub = billingService.checkActiveSubscriptions()
        setSubscribed(hasActiveSub)
    }
}
