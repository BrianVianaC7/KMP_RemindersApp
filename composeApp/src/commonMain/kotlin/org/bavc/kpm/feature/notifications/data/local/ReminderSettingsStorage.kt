package org.bavc.kpm.feature.notifications.data.local

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings

object ReminderSettingsStorage {
    const val KEY = "reminder_settings"
    private val json = Json { ignoreUnknownKeys = true }

    fun decode(value: String?): ReminderSettings = runCatching {
        val stored = json.decodeFromString<StoredReminderSettings>(value ?: return ReminderSettings())
        ReminderSettings(stored.enabled, ReminderFrequency.entries.firstOrNull { it.hours == stored.intervalHours } ?: ReminderFrequency.EVERY_4_HOURS)
    }.getOrDefault(ReminderSettings())

    fun encode(settings: ReminderSettings): String = json.encodeToString(StoredReminderSettings(settings.enabled, settings.frequency.hours))
}

@Serializable
private data class StoredReminderSettings(val enabled: Boolean = true, val intervalHours: Int = 4)
