package dev.sayed.uns.presentation.donation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.billing.DonationPromptAction
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DonationViewModel(
    private val billingService: BillingService,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val products: StateFlow<List<DonationProduct>> = billingService.products
    val events: SharedFlow<BillingEvent> = billingService.donationEvents
    val isBillingConnected: StateFlow<Boolean> = billingService.isBillingConnected

    private val _isDonationBottomSheetOpen = MutableStateFlow(false)
    val isDonationBottomSheetOpen: StateFlow<Boolean> = _isDonationBottomSheetOpen.asStateFlow()

    init {
        observeBillingEvents()
        checkAndShowPromptIfNeeded()
    }

    private fun observeBillingEvents() {
        viewModelScope.launch {
            events.collectLatest { event ->
                if (event is BillingEvent.Success) {
                    onUserChoice(DonationPromptAction.DONATED)
                }
            }
        }
    }

    fun setDonationBottomSheetOpen(open: Boolean) {
        if (!open && _isDonationBottomSheetOpen.value) {
            onUserChoice(DonationPromptAction.DISMISSED)
        } else {
            _isDonationBottomSheetOpen.value = open
        }
    }

    fun onUserChoice(action: DonationPromptAction) {
        _isDonationBottomSheetOpen.value = false
        viewModelScope.launch {
            settingsRepository.onDonationPromptAction(action, getCurrentTimeMillis())
        }
    }

    fun refresh() {
        billingService.refresh()
    }

    fun donate(activity: Any, productId: String, quantity: Int = 1) {
        billingService.donate(activity, productId, quantity)
    }

    private fun checkAndShowPromptIfNeeded() {
        viewModelScope.launch {
            // Give user time to settle after launch (4 seconds) instead of popping immediately
            delay(4000)
            val currentTime = getCurrentTimeMillis()
            val shouldShow = settingsRepository.shouldShowDonationPrompt(currentTime)
            if (shouldShow) {
                _isDonationBottomSheetOpen.value = true
            }
        }
    }
}
