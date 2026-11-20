package org.bavc.kpm.feature.notifications.domain.model

enum class ReminderFrequency(val hours: Int) {
    EVERY_4_HOURS(4), EVERY_8_HOURS(8), EVERY_12_HOURS(12);
    val intervalSeconds: Long get() = hours * 60L * 60L
}

data class ReminderSettings(
    val enabled: Boolean = true,
    val frequency: ReminderFrequency = ReminderFrequency.EVERY_4_HOURS,
)

data class ReminderSettingsOptions(
    val frequencies: List<ReminderFrequency>,
)
