package org.bavc.kpm.feature.notifications.data.impl

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.notifications.data.platform.NotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationOpenDataSource
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.data.provider.ReminderSettingsProvider
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettingsOptions
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class NotificationsRepositoryImpl(
    private val platform: NotificationsPlatformDataSource,
    private val navigation: NotificationOpenDataSource,
    private val local: ReminderSettingsLocalDataSource,
) : NotificationsRepository {
    override suspend fun getPermission(): NotificationPermission = platform.getPermission()
    override fun markPermissionPrompted() = platform.markPermissionPrompted()
    override fun getSettings(): ReminderSettings = local.settings.value
    override fun observeSettings(): Flow<ReminderSettings> = local.settings
    override fun getSettingsOptions() = ReminderSettingsOptions(ReminderSettingsProvider.getFrequencies())
    override suspend fun updateSettings(settings: ReminderSettings) {
        local.save(settings)
        schedule()
    }
    override fun dismiss(summaryId: String) = platform.dismiss(summaryId)
    override fun schedule() {
        if (getSettings().enabled) platform.schedule(getSettings().frequency.intervalSeconds)
        else platform.cancelSchedule()
    }
    override suspend fun show(notification: SummaryNotification): Boolean = getSettings().enabled && platform.show(notification)
    override fun observeOpens(): Flow<String?> = navigation.opens
    override fun acknowledgeOpen(summaryId: String) = navigation.acknowledge(summaryId)
}
