package org.bavc.kpm.feature.portfolio.domain.usecase

import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel
import org.bavc.kpm.feature.portfolio.domain.repository.PortfolioRepository

class GetPortfolioCoinUseCase(
    private val portfolioRepository: PortfolioRepository
) {
    suspend operator fun invoke(coinId: String): Result<PortfolioCoinModel?, DataError.Remote> {
        return portfolioRepository.getPortfolioCoin(coinId)
    }
}