package org.bavc.kpm.portfolio.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.common.result.map
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.portfolio.domain.repository.PortfolioRepository

class GetTotalPortfolioValueUseCase(
    private val portfolioRepository: PortfolioRepository
) {
    operator fun invoke(): Flow<Result<Double, DataError.Remote>> {
        return portfolioRepository.getPortfolioCoins().map { result ->
            result.map { coins ->
                coins.sumOf { it.ownedAmountInFiat }
            }
        }
    }
}


