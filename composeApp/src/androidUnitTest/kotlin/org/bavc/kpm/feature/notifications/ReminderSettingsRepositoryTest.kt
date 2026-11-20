package org.bavc.kpm.feature.notifications

import kotlin.test.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.bavc.kpm.feature.notifications.data.impl.NotificationsRepositoryImpl
import org.bavc.kpm.feature.notifications.data.local.ReminderSettingsStorage
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationOpenDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.domain.model.*

class ReminderSettingsRepositoryTest {
    @Test fun frequencyIsPersistedAndReschedulesNativeWork() = runBlocking {
        val local = Local()
        val platform = Platform()
        val repository = NotificationsRepositoryImpl(platform, NotificationOpenDataSource(), local)
        repository.updateSettings(ReminderSettings(frequency = ReminderFrequency.EVERY_12_HOURS))
        assertEquals(12 * 60 * 60L, platform.interval)
        val reopened = Local(local.encoded)
        assertEquals(ReminderFrequency.EVERY_12_HOURS, reopened.settings.value.frequency)
        assertTrue(reopened.settings.value.enabled)
    }

    @Test fun disablingCancelsTheScheduleAndPreventsDelivery() = runBlocking {
        val local = Local()
        val platform = Platform()
        val repository = NotificationsRepositoryImpl(platform, NotificationOpenDataSource(), local)
        repository.updateSettings(ReminderSettings(enabled = false, frequency = ReminderFrequency.EVERY_8_HOURS))
        assertEquals(1, platform.cancellations)
        assertFalse(repository.show(SummaryNotification("ready", "Title", "Body")))
        assertEquals(0, platform.shown)
        repository.updateSettings(repository.getSettings().copy(enabled = true))
        assertEquals(8 * 60 * 60L, platform.interval)
        assertTrue(repository.show(SummaryNotification("ready", "Title", "Body")))
    }

    @Test fun invalidStoredValuesRecoverWithoutLosingTheEnabledFlag() {
        assertEquals(ReminderSettings(), ReminderSettingsStorage.decode("invalid"))
        assertEquals(ReminderSettings(), ReminderSettingsStorage.decode(null))
        assertEquals(ReminderSettings(enabled = false), ReminderSettingsStorage.decode("{\"enabled\":false,\"intervalHours\":99}"))
    }

    private class Local(var encoded: String? = null) : ReminderSettingsLocalDataSource {
        private val state = MutableStateFlow(ReminderSettingsStorage.decode(encoded))
        override val settings: StateFlow<ReminderSettings> = state
        override suspend fun save(settings: ReminderSettings) {
            encoded = ReminderSettingsStorage.encode(settings)
            state.value = ReminderSettingsStorage.decode(encoded)
        }
    }

    private class Platform : NotificationsPlatformDataSource {
        var interval: Long? = null
        var cancellations = 0
        var shown = 0
        override suspend fun getPermission() = NotificationPermission.GRANTED
        override fun markPermissionPrompted() = Unit
        override fun dismiss(summaryId: String) = Unit
        override fun schedule(intervalSeconds: Long) { interval = intervalSeconds }
        override fun cancelSchedule() { cancellations++ }
        override suspend fun show(notification: SummaryNotification): Boolean { shown++; return true }
    }
}
