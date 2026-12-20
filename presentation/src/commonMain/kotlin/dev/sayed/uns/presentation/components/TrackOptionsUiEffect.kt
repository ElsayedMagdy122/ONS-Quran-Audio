package dev.sayed.uns.presentation.components

import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason

sealed interface TrackOptionsUiEffect {
    data class ShowSnackbar(val message: String) : TrackOptionsUiEffect
    data class OpenSubscriptionPaywall(val reason: SubscriptionPaywallReason) : TrackOptionsUiEffect
}
