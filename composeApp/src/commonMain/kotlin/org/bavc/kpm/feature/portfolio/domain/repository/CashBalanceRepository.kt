package org.bavc.kpm.feature.portfolio.domain.repository

import kotlinx.coroutines.flow.Flow

interface CashBalanceRepository {

    fun getCashBalance(): Flow<Double>

    suspend fun initializeBalance()

    suspend fun updateCashBalance(newBalance: Double)

}