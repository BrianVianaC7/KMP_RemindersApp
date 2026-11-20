package org.bavc.kpm.feature.notifications.domain.model

enum class NotificationPermission { NOT_REQUESTED, GRANTED, DENIED }

data class SummaryNotification(val summaryId: String, val title: String, val body: String)

enum class NotificationCycleResult { COMPLETED, NOT_DUE, NO_COINS, PERMISSION_REQUIRED, DISABLED, RETRY }

// Reserved identifier for the nonpersistent preview (also handles previous test alerts).
object ReminderPreview {
    const val SUMMARY_ID: String = "tobix-reminder-test"
}
