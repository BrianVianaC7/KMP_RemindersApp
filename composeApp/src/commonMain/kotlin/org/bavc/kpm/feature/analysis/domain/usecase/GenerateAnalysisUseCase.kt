package org.bavc.kpm.feature.analysis.domain.usecase

import kotlin.time.Clock
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisInputModel
import org.bavc.kpm.feature.analysis.domain.model.GeneratedAnalysisModel
import org.bavc.kpm.feature.analysis.domain.repository.AnalysisRepository
import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinPriceHistoryUseCase

class GenerateAnalysisUseCase(
    private val getCoinPriceHistoryUseCase: GetCoinPriceHistoryUseCase,
    private val calculateCoinMovementUseCase: CalculateCoinMovementUseCase,
    private val repository: AnalysisRepository,
) {
    suspend operator fun invoke(coins: List<Coin>, periodHours: Int): Result<GeneratedAnalysisModel, DataError.Remote> {
        if (coins.isEmpty() || coins.size > 5 || coins.map { it.id }.distinct().size != coins.size) {
            return Result.Error(DataError.Remote.SERIALIZATION)
        }
        val now = Clock.System.now().epochSeconds
        val inputs = mutableListOf<CoinAnalysisInputModel>()
        for (coin in coins) {
            when (val history = getCoinPriceHistoryUseCase(coin.id, CoinHistoryPeriod.WEEK)) {
                is Result.Error -> return history
                is Result.Success -> inputs += calculateCoinMovementUseCase(coin, history.data, periodHours, now)
                    ?: return Result.Error(DataError.Remote.SERIALIZATION)
            }
        }
        return when (val analysis = repository.generate(inputs)) {
            is Result.Error -> analysis
            is Result.Success -> Result.Success(GeneratedAnalysisModel(inputs, analysis.data))
        }
    }
}
