package org.bavc.kpm.feature.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository
import org.bavc.kpm.feature.followedcoins.domain.usecase.GetFollowedCoinsUseCase
import org.bavc.kpm.feature.notifications.domain.model.*
import org.bavc.kpm.feature.notifications.domain.repository.*
import org.bavc.kpm.feature.notifications.domain.usecase.*

class NotificationCycleTest {
    @Test
    fun savesBeforeNotifyingAndDoesNotRepeatTheSameSummary() = runBlocking {
        val fixture = Fixture()
        assertEquals(NotificationCycleResult.COMPLETED, fixture.cycle())
        assertEquals(listOf("save-ready", "show", "mark-notified"), fixture.events)
        assertEquals(NotificationCycleResult.NOT_DUE, fixture.cycle())
        assertEquals(1, fixture.preparations)
        assertEquals(1, fixture.notifications.shown)
    }

    @Test
    fun retriesPendingNotificationWithoutPreparingAnotherSummary() = runBlocking {
        val fixture = Fixture()
        fixture.notifications.canShow = false
        assertEquals(NotificationCycleResult.RETRY, fixture.cycle())
        fixture.notifications.canShow = true
        assertEquals(NotificationCycleResult.NOT_DUE, fixture.cycle())
        assertEquals(1, fixture.preparations)
        assertTrue(fixture.delivery.notified)
    }

    @Test
    fun concurrentForegroundAndBackgroundChecksProduceOneNotification() = runBlocking {
        val fixture = Fixture()
        listOf(async { fixture.cycle() }, async { fixture.cycle() }).awaitAll()
        assertEquals(1, fixture.preparations)
        assertEquals(1, fixture.notifications.shown)
    }

    @Test
    fun permissionAndFollowedCoinsAreRequired() = runBlocking {
        val denied = Fixture()
        denied.notifications.permission = NotificationPermission.DENIED
        assertEquals(NotificationCycleResult.PERMISSION_REQUIRED, denied.cycle())
        assertEquals(0, denied.preparations)
        val empty = Fixture(emptyList())
        assertEquals(NotificationCycleResult.NO_COINS, empty.cycle())
        assertEquals(0, empty.preparations)
    }

    @Test
    fun dueTimePreparesButAnUnreadySummaryIsNeverPosted() = runBlocking {
        val fixture = Fixture()
        fixture.delivery.completedAt = Clock.System.now().epochSeconds - ReminderFrequency.EVERY_4_HOURS.intervalSeconds - 1
        assertEquals(NotificationCycleResult.COMPLETED, fixture.cycle())
        val empty = Fixture()
        assertFalse(NotifyReadySummaryUseCase(empty.notifications, empty.delivery)(SummaryNotification("unknown", "Title", "Body")))
        assertEquals(0, empty.notifications.shown)
    }

    @Test
    fun preparationFailureDoesNotAdvanceScheduleOrSendAnAlert() = runBlocking {
        val fixture = Fixture()
        fixture.failPreparation = true
        try {
            fixture.cycle()
            error("Expected preparation failure")
        } catch (_: IllegalArgumentException) {
            assertEquals(null, fixture.delivery.completedAt)
            assertEquals(0, fixture.notifications.shown)
        }
    }

    @Test
    fun disabledRemindersDoNotPrepareOrDeliverPendingSummaries() = runBlocking {
        val fixture = Fixture()
        fixture.notifications.reminderSettings = ReminderSettings(enabled = false)
        fixture.delivery.pending = SummaryNotification("pending", "Title", "Body")
        assertEquals(NotificationCycleResult.DISABLED, fixture.cycle())
        assertEquals(0, fixture.preparations)
        assertEquals(0, fixture.notifications.shown)
    }

    @Test
    fun selectedEightHourFrequencyIsUsedInsteadOfFourHourDefault() = runBlocking {
        val fixture = Fixture()
        fixture.notifications.reminderSettings = ReminderSettings(frequency = ReminderFrequency.EVERY_8_HOURS)
        fixture.delivery.completedAt = Clock.System.now().epochSeconds - 5 * 60 * 60
        assertEquals(NotificationCycleResult.NOT_DUE, fixture.cycle())
        assertEquals(0, fixture.preparations)
        fixture.delivery.completedAt = Clock.System.now().epochSeconds - 8 * 60 * 60 - 1
        assertEquals(NotificationCycleResult.COMPLETED, fixture.cycle())
        assertEquals(1, fixture.preparations)
    }

    private class Fixture(coins: List<Coin> = listOf(Coin("btc", "Bitcoin", "BTC", ""))) {
        val events = mutableListOf<String>()
        val delivery = Delivery(events)
        val notifications = Notifications(events)
        var preparations = 0
        var failPreparation = false
        val cycle = RunSummaryNotificationCycleUseCase(
            notifications, delivery, GetFollowedCoinsUseCase(Following(coins)),
            PrepareSummaryUseCase(object : SummaryPreparationRepository {
                override suspend fun prepare(coins: List<Coin>): SummaryNotification {
                    if (failPreparation) throw IllegalArgumentException("Provider failed")
                    preparations++
                    events.add("save-ready")
                    return SummaryNotification("sample", "Ready", "Body").also { delivery.pending = it }
                }
            }),
            NotifyReadySummaryUseCase(notifications, delivery),
        )
    }

    private class Delivery(private val events: MutableList<String>) : SummaryDeliveryRepository {
        var pending: SummaryNotification? = null
        var notified = false
        var completedAt: Long? = null
        override suspend fun getPending(): List<SummaryNotification> = if (notified) emptyList() else listOfNotNull(pending)
        override suspend fun getLastCompletedAt(): Long? = completedAt
        override suspend fun markCompleted(at: Long) { completedAt = at }
        override suspend fun isNotified(summaryId: String): Boolean = notified
        override suspend fun markNotified(summaryId: String, at: Long) { notified = true; events.add("mark-notified") }
    }

    private class Notifications(private val events: MutableList<String>) : NotificationsRepository {
        var permission = NotificationPermission.GRANTED
        var canShow = true
        var shown = 0
        override suspend fun getPermission(): NotificationPermission = permission
        var reminderSettings = org.bavc.kpm.feature.notifications.domain.model.ReminderSettings()
        override fun getSettings() = reminderSettings
        override fun observeSettings() = flowOf(reminderSettings)
        override fun getSettingsOptions() = org.bavc.kpm.feature.notifications.domain.model.ReminderSettingsOptions(org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency.entries.toList())
        override suspend fun updateSettings(settings: org.bavc.kpm.feature.notifications.domain.model.ReminderSettings) { reminderSettings = settings }
        override fun markPermissionPrompted() = Unit
        override fun dismiss(summaryId: String) = Unit
        override fun schedule() = Unit
        override suspend fun show(notification: SummaryNotification): Boolean {
            if (!canShow) return false
            shown++; events.add("show"); return true
        }
        override fun observeOpens(): Flow<String?> = flowOf(null)
        override fun acknowledgeOpen(summaryId: String) = Unit
    }

    private class Following(private val coins: List<Coin>) : FollowedCoinsRepository {
        override fun getFollowedCoins(): Flow<List<Coin>> = flowOf(coins)
        override fun isFollowing(coinId: String): Flow<Boolean> = error("Not used")
        override suspend fun follow(coin: Coin, limit: Int): Boolean = error("Not used")
        override suspend fun unfollow(coinId: String): Unit = error("Not used")
    }
}
