package dev.sayed.uns.data.repository

import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.RestoreResult
import dev.sayed.uns.billing.SubscriptionCheckResult
import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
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
    private val userRemoteDataSource: UserRemoteDataSource,
    private val catalogCacheDao: CatalogCacheDao
) : SubscriptionRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val isSubscribed: StateFlow<Boolean> = preferencesManager.isSubscribedFlow
    override val subscriptionExpiry: StateFlow<Long?> = preferencesManager.subscriptionExpiryFlow

    init {
        scope.launch {
            try {
                isUserSubscribed()
            } catch (_: Exception) {}
        }
        scope.launch {
            // Observe ONLY subscription events so one-time donations can never grant Premium
            billingService.subscriptionEvents.collect { event ->
                if (event is BillingEvent.Success) {
                    verifyAndApplyPurchase(
                        productId = event.productId ?: PRIMARY_SUBSCRIPTION_PRODUCT_ID,
                        purchaseToken = event.purchaseToken
                    )
                }
            }
        }
    }

    override suspend fun isUserSubscribed(): Boolean {
        val billingResult = if (billingService.isPlatformSupported) {
            try {
                billingService.checkActiveSubscriptions()
            } catch (_: Exception) {
                SubscriptionCheckResult.Error
            }
        } else {
            SubscriptionCheckResult.Error
        }

        // If Play Billing confirms an active subscription, verify token on backend and keep local state active
        if (billingResult is SubscriptionCheckResult.Active) {
            return verifyAndApplyPurchase(
                productId = billingResult.productId ?: PRIMARY_SUBSCRIPTION_PRODUCT_ID,
                purchaseToken = billingResult.purchaseToken
            )
        }

        // Check remote user profile status (does not swallow network errors)
        val remoteCheck = try {
            val user = userRemoteDataSource.getCurrentUser()
            RemoteCheckResult.Success(user)
        } catch (_: Exception) {
            RemoteCheckResult.Error
        }

        if (remoteCheck is RemoteCheckResult.Success && remoteCheck.user != null) {
            val user = remoteCheck.user
            val currentTime = getCurrentTimeMillis()
            val expiry = user.subscriptionExpiry

            if (user.isSubscribed) {
                if (expiry != null && expiry > 0L && currentTime > expiry) {
                    applyLocalSubscriptionState(isSubscribed = false, expiryMs = null)
                    return false
                }
                applyLocalSubscriptionState(isSubscribed = true, expiryMs = expiry)
                return true
            }

            // Remote says not subscribed: only revoke if billing is confirmed inactive
            // (or billing is unsupported on this platform) to prevent flip-flopping on outages
            val canSafelyRevoke = billingResult == SubscriptionCheckResult.Inactive ||
                !billingService.isPlatformSupported
            if (canSafelyRevoke) {
                applyLocalSubscriptionState(isSubscribed = false, expiryMs = null)
                return false
            }
        }

        val currentLocalSub = preferencesManager.isSubscribedFlow.first()
        if (!currentLocalSub) {
            clearCatalogCacheSafely()
        }
        return currentLocalSub
    }

    override suspend fun subscribe(activity: Any) {
        val accountId = preferencesManager.getCachedUser()?.id
        billingService.subscribe(activity, PRIMARY_SUBSCRIPTION_PRODUCT_ID, accountId)
    }

    override suspend fun restorePurchases(): RestoreResult {
        if (!billingService.isPlatformSupported) {
            return RestoreResult.NotSupported
        }
        return when (val check = billingService.checkActiveSubscriptions()) {
            is SubscriptionCheckResult.Active -> {
                val active = verifyAndApplyPurchase(
                    productId = check.productId ?: PRIMARY_SUBSCRIPTION_PRODUCT_ID,
                    purchaseToken = check.purchaseToken
                )
                if (active) RestoreResult.Restored else RestoreResult.NoActiveSubscription
            }
            SubscriptionCheckResult.Inactive -> {
                // Only revoke if remote also does not grant an active non-expired subscription
                val remoteActive = try {
                    val user = userRemoteDataSource.getCurrentUser()
                    val expiry = user?.subscriptionExpiry
                    user != null && user.isSubscribed && (expiry == null || expiry <= 0L || getCurrentTimeMillis() <= expiry)
                } catch (_: Exception) {
                    false
                }
                if (remoteActive) {
                    applyLocalSubscriptionState(isSubscribed = true, expiryMs = null)
                    RestoreResult.Restored
                } else {
                    applyLocalSubscriptionState(isSubscribed = false, expiryMs = null)
                    RestoreResult.NoActiveSubscription
                }
            }
            SubscriptionCheckResult.Error -> RestoreResult.Error
        }
    }

    private suspend fun verifyAndApplyPurchase(
        productId: String,
        purchaseToken: String?
    ): Boolean {
        if (!purchaseToken.isNullOrBlank()) {
            val verified = try {
                userRemoteDataSource.verifySubscription(
                    purchaseToken = purchaseToken,
                    productId = productId,
                    platform = "android"
                )
            } catch (e: Exception) {
                println("UNS_DEBUG: Server subscription verification deferred: ${e.message}")
                null
            }

            if (verified != null) {
                applyLocalSubscriptionState(
                    isSubscribed = verified.isSubscribed,
                    expiryMs = verified.subscriptionExpiry
                )
                return verified.isSubscribed
            }
        }

        // If backend verification is temporarily unreachable, preserve Play-confirmed entitlement locally
        applyLocalSubscriptionState(isSubscribed = true, expiryMs = null)
        return true
    }

    private suspend fun applyLocalSubscriptionState(
        isSubscribed: Boolean,
        expiryMs: Long?
    ) {
        preferencesManager.setSubscribed(isSubscribed)
        if (!isSubscribed) {
            preferencesManager.setSubscriptionExpiry(null)
            clearCatalogCacheSafely()
        } else if (expiryMs != null && expiryMs > 0L) {
            preferencesManager.setSubscriptionExpiry(expiryMs)
        }
    }

    private suspend fun clearCatalogCacheSafely() {
        try {
            catalogCacheDao.clearAllCatalogCache()
        } catch (e: Exception) {
            println("UNS_DEBUG: Failed to clear catalog cache on subscription revoke: ${e.message}")
        }
    }

    private sealed interface RemoteCheckResult {
        data class Success(val user: dev.sayed.uns.entity.User?) : RemoteCheckResult
        data object Error : RemoteCheckResult
    }

    private companion object {
        const val PRIMARY_SUBSCRIPTION_PRODUCT_ID = "uns_monthly_sub"
    }
}
