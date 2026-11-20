package org.bavc.kpm.feature.notifications.data.provider

import org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency

object ReminderSettingsProvider {
    fun getFrequencies(): List<ReminderFrequency> = listOf(
        ReminderFrequency.EVERY_4_HOURS,
        ReminderFrequency.EVERY_8_HOURS,
        ReminderFrequency.EVERY_12_HOURS,
    )
}
