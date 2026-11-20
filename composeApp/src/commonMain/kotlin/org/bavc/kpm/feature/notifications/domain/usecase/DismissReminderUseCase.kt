package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository

class DismissReminderUseCase(private val repository: NotificationsRepository) {
    operator fun invoke(summaryId: String) = repository.dismiss(summaryId)
}
