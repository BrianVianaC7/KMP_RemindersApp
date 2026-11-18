package org.bavc.kpm.feature.portfolio.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.core.common.result.EmptyResult
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel

interface PortfolioRepository {

    fun getPortfolioCoins(): Flow<Result<List<PortfolioCoinModel>, DataError.Remote>>

    suspend fun getPortfolioCoin(coinId: String): Result<PortfolioCoinModel?, DataError.Remote>

    suspend fun savePortfolioCoin(portfolioCoin: PortfolioCoinModel): EmptyResult<DataError.Local>

    suspend fun removeCoinFromPortfolio(coinId: String)
}