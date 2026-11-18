package org.bavc.kpm.feature.portfolio.domain.usecase

import org.bavc.kpm.feature.portfolio.domain.repository.CashBalanceRepository

class InitializeCashBalanceUseCase(
    private val cashBalanceRepository: CashBalanceRepository
) {
    suspend operator fun invoke() {
        cashBalanceRepository.initializeBalance()
    }
}