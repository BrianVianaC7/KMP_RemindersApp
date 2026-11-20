package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class AcknowledgeNotificationOpenUseCase(private val repository: NotificationsRepository) {
    operator fun invoke(summaryId: String) = repository.acknowledgeOpen(summaryId)
}
