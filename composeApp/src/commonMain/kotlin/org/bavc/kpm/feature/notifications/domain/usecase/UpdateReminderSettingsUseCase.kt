package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class UpdateReminderSettingsUseCase(private val repository: NotificationsRepository) {
    suspend operator fun invoke(settings: org.bavc.kpm.feature.notifications.domain.model.ReminderSettings) = repository.updateSettings(settings)
}
