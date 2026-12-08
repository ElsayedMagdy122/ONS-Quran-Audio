package dev.sayed.uns.presentation.screens.notifications.model

import dev.sayed.uns.entity.NotificationEntity

enum class NotificationFilter {
    ALL,
    UNREAD,
    SCHEDULED
}

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationEntity> = emptyList(),
    val filteredNotifications: List<NotificationEntity> = emptyList(),
    val filter: NotificationFilter = NotificationFilter.ALL,
    val unreadCount: Int = 0,
    val showAddBottomSheet: Boolean = false,
    val showBatteryHelpBottomSheet: Boolean = false,
    val titleInput: String = "",
    val descriptionInput: String = "",
    val selectedHour12: Int = 12,
    val selectedMinute: Int = 0,
    val isPm: Boolean = false,
    val isDaily: Boolean = false,
    val batteryHelpTitle: String = "تعليمات استمرار الإشعارات",
    val batteryHelpMessage: String = "لماذا تتأخر الإشعارات أو لا تظهر؟\nبعض هواتف أندرويد تقوم بإغلاق التطبيقات في الخلفية لتوفير البطارية.",
    val batteryHelpSteps: List<String> = listOf(
        "1. اضغط على الزر أدناه لفتح إعدادات تحسين البطارية.",
        "2. ابحث عن تطبيق (أنس) أو اختر جميع التطبيقات.",
        "3. قم بتعطيل تحسين البطارية أو اختر (عدم التحسين / غير مقيد)."
    ),
    val errorMessage: String? = null
)
