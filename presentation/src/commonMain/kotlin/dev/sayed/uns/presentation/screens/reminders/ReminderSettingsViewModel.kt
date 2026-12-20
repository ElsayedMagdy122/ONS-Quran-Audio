package dev.sayed.uns.presentation.screens.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.model.RecurrencePattern
import dev.sayed.uns.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReminderMessage {
    SAVED,
    DELETED
}

class ReminderSettingsViewModel(
    private val settingsRepository: ReminderSettingsRepository
) : ViewModel() {

    private val _screenState = MutableStateFlow(ReminderUiState(isLoading = true))
    val screenState: StateFlow<ReminderUiState> = _screenState.asStateFlow()

    private val _messages = MutableSharedFlow<ReminderMessage>()
    val messages: SharedFlow<ReminderMessage> = _messages.asSharedFlow()

    init {
        observeReminders()
    }

    private fun observeReminders() {
        viewModelScope.launch {
            settingsRepository.observeAllReminders().collectLatest { list ->
                _screenState.update {
                    it.copy(
                        reminders = list,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onToggleReminder(id: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateReminderEnabled(id, isEnabled)
        }
    }

    fun onDeleteReminder(id: Long) {
        viewModelScope.launch {
            settingsRepository.deleteReminder(id)
            _messages.emit(ReminderMessage.DELETED)
        }
    }

    fun onOpenAddBottomSheet() {
        _screenState.update {
            it.copy(
                isBottomSheetOpen = true,
                editingReminderId = null,
                reminderTitle = "",
                reminderDescription = "",
                reminderHour = 8,
                reminderMinute = 0,
                reminderRecurrence = RecurrencePattern.DAILY,
                isTimePickerOpen = false
            )
        }
    }

    fun onOpenEditBottomSheet(reminder: ReminderConfig) {
        _screenState.update {
            it.copy(
                isBottomSheetOpen = true,
                editingReminderId = reminder.id,
                reminderTitle = reminder.title,
                reminderDescription = reminder.description,
                reminderHour = reminder.hour,
                reminderMinute = reminder.minute,
                reminderRecurrence = reminder.recurrence,
                isTimePickerOpen = false
            )
        }
    }

    fun onCloseBottomSheet() {
        _screenState.update {
            it.copy(
                isBottomSheetOpen = false,
                editingReminderId = null
            )
        }
    }

    fun onTitleChanged(title: String) {
        _screenState.update { it.copy(reminderTitle = title) }
    }

    fun onDescriptionChanged(description: String) {
        _screenState.update { it.copy(reminderDescription = description) }
    }

    fun onOpenTimePicker() {
        _screenState.update { it.copy(isTimePickerOpen = true) }
    }

    fun onCloseTimePicker() {
        _screenState.update { it.copy(isTimePickerOpen = false) }
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        _screenState.update {
            it.copy(
                reminderHour = hour,
                reminderMinute = minute,
                isTimePickerOpen = false
            )
        }
    }

    fun onRecurrenceSelected(recurrence: RecurrencePattern) {
        _screenState.update { it.copy(reminderRecurrence = recurrence) }
    }

    fun onSaveReminder() {
        val current = _screenState.value
        val title = current.reminderTitle.trim()
        if (title.isBlank()) return

        viewModelScope.launch {
            val existingReminder = current.editingReminderId?.let { id ->
                current.reminders.find { it.id == id }
            }

            val config = ReminderConfig(
                id = current.editingReminderId ?: 0L,
                title = title,
                description = current.reminderDescription.trim(),
                hour = current.reminderHour,
                minute = current.reminderMinute,
                recurrence = current.reminderRecurrence,
                isEnabled = existingReminder?.isEnabled ?: true,
                type = existingReminder?.type
            )

            settingsRepository.saveReminder(config)
            _screenState.update {
                it.copy(
                    isBottomSheetOpen = false,
                    editingReminderId = null
                )
            }
            _messages.emit(ReminderMessage.SAVED)
        }
    }
}
