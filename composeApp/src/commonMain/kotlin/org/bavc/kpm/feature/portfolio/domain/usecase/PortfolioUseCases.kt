package org.bavc.kpm.feature.portfolio.domain.usecase

data class PortfolioUseCases(
    val getPortfolioCoinsUseCase: GetPortfolioCoinsUseCase,
    val getPortfolioCoinUseCase: GetPortfolioCoinUseCase,
    val getTotalPortfolioValueUseCase: GetTotalPortfolioValueUseCase
)