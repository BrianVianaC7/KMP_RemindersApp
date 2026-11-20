package org.bavc.kpm.feature.notifications.data.local.source

import kotlinx.coroutines.flow.StateFlow
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings

interface ReminderSettingsLocalDataSource {
    val settings: StateFlow<ReminderSettings>
    suspend fun save(settings: ReminderSettings)
}
