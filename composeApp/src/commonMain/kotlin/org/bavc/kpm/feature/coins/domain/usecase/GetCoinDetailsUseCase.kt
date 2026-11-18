package org.bavc.kpm.feature.coins.domain.usecase

import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result

class GetCoinDetailsUseCase(
    private val coinsRepository: CoinsRepository
) {
    suspend operator fun invoke(coinId: String): Result<CoinModel, DataError.Remote> {
        return coinsRepository.getCoinById(coinId)
    }
}