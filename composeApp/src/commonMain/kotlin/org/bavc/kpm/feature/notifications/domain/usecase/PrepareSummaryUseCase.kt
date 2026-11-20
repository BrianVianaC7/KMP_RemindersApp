package org.bavc.kpm.feature.notifications.domain.usecase

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.repository.SummaryPreparationRepository

class PrepareSummaryUseCase(private val repository: SummaryPreparationRepository) {
    suspend operator fun invoke(coins: List<Coin>): SummaryNotification? = repository.prepare(coins)
}
