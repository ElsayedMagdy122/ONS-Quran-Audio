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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.ReminderConfig
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.reminders.components.AddReminderBottomSheet
import dev.sayed.uns.presentation.screens.reminders.components.ReminderItem
import dev.sayed.uns.presentation.screens.reminders.components.TimePickerDialog
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_delete_24
import uns.presentation.generated.resources.ic_plus_add
import uns.presentation.generated.resources.img_scheduling_notifications_dark
import uns.presentation.generated.resources.img_scheduling_notifications_light

@Composable
fun ReminderSettingsScreen(
    navController: NavController,
    viewModel: ReminderSettingsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    var pendingDeleteItem by remember { mutableStateOf<ReminderConfig?>(null) }

    Scaffold(
        topBar = {
            AppBar(
                onBackClick = { navController.popBackStack() },
                title = "التنبيهات"
            )
        },
        containerColor = Theme.color.surfaces.surface,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onOpenAddBottomSheet() },
                containerColor = Theme.color.brand.primary,
                contentColor = Theme.color.brand.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_plus_add),
                    contentDescription = "إضافة تنبيه",
                    tint = Theme.color.brand.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                        CircularProgressIndicator(
                            color = Theme.color.brand.primary
                        )
                    }
                } else if (state.reminders.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessage(
                            imageDrawable = if (Theme.isDark) Res.drawable.img_scheduling_notifications_dark else Res.drawable.img_scheduling_notifications_light,
                            title = "ابدأ بتذكير يقرّبك",
                            description = "لم تضف أي تذكير بعد. اختر وقتًا لأذكارك أو وردك القرآني ودعنا نذكّرك كل يوم."
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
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
                                            .padding(vertical = 2.dp, horizontal = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Theme.color.brand.primary)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_delete_24),
                                            contentDescription = "حذف التنبيه",
                                            tint = Theme.color.brand.onPrimary,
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
        }
    }

    // Delete item confirmation Bottom Sheet
    val itemToDelete = pendingDeleteItem
    if (itemToDelete != null) {
        BottomSheet(
            isVisible = true,
            onDismiss = { pendingDeleteItem = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "حذف التنبيه",
                    style = Theme.textStyle.headline.largeBold18,
                    color = Theme.color.surfaces.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = if (itemToDelete.title.isNotBlank()) "هل أنت متأكد من رغبتك في حذف تنبيه \"${itemToDelete.title}\"؟"
                    else "هل أنت متأكد من رغبتك في حذف هذا التنبيه؟",
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Theme.color.surfaces.surfaceContainer)
                            .clickable { pendingDeleteItem = null }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "إلغاء",
                            style = Theme.textStyle.title.mediumMedium14,
                            color = Theme.color.surfaces.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE53935))
                            .clickable {
                                viewModel.onDeleteReminder(itemToDelete.id)
                                pendingDeleteItem = null
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "حذف",
                            style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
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
