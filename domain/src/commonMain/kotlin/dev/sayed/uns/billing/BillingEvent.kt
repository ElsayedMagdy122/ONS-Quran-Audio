package dev.sayed.uns.billing

sealed interface BillingEvent {
    data class Success(
        val productId: String? = null,
        val purchaseToken: String? = null
    ) : BillingEvent
    data object ProcessingError : BillingEvent
    data object Pending : BillingEvent
    data object UserCancelled : BillingEvent
    data object NotSupported : BillingEvent
    data object GeneralError : BillingEvent
}

sealed interface SubscriptionCheckResult {
    data class Active(
        val productId: String? = null,
        val purchaseToken: String? = null
    ) : SubscriptionCheckResult
    data object Inactive : SubscriptionCheckResult
    data object Error : SubscriptionCheckResult
}

sealed interface RestoreResult {
    data object Restored : RestoreResult
    data object NoActiveSubscription : RestoreResult
    data object NotSupported : RestoreResult
    data object Error : RestoreResult
}