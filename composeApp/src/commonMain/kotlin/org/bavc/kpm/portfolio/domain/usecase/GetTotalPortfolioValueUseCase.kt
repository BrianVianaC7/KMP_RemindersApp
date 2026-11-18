package org.bavc.kpm.portfolio.domain.usecase

import org.bavc.kpm.portfolio.domain.model.PortfolioCoinModel

class GetTotalPortfolioValueUseCase {

    operator fun invoke(coins: List<PortfolioCoinModel>, cashBalance: Double): Double {
        return coins.sumOf { it.ownedAmountInFiat } + cashBalance
    }
}


