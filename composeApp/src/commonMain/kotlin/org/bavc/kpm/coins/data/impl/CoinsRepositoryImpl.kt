package org.bavc.kpm.coins.data.impl

import org.bavc.kpm.coins.data.mapper.toDomain
import org.bavc.kpm.coins.data.remote.api.CoinsRemoteDataSource
import org.bavc.kpm.coins.domain.model.CoinModel
import org.bavc.kpm.coins.domain.model.PriceModel
import org.bavc.kpm.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.common.result.map

class CoinsRepositoryImpl(
    private val apiClient: CoinsRemoteDataSource
) : CoinsRepository {

    override suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote> {
        return apiClient.getListOfCoins().map { response ->
            response.data.coins.map { it.toDomain() }
        }
    }

    override suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote> {
        return apiClient.getCoinById(coinId).map { response ->
            response.data.coin.toDomain()
        }
    }

    override suspend fun getPriceHistory(coinId: String): Result<List<PriceModel>, DataError.Remote> {
        return apiClient.getPriceHistory(coinId).map { response ->
            response.data.history.map { it.toDomain() }
        }
    }

}