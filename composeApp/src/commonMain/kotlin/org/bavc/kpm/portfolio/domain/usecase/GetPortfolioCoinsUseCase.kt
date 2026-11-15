package org.bavc.kpm.portfolio.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.portfolio.domain.model.PortfolioCoinModel
import org.bavc.kpm.portfolio.domain.repository.PortfolioRepository

class GetPortfolioCoinsUseCase(
    private val portfolioRepository: PortfolioRepository
) {
    operator fun invoke(): Flow<Result<List<PortfolioCoinModel>, DataError.Remote>> {
        return portfolioRepository.getPortfolioCoins()
    }
}