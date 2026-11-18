package org.bavc.kpm.feature.coins.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository

class ObserveCoinPricesUseCase(
    private val repository: CoinsRepository,
) {
    operator fun invoke(): Flow<Map<String, CoinModel>> = repository.observeCoinPrices()
}
