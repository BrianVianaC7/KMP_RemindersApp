package org.bavc.kpm.feature.notifications.data.source

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.notifications.domain.model.PreparedSummaryModel

interface SummaryPreparationDataSource {
    suspend fun prepare(coins: List<Coin>): PreparedSummaryModel?
}
