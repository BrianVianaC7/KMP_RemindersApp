package org.bavc.kpm.feature.notifications.domain.usecase

import kotlin.time.Clock
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.notifications.domain.repository.SummaryDeliveryRepository

class NotifyReadySummaryUseCase(
    private val notifications: NotificationsRepository,
    private val deliveries: SummaryDeliveryRepository,
) {
    suspend operator fun invoke(notification: SummaryNotification): Boolean {
        if (deliveries.isNotified(notification.summaryId)) return true
        if (deliveries.getPending().none { it.summaryId == notification.summaryId }) return false
        if (!notifications.show(notification)) return false
        deliveries.markNotified(notification.summaryId, Clock.System.now().epochSeconds)
        return true
    }
}
