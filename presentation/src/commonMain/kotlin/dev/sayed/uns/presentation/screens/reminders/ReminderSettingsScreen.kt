package dev.sayed.uns.presentation.screens.reminders

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Snackbar
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.notifications.DestructiveConfirmBottomSheet
import dev.sayed.uns.presentation.screens.reminders.components.AddReminderBottomSheet
import dev.sayed.uns.presentation.screens.reminders.components.ReminderItem
import dev.sayed.uns.presentation.screens.reminders.components.TimePickerDialog
import dev.sayed.uns.presentation.utils.CollectEffect
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.cancel
import uns.presentation.generated.resources.delete
import uns.presentation.generated.resources.ic_plus_add
import uns.presentation.generated.resources.ic_trash
import uns.presentation.generated.resources.img_scheduling_notifications_dark
import uns.presentation.generated.resources.img_scheduling_notifications_light
import uns.presentation.generated.resources.reminders_add_action
import uns.presentation.generated.resources.reminders_add_first
import uns.presentation.generated.resources.reminders_delete_desc_generic
import uns.presentation.generated.resources.reminders_delete_desc_named
import uns.presentation.generated.resources.reminders_delete_title
import uns.presentation.generated.resources.reminders_deleted_success
import uns.presentation.generated.resources.reminders_empty_desc
import uns.presentation.generated.resources.reminders_empty_title
import uns.presentation.generated.resources.reminders_saved_success
import uns.presentation.generated.resources.reminders_title

@Composable
fun ReminderSettingsScreen(
    navController: NavController,
    viewModel: ReminderSettingsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    var pendingDeleteItem by remember { mutableStateOf<ReminderConfig?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val savedMsg = stringResource(Res.string.reminders_saved_success)
    val deletedMsg = stringResource(Res.string.reminders_deleted_success)
    val destructiveColor = Theme.color.system.onErrorContainer

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            delay(3000L)
            snackbarMessage = null
        }
    }

    CollectEffect(viewModel.messages) { msg ->
        snackbarMessage = when (msg) {
            ReminderMessage.SAVED -> savedMsg
            ReminderMessage.DELETED -> deletedMsg
        }
    }

    Scaffold(
        fullScreen = true,
        backgroundColor = Theme.color.surfaces.surface,
        topBar = {
            AppBar(
                onBackClick = { navController.popBackStack() },
                title = stringResource(Res.string.reminders_title)
            )
        },
        snackbar = {
            Snackbar(message = snackbarMessage)
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.color.surfaces.surface)
                .padding(horizontal = 16.dp)
        ) {
            AnimatedContent(
                targetState = state.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                modifier = Modifier.fillMaxSize(),
                label = "reminders_loading_transition"
            ) { isLoading ->
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (state.reminders.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StateMessage(
                            imageDrawable = if (Theme.isDark) {
                                Res.drawable.img_scheduling_notifications_dark
                            } else {
                                Res.drawable.img_scheduling_notifications_light
                            },
                            title = stringResource(Res.string.reminders_empty_title),
                            description = stringResource(Res.string.reminders_empty_desc)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            text = stringResource(Res.string.reminders_add_first),
                            onClick = { viewModel.onOpenAddBottomSheet() },
                            modifier = Modifier.fillMaxWidth(0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp)
                    ) {
                        items(
                            items = state.reminders,
                            key = { it.id }
                        ) { reminder ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { dismissValue ->
                                    if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                        pendingDeleteItem = reminder
                                        false
                                    } else false
                                }
                            )

                            SwipeToDismissBox(
                                modifier = Modifier.animateItem(),
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                enableDismissFromEndToStart = true,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(destructiveColor)
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_trash),
                                            contentDescription = stringResource(Res.string.delete),
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            ) {
                                ReminderItem(
                                    config = reminder,
                                    onToggle = { isChecked ->
                                        viewModel.onToggleReminder(reminder.id, isChecked)
                                    },
                                    onEditClick = {
                                        viewModel.onOpenEditBottomSheet(reminder)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (!state.isLoading && state.reminders.isNotEmpty()) {
                val fabShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp)
                        .size(56.dp)
                        .dropShadow(
                            shape = fabShape,
                            color = Theme.color.brand.primary,
                            blur = 14.dp,
                            offsetY = 4.dp,
                            offsetX = 0.dp,
                            spread = 0.dp,
                            alpha = 0.30f
                        )
                        .clip(fabShape)
                        .background(Theme.color.brand.primary)
                        .clickable { viewModel.onOpenAddBottomSheet() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus_add),
                        contentDescription = stringResource(Res.string.reminders_add_action),
                        tint = Theme.color.brand.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    // Delete item confirmation Bottom Sheet
    val itemToDelete = pendingDeleteItem
    if (itemToDelete != null) {
        val description = if (itemToDelete.title.isNotBlank()) {
            stringResource(Res.string.reminders_delete_desc_named, itemToDelete.title)
        } else {
            stringResource(Res.string.reminders_delete_desc_generic)
        }
        DestructiveConfirmBottomSheet(
            title = stringResource(Res.string.reminders_delete_title),
            description = description,
            confirmText = stringResource(Res.string.delete),
            cancelText = stringResource(Res.string.cancel),
            destructiveColor = destructiveColor,
            onConfirm = {
                viewModel.onDeleteReminder(itemToDelete.id)
                pendingDeleteItem = null
            },
            onDismiss = { pendingDeleteItem = null }
        )
    }

    if (state.isBottomSheetOpen) {
        AddReminderBottomSheet(
            isVisible = true,
            title = state.reminderTitle,
            onTitleChange = { viewModel.onTitleChanged(it) },
            description = state.reminderDescription,
            onDescriptionChange = { viewModel.onDescriptionChanged(it) },
            hour = state.reminderHour,
            minute = state.reminderMinute,
            onTimeClick = { viewModel.onOpenTimePicker() },
            selectedRecurrence = state.reminderRecurrence,
            onRecurrenceSelect = { viewModel.onRecurrenceSelected(it) },
            onSaveClick = { viewModel.onSaveReminder() },
            onDismiss = { viewModel.onCloseBottomSheet() },
            isEditMode = state.editingReminderId != null
        )
    }

    if (state.isTimePickerOpen) {
        TimePickerDialog(
            isVisible = true,
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onDismiss = { viewModel.onCloseTimePicker() },
            onConfirm = { hour, minute ->
                viewModel.onTimeSelected(hour, minute)
            }
        )
    }
}
