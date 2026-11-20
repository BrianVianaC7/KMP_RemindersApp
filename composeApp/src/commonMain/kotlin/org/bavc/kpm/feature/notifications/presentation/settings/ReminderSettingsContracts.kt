package org.bavc.kpm.feature.notifications.presentation.settings

import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings

data class ReminderSettingsUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
    val settings: ReminderSettings = ReminderSettings(),
    val frequencies: List<ReminderFrequency> = emptyList(),
    val permission: NotificationPermission? = null,
)

sealed interface ReminderSettingsEvent {
    data object OnBackClick : ReminderSettingsEvent
    data object OnPreviewClick : ReminderSettingsEvent
    data object OnAppResumed : ReminderSettingsEvent
    data object OnOpenSettingsClick : ReminderSettingsEvent
    data class OnEnabledChange(val enabled: Boolean) : ReminderSettingsEvent
    data class OnFrequencyClick(val frequency: ReminderFrequency) : ReminderSettingsEvent
}

sealed interface ReminderSettingsEffect {
    data object Back : ReminderSettingsEffect
    data object OpenPreview : ReminderSettingsEffect
    data object OpenPermissionSettings : ReminderSettingsEffect
}
