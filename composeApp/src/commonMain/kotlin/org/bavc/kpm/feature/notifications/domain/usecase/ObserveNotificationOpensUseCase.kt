package org.bavc.kpm.feature.notifications.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class ObserveNotificationOpensUseCase(private val repository: NotificationsRepository) {
    operator fun invoke(): Flow<String?> = repository.observeOpens()
}
