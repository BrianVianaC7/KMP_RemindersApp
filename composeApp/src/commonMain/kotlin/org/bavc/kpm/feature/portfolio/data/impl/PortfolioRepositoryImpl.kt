package org.bavc.kpm.feature.portfolio.data.impl

import androidx.sqlite.SQLiteException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.bavc.kpm.feature.coins.data.remote.api.CoinsRemoteDataSource
import org.bavc.kpm.core.common.result.EmptyResult
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.common.result.map
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.portfolio.data.local.dao.PortfolioDao
import org.bavc.kpm.feature.portfolio.data.local.dao.UserBalanceDao
import org.bavc.kpm.feature.portfolio.data.mapper.toDatabase
import org.bavc.kpm.feature.portfolio.data.mapper.toDomain
import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel
import org.bavc.kpm.feature.portfolio.domain.repository.PortfolioRepository
import kotlin.collections.emptyList

class PortfolioRepositoryImpl(
    private val portfolioDao: PortfolioDao,
    private val coinsRemoteDataSource: CoinsRemoteDataSource,
) : PortfolioRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getPortfolioCoins(): Flow<Result<List<PortfolioCoinModel>, DataError.Remote>> {

        return portfolioDao.getAllOwnedCoins().flatMapLatest { entities ->
            if (entities.isEmpty()) {
                flowOf(Result.Success(emptyList()))
            } else {

                flow {
                    val result = coinsRemoteDataSource.getListOfCoins().map { response ->
                        entities.mapNotNull { entity ->
                            val coin = response.data.coins.find { it.uuid == entity.coinId }
                            coin?.let { entity.toDomain(currentPrice = it.price) }
                        }
                    }

                    emit(result)
                }
            }.catch { exception ->
                if (exception is CancellationException) throw exception
                emit(Result.Error(DataError.Remote.UNKNOWN))
            }
        }
    }

    override suspend fun getPortfolioCoin(coinId: String): Result<PortfolioCoinModel?, DataError.Remote> {
        val entity = portfolioDao.getCoinById(coinId) ?: return Result.Success(null)

        return coinsRemoteDataSource.getCoinById(coinId).map { response ->
            entity.toDomain(currentPrice = response.data.coin.price)
        }
    }

    override suspend fun savePortfolioCoin(portfolioCoin: PortfolioCoinModel): EmptyResult<DataError.Local> {
        return try {
            portfolioDao.insert(portfolioCoin.toDatabase())
            Result.Success(Unit)
        } catch (e: SQLiteException) {
            Result.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun removeCoinFromPortfolio(coinId: String) {
        portfolioDao.deletePortfolioItem(coinId)
    }
}