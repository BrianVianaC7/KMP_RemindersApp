package org.bavc.kpm.feature.notifications.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettingsOptions

interface NotificationsRepository {
    suspend fun getPermission(): NotificationPermission
    fun markPermissionPrompted()
    fun getSettings(): ReminderSettings
    fun observeSettings(): Flow<ReminderSettings>
    fun getSettingsOptions(): ReminderSettingsOptions
    suspend fun updateSettings(settings: ReminderSettings)
    fun dismiss(summaryId: String)
    fun schedule()
    suspend fun show(notification: SummaryNotification): Boolean
    fun observeOpens(): Flow<String?>
    fun acknowledgeOpen(summaryId: String)
}
