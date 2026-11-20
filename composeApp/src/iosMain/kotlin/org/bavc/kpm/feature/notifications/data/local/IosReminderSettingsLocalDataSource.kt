package org.bavc.kpm.feature.notifications.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSUserDefaults
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings

class IosReminderSettingsLocalDataSource : ReminderSettingsLocalDataSource {
    private val preferences = NSUserDefaults.standardUserDefaults
    private val _settings = MutableStateFlow(ReminderSettingsStorage.decode(preferences.stringForKey(ReminderSettingsStorage.KEY)))
    override val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    override suspend fun save(settings: ReminderSettings) {
        preferences.setObject(ReminderSettingsStorage.encode(settings), forKey = ReminderSettingsStorage.KEY)
        _settings.value = settings
    }
}
