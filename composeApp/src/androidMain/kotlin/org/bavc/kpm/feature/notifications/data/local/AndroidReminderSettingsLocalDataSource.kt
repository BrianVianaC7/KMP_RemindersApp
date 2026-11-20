package org.bavc.kpm.feature.notifications.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings

class AndroidReminderSettingsLocalDataSource(context: Context) : ReminderSettingsLocalDataSource {
    private val preferences = context.getSharedPreferences("tobix_notifications", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(ReminderSettingsStorage.decode(preferences.getString(ReminderSettingsStorage.KEY, null)))
    override val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    override suspend fun save(settings: ReminderSettings) = withContext(Dispatchers.IO) {
        check(preferences.edit().putString(ReminderSettingsStorage.KEY, ReminderSettingsStorage.encode(settings)).commit())
        _settings.value = settings
    }
}
