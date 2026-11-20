package org.bavc.kpm.feature.coins.domain.usecase

import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import org.bavc.kpm.feature.coins.domain.model.PriceModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError

class GetCoinPriceHistoryUseCase(
    private val coinsRepository: CoinsRepository
) {
    suspend operator fun invoke(coinId: String, period: CoinHistoryPeriod = CoinHistoryPeriod.DAY): Result<List<PriceModel>, DataError.Remote> {
        return coinsRepository.getPriceHistory(coinId, period)
    }
}