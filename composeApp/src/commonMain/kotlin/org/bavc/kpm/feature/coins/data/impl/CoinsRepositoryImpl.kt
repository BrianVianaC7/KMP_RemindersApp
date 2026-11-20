package org.bavc.kpm.feature.coins.data.impl

import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.bavc.kpm.feature.coins.data.mapper.toDomain
import org.bavc.kpm.feature.coins.data.remote.api.CoinsRemoteDataSource
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.model.PriceModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.common.result.map

class CoinsRepositoryImpl(
    private val apiClient: CoinsRemoteDataSource
) : CoinsRepository {

    private val prices = MutableStateFlow<Map<String, CoinModel>>(emptyMap())

    override fun observeCoinPrices(): Flow<Map<String, CoinModel>> = prices.asStateFlow()

    override suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote> {
        return apiClient.getListOfCoins().map { response ->
            response.data.coins.map { it.toDomain() }.also { coins ->
                prices.update { it + coins.associateBy { coin -> coin.coin.id } }
            }
        }
    }

    override suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote> {
        return apiClient.getCoinById(coinId).map { response ->
            response.data.coin.toDomain().also { coin ->
                prices.update { it + (coin.coin.id to coin) }
            }
        }
    }

    override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<List<PriceModel>, DataError.Remote> {
        return apiClient.getPriceHistory(coinId, period).map { response ->
            response.data.history
                .filter { it.price?.let { price -> price.isFinite() && price > 0 } == true }
                .sortedBy { it.timestamp }
                .map { it.toDomain() }
        }
    }

}