package org.bavc.kpm.feature.coins

import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.bavc.kpm.feature.coins.data.impl.CoinsRepositoryImpl
import org.bavc.kpm.feature.coins.data.remote.api.CoinsRemoteDataSource
import org.bavc.kpm.feature.coins.data.remote.response.CoinDetailsResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinsResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceHistory
import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceHistoryResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceResponse
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError

class CoinHistoryRepositoryTest {
    @Test
    fun historyIsChronologicalAndMissingPricesDoNotBecomeZero() = runBlocking {
        val repository = CoinsRepositoryImpl(HistorySource())
        val result = assertIs<Result.Success<*>>(repository.getPriceHistory("btc"))
        assertEquals(
            listOf(org.bavc.kpm.feature.coins.domain.model.PriceModel(90.0, 1), org.bavc.kpm.feature.coins.domain.model.PriceModel(100.0, 3)),
            result.data,
        )
    }

    private class HistorySource : CoinsRemoteDataSource {
        override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<CoinPriceHistoryResponse, DataError.Remote> = Result.Success(
            CoinPriceHistoryResponse(CoinPriceHistory(listOf(
                CoinPriceResponse(100.0, 3),
                CoinPriceResponse(null, 2),
                CoinPriceResponse(90.0, 1),
                CoinPriceResponse(0.0, 4),
                CoinPriceResponse(Double.NaN, 5),
            ))),
        )
        override suspend fun getListOfCoins(): Result<CoinsResponse, DataError.Remote> = Result.Error(DataError.Remote.UNKNOWN)
        override suspend fun getCoinById(coinId: String): Result<CoinDetailsResponse, DataError.Remote> = Result.Error(DataError.Remote.UNKNOWN)
    }
}
