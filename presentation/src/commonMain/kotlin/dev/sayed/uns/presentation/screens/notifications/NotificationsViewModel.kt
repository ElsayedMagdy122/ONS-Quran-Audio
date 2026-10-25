package dev.sayed.uns.presentation.screens.notifications

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.utils.getCurrentTimeMillis
import dev.sayed.uns.presentation.utils.calculateTargetTriggerTime
import dev.sayed.uns.entity.NotificationEntity
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiEffect
import dev.sayed.uns.presentation.screens.notifications.model.NotificationsUiState
import dev.sayed.uns.repository.NotificationRepository
import dev.sayed.uns.repository.BatteryOptimizationRepository
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.presentation.utils.getDeviceManufacturer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository,
    private val batteryOptimizationRepository: BatteryOptimizationRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<NotificationsUiState, NotificationsUiEffect>(NotificationsUiState()) {

    init {
        observeNotifications()
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(350)
            notificationRepository.getNotifications()
                .onEach { list ->
                    updateState { it.copy(isLoading = false, notifications = list) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun onTitleChange(title: String) {
        updateState { it.copy(titleInput = title) }
    }

    fun onDescriptionChange(description: String) {
        updateState { it.copy(descriptionInput = description) }
    }

    fun onTimeChanged(hour12: Int, minute: Int, isPm: Boolean) {
        updateState { it.copy(selectedHour12 = hour12, selectedMinute = minute, isPm = isPm) }
    }

    fun onDailyChanged(isDaily: Boolean) {
        updateState { it.copy(isDaily = isDaily) }
    }

    fun onOpenAddBottomSheet() {
        val now = getCurrentTimeMillis()
        val millisPerDay = 24L * 60L * 60L * 1000L
        val millisPerHour = 60L * 60L * 1000L
        val millisPerMinute = 60L * 1000L

        val dayTime = now % millisPerDay
        val hour24 = ((dayTime / millisPerHour) % 24).toInt()
        val minute = ((dayTime / millisPerMinute) % 60).toInt()

        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }

        updateState {
            it.copy(
                showAddBottomSheet = true,
                titleInput = "",
                descriptionInput = "",
                selectedHour12 = hour12,
                selectedMinute = minute,
                isPm = isPm,
                isDaily = false
            )
        }
    }

    fun onCloseAddBottomSheet() {
        updateState { it.copy(showAddBottomSheet = false) }
    }

    fun onOpenBatteryHelp() {
        viewModelScope.launch {
            try {
                val lang = settingsRepository.languageFlow.first()
                val manufacturer = getDeviceManufacturer()
                val content = batteryOptimizationRepository.getBatteryOptimizationInstructions(manufacturer, lang)
                updateState {
                    it.copy(
                        showBatteryHelpBottomSheet = true,
                        batteryHelpTitle = content.title,
                        batteryHelpMessage = content.message,
                        batteryHelpSteps = content.steps
                    )
                }
            } catch (e: Exception) {
                updateState { it.copy(showBatteryHelpBottomSheet = true) }
            }
        }
    }

    fun onCloseBatteryHelp() {
        updateState { it.copy(showBatteryHelpBottomSheet = false) }
    }

    fun onSaveNotification() {
        val state = screenState.value
        if (state.titleInput.isBlank()) {
            sendEffect(NotificationsUiEffect.ShowSnackbar("يرجى إدخال عنوان الإشعار"))
            return
        }

        viewModelScope.launch {
            try {
                var hour24 = state.selectedHour12 % 12
                if (state.isPm) {
                    hour24 += 12
                }

                val triggerMillis = calculateTargetTriggerTime(hour24, state.selectedMinute)

                val notification = NotificationEntity(
                    title = state.titleInput,
                    description = state.descriptionInput,
                    triggerAtMillis = triggerMillis,
                    isEnabled = true,
                    isDaily = state.isDaily
                )
                notificationRepository.saveNotification(notification)
                updateState { it.copy(showAddBottomSheet = false) }
                sendEffect(NotificationsUiEffect.ShowSnackbar("تم جدولة الإشعار بنجاح"))
            } catch (e: Exception) {
                sendEffect(NotificationsUiEffect.ShowSnackbar(e.message ?: "فشل حفظ الإشعار"))
            }
        }
    }

    fun onDeleteNotification(id: Long) {
        viewModelScope.launch {
            try {
                notificationRepository.deleteNotification(id)
                sendEffect(NotificationsUiEffect.ShowSnackbar("تم حذف الإشعار"))
            } catch (e: Exception) {
                sendEffect(NotificationsUiEffect.ShowSnackbar("فشل حذف الإشعار"))
            }
        }
    }

    fun onToggleNotification(id: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                notificationRepository.toggleNotification(id, isEnabled)
            } catch (e: Exception) {
                sendEffect(NotificationsUiEffect.ShowSnackbar("فشل تحديث حالة الإشعار"))
            }
        }
    }

    fun onBackClick() {
        sendEffect(NotificationsUiEffect.NavigateBack)
    }
}
