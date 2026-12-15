package dev.sayed.uns.presentation.screens.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.repository.SubscriptionRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val billingService: BillingService,
    private val userRepository: UserRepository
) : ViewModel() {

    val isSubscribed: StateFlow<Boolean> = subscriptionRepository.isSubscribed
    val subscriptionProducts: StateFlow<List<DonationProduct>> = billingService.subscriptionProducts
    val isBillingConnected: StateFlow<Boolean> = billingService.isBillingConnected
    val events: SharedFlow<BillingEvent> = billingService.events

    val isUserLoggedIn = MutableStateFlow(false)

    init {
        checkUserLoggedIn()
        refresh()
    }

    fun checkUserLoggedIn() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            isUserLoggedIn.value = (user != null && !user.isBanned)
            if (user != null) {
                try {
                    subscriptionRepository.isUserSubscribed()
                } catch (_: Exception) {}
            }
        }
    }

    fun subscribe(activity: Any) {
        viewModelScope.launch {
            subscriptionRepository.subscribe(activity)
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            subscriptionRepository.restorePurchases()
        }
    }

    fun toggleTestSubscription() {
        viewModelScope.launch {
            val current = isSubscribed.value
            subscriptionRepository.setSubscribed(!current)
        }
    }

    fun refresh() {
        billingService.refresh()
        viewModelScope.launch {
            try {
                subscriptionRepository.isUserSubscribed()
            } catch (_: Exception) {}
        }
    }
}
