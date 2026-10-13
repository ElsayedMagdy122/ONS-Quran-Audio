package dev.sayed.uns.presentation.donation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DonationViewModel(
    private val billingService: BillingService,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val products: StateFlow<List<DonationProduct>> = billingService.products
    val events: SharedFlow<BillingEvent> = billingService.events
    val isBillingConnected: StateFlow<Boolean> = billingService.isBillingConnected

    private val _isDonationBottomSheetOpen = MutableStateFlow(false)
    val isDonationBottomSheetOpen: StateFlow<Boolean> = _isDonationBottomSheetOpen.asStateFlow()

    init {
        checkAndShowPromptIfNeeded()
    }

    fun setDonationBottomSheetOpen(open: Boolean) {
        _isDonationBottomSheetOpen.value = open
    }

    fun refresh() {
        billingService.refresh()
    }

    fun donate(activity: Any, productId: String, quantity: Int = 1) {
        billingService.donate(activity, productId, quantity)
    }

    private fun checkAndShowPromptIfNeeded() {
        viewModelScope.launch {
            val lastTime = settingsRepository.lastDonationPromptTimeFlow.first()
            val currentTime = getCurrentTimeMillis()
            val threeDaysMillis = 3L * 24L * 60L * 60L * 1000L

            if (lastTime == 0L || (currentTime - lastTime) >= threeDaysMillis) {
                _isDonationBottomSheetOpen.value = true
                settingsRepository.setLastDonationPromptTime(currentTime)
            }
        }
    }
}
