package dev.sayed.uns.billing

sealed interface BillingEvent {
    data object Success : BillingEvent
    data object ProcessingError : BillingEvent
    data object Pending : BillingEvent
    data object GeneralError : BillingEvent
}