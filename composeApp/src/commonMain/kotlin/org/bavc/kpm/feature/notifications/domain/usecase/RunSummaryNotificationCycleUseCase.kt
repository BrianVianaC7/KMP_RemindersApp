package org.bavc.kpm.feature.notifications.domain.usecase

import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.bavc.kpm.feature.followedcoins.domain.usecase.GetFollowedCoinsUseCase
import org.bavc.kpm.feature.notifications.domain.model.NotificationCycleResult
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.notifications.domain.repository.SummaryDeliveryRepository

class RunSummaryNotificationCycleUseCase(
    private val notifications: NotificationsRepository,
    private val deliveries: SummaryDeliveryRepository,
    private val getFollowedCoinsUseCase: GetFollowedCoinsUseCase,
    private val prepareSummaryUseCase: PrepareSummaryUseCase,
    private val notifyReadySummaryUseCase: NotifyReadySummaryUseCase,
) {
    private val mutex = Mutex()

    suspend operator fun invoke(): NotificationCycleResult = mutex.withLock {
        if (!notifications.getSettings().enabled) return@withLock NotificationCycleResult.DISABLED
        if (notifications.getPermission() != NotificationPermission.GRANTED) return@withLock NotificationCycleResult.PERMISSION_REQUIRED
        for (pending in deliveries.getPending()) {
            if (!notifyReadySummaryUseCase(pending)) return@withLock NotificationCycleResult.RETRY
        }
        val now = Clock.System.now().epochSeconds
        val lastCompletedAt = deliveries.getLastCompletedAt()
        if (lastCompletedAt != null && now - lastCompletedAt < notifications.getSettings().frequency.intervalSeconds) {
            return@withLock NotificationCycleResult.NOT_DUE
        }
        val coins = getFollowedCoinsUseCase().first()
        if (coins.isEmpty()) return@withLock NotificationCycleResult.NO_COINS
        val summary = prepareSummaryUseCase(coins) ?: return@withLock NotificationCycleResult.RETRY
        deliveries.markCompleted(Clock.System.now().epochSeconds)
        if (notifyReadySummaryUseCase(summary)) NotificationCycleResult.COMPLETED else NotificationCycleResult.RETRY
    }
}
