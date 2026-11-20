package org.bavc.kpm.feature.notifications.presentation.reminder

data class ReminderUiState(
    val summaryId: String = "",
    val title: String = "",
    val isPreview: Boolean = false,
    val isClosing: Boolean = false,
)

sealed interface ReminderEvent {
    data class OnLoad(val summaryId: String, val title: String, val isPreview: Boolean = false) : ReminderEvent
    data object OnStopClick : ReminderEvent
    data object OnOpenSummaryClick : ReminderEvent
}

sealed interface ReminderEffect {
    data object Close : ReminderEffect
    data class OpenSummary(val summaryId: String) : ReminderEffect
}
