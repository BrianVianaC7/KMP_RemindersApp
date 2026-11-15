package org.bavc.kpm.portfolio.domain.usecase

data class BalanceUseCases(
    val initializeCashBalanceUseCase: InitializeCashBalanceUseCase,
    val getCashBalanceUseCase: GetCashBalanceUseCase
)