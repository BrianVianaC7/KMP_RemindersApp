package org.bavc.kpm.portfolio.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.portfolio.domain.repository.CashBalanceRepository

class GetCashBalanceUseCase(
    private val cashBalanceRepository: CashBalanceRepository
) {
    operator fun invoke(): Flow<Double> {
        return cashBalanceRepository.getCashBalance()
    }
}