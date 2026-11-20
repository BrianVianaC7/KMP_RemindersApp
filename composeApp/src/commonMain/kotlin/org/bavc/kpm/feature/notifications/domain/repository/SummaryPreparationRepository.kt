package org.bavc.kpm.feature.notifications.domain.repository

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification

interface SummaryPreparationRepository {
    suspend fun prepare(coins: List<Coin>): SummaryNotification?
}
