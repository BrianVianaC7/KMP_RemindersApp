package org.bavc.kpm.feature.summarydetail.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.bavc.kpm.feature.summarydetail.domain.model.LatestCoinSummaryModel
import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository

class GetLatestCoinSummaryUseCase(
    private val repository: SummaryDetailRepository,
) {
    operator fun invoke(coinId: String): Flow<LatestCoinSummaryModel?> = repository.getLatestForCoin(coinId)
        .map { detail ->
            detail?.coins?.firstOrNull { it.coinId == coinId }?.let { coin ->
                LatestCoinSummaryModel(
                    summaryId = detail.summaryId,
                    createdAtEpochSeconds = detail.createdAtEpochSeconds,
                    headline = detail.headline,
                    commentary = coin.commentary,
                )
            }
        }
}
