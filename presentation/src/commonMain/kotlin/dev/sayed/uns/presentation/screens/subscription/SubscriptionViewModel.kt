package dev.sayed.uns.presentation.screens.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.billing.RestoreResult
import dev.sayed.uns.repository.SubscriptionRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val billingService: BillingService,
    private val userRepository: UserRepository
) : ViewModel() {

    val isSubscribed: StateFlow<Boolean> = subscriptionRepository.isSubscribed
    val subscriptionExpiry: StateFlow<Long?> = subscriptionRepository.subscriptionExpiry
    val subscriptionProducts: StateFlow<List<DonationProduct>> = billingService.subscriptionProducts
    val isBillingConnected: StateFlow<Boolean> = billingService.isBillingConnected
    val isPlatformSupported: Boolean = billingService.isPlatformSupported
    val events: SharedFlow<BillingEvent> = billingService.subscriptionEvents

    private val _restoreResult = MutableSharedFlow<RestoreResult>(extraBufferCapacity = 2)
    val restoreResult: SharedFlow<RestoreResult> = _restoreResult.asSharedFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    private val _isRestoring = MutableStateFlow(false)
    val isRestoring: StateFlow<Boolean> = _isRestoring.asStateFlow()

    init {
        observeSubscriptionEvents()
        checkUserLoggedIn()
        refresh()
    }

    private fun observeSubscriptionEvents() {
        viewModelScope.launch {
            billingService.subscriptionEvents.collect {
                _isPurchasing.value = false
            }
        }
    }

    fun checkUserLoggedIn() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            _isUserLoggedIn.value = (user != null && !user.isBanned)
            if (user != null && !user.isBanned) {
                try {
                    subscriptionRepository.isUserSubscribed()
                } catch (_: Exception) {}
            }
        }
    }

    fun subscribe(activity: Any) {
        if (!isPlatformSupported || _isPurchasing.value || isSubscribed.value) return
        _isPurchasing.value = true
        viewModelScope.launch {
            try {
                subscriptionRepository.subscribe(activity)
            } catch (_: Exception) {
                _isPurchasing.value = false
            }
        }
    }

    fun restorePurchases() {
        if (!isPlatformSupported || _isRestoring.value) return
        _isRestoring.value = true
        viewModelScope.launch {
            try {
                val result = subscriptionRepository.restorePurchases()
                _restoreResult.emit(result)
            } catch (_: Exception) {
                _restoreResult.emit(RestoreResult.Error)
            } finally {
                _isRestoring.value = false
            }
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
