package org.bavc.kpm.feature.coins.data.remote.api

import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import org.bavc.kpm.feature.coins.data.remote.response.CoinDetailsResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceHistoryResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinsResponse
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result


interface CoinsRemoteDataSource {

    suspend fun getListOfCoins(): Result<CoinsResponse, DataError.Remote>

    suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod = CoinHistoryPeriod.DAY): Result<CoinPriceHistoryResponse, DataError.Remote>

    suspend fun getCoinById(coinId: String): Result<CoinDetailsResponse, DataError.Remote>
}