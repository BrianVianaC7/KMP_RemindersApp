package org.bavc.kpm.feature.coins.data.remote.api


import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import io.ktor.client.HttpClient
import io.ktor.http.HttpHeaders
import io.ktor.client.request.header
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.bavc.kpm.feature.coins.data.remote.response.CoinDetailsResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceHistoryResponse
import org.bavc.kpm.feature.coins.data.remote.response.CoinsResponse
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.data.network.safeCall

private const val BASE_URL = "https://api.coinranking.com/v2"

class KtorCoinsRemoteDataSourceImpl(
    private val httpClient: HttpClient
) : CoinsRemoteDataSource {

    override suspend fun getListOfCoins(): Result<CoinsResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coins") {
                parameter("timePeriod", "24h")
                header(HttpHeaders.CacheControl, "no-cache")
            }
        }
    }

    override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<CoinPriceHistoryResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coin/$coinId/history") {
                parameter("timePeriod", period.value)
                header(HttpHeaders.CacheControl, "no-cache")
            }
        }
    }

    override suspend fun getCoinById(coinId: String): Result<CoinDetailsResponse, DataError.Remote> {
        return safeCall {
            httpClient.get("$BASE_URL/coin/$coinId") { parameter("timePeriod", "24h") }
        }
    }
}