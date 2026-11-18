package org.bavc.kpm.feature.portfolio.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.bavc.kpm.feature.portfolio.data.local.dao.UserBalanceDao
import org.bavc.kpm.feature.portfolio.data.local.entities.UserBalanceEntity
import org.bavc.kpm.feature.portfolio.domain.repository.CashBalanceRepository

class CashBalanceRepositoryImpl(
    private val userBalanceDao: UserBalanceDao,
) : CashBalanceRepository {


    override fun getCashBalance(): Flow<Double> {
        return flow {
            emit(userBalanceDao.getCashBalance() ?: 10000.0)
        }
    }

    override suspend fun initializeBalance() {
        val currentBalance = userBalanceDao.getCashBalance()
        if (currentBalance == null) {
            userBalanceDao.insertBalance(
                UserBalanceEntity(cashBalance = 10000.0)
            )
        }
    }

    override suspend fun updateCashBalance(newBalance: Double) {
        userBalanceDao.updateCashBalance(newBalance)
    }
}