package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class GetNotificationPermissionUseCase(private val repository: NotificationsRepository) {
    suspend operator fun invoke(): NotificationPermission = repository.getPermission()
}
