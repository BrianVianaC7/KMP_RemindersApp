package org.bavc.kpm.coins.data.remote.api


import io.ktor.client.HttpClient
import io.ktor.client.request.get
import org.bavc.kpm.coins.data.remote.response.CoinDetailsResponse
import org.bavc.kpm.coins.data.remote.response.CoinPriceHistoryResponse
import org.bavc.kpm.coins.data.remote.response.CoinsResponse
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.data.network.safeCall

private const val BASE_URL = "https://api.coinranking.com/v2"

class KtorCoinsRemoteDataSourceImpl(
    private val httpClient: HttpClient
) : CoinsRemoteDataSource {

    override suspend fun getListOfCoins(): Result<CoinsResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coins")
        }
    }

    override suspend fun getPriceHistory(coinId: String): Result<CoinPriceHistoryResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coin/$coinId/history")
        }
    }

    override suspend fun getCoinById(coinId: String): Result<CoinDetailsResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coin/$coinId")
        }
    }
}