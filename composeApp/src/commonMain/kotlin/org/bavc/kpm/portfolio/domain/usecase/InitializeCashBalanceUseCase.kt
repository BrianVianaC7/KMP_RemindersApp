package org.bavc.kpm.portfolio.domain.usecase

import org.bavc.kpm.portfolio.domain.repository.CashBalanceRepository

class InitializeCashBalanceUseCase(
    private val cashBalanceRepository: CashBalanceRepository
) {
    suspend operator fun invoke() {
        cashBalanceRepository.initializeBalance()
    }
}