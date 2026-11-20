package org.bavc.kpm.feature.notifications.presentation

import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission

data class NotificationsUiState(
    val isChecking: Boolean = false,
    val permission: NotificationPermission = NotificationPermission.NOT_REQUESTED,
)

sealed interface NotificationsEvent {
    data object OnAppResumed : NotificationsEvent
    data class OnNavigationHandled(val summaryId: String) : NotificationsEvent
}

sealed interface NotificationsEffect {
    data class OpenSummary(val summaryId: String) : NotificationsEffect
}
