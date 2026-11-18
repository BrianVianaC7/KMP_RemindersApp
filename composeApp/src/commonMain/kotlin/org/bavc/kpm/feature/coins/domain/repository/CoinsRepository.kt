package org.bavc.kpm.feature.coins.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.model.PriceModel
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result

interface CoinsRepository {

    fun observeCoinPrices(): Flow<Map<String, CoinModel>>

    suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote>

    suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote>

    suspend fun getPriceHistory(coinId: String): Result<List<PriceModel>, DataError.Remote>

}