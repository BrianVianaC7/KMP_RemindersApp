package org.bavc.kpm.feature.portfolio.domain.usecase

data class BalanceUseCases(
    val initializeCashBalanceUseCase: InitializeCashBalanceUseCase,
    val getCashBalanceUseCase: GetCashBalanceUseCase
)