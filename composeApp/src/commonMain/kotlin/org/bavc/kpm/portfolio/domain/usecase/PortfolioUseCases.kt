package org.bavc.kpm.portfolio.domain.usecase

data class PortfolioUseCases(
    val getPortfolioCoinsUseCase: GetPortfolioCoinsUseCase,
    val getPortfolioCoinUseCase: GetPortfolioCoinUseCase,
    val getTotalPortfolioValueUseCase: GetTotalPortfolioValueUseCase
)