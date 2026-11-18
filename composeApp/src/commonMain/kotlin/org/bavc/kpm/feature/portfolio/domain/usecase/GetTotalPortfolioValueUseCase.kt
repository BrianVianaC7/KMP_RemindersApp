package org.bavc.kpm.feature.portfolio.domain.usecase

import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel

class GetTotalPortfolioValueUseCase {

    operator fun invoke(coins: List<PortfolioCoinModel>, cashBalance: Double): Double {
        return coins.sumOf { it.ownedAmountInFiat } + cashBalance
    }
}


