package dev.sayed.uns.presentation.screens.album_detail.model

import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason

sealed interface AlbumDetailUiEffect {
    data object NavigateBack : AlbumDetailUiEffect
    data class ShowMessage(val message: String) : AlbumDetailUiEffect
    data class OpenSubscriptionPaywall(val reason: SubscriptionPaywallReason) : AlbumDetailUiEffect
}
