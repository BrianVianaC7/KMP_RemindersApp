package org.bavc.kpm.feature.coins.domain.usecase

import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result

class GetCoinsListUseCase(
    private val coinsRepository: CoinsRepository
) {
    suspend operator fun invoke(): Result<List<CoinModel>, DataError.Remote> {
        return coinsRepository.getListOfCoins()
    }
}