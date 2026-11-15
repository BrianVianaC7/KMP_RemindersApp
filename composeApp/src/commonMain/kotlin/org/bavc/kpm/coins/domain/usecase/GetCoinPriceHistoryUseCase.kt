package org.bavc.kpm.coins.domain.usecase

import org.bavc.kpm.coins.domain.model.PriceModel
import org.bavc.kpm.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError

class GetCoinPriceHistoryUseCase(
    private val coinsRepository: CoinsRepository
) {
    suspend operator fun invoke(coinId: String): Result<List<PriceModel>, DataError.Remote> {
        return coinsRepository.getPriceHistory(coinId)
    }
}