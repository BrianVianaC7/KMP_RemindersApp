package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class ObserveReminderSettingsUseCase(private val repository: NotificationsRepository) {
    operator fun invoke() = repository.observeSettings()
}
