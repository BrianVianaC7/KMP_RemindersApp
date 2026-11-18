package org.bavc.kpm.feature.coins

import io.ktor.client.HttpClient
import io.ktor.client.engine.callContext
import io.ktor.client.engine.HttpClientEngineBase
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpProtocolVersion
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.date.GMTDate
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.bavc.kpm.feature.coins.data.impl.CoinsRepositoryImpl
import org.bavc.kpm.feature.coins.data.remote.api.KtorCoinsRemoteDataSourceImpl
import org.bavc.kpm.core.common.result.Result

class ExploreRefreshTest {
    @Test(timeout = 10000)
    fun repeatedListRequestsReachTheEngineAndPublishTheNewQuoteDespiteHttpCache() = runBlocking {
        val engine = QuoteEngine()
        val client = HttpClient(engine) {
            install(HttpCache)
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        try {
            val repository = CoinsRepositoryImpl(KtorCoinsRemoteDataSourceImpl(client))
            assertIs<Result.Success<*>>(repository.getListOfCoins())
            assertEquals(100.0, repository.observeCoinPrices().first()["btc"]?.price)
            assertIs<Result.Success<*>>(repository.getListOfCoins())
            assertEquals(2, engine.requests)
            assertEquals(200.0, repository.observeCoinPrices().first()["btc"]?.price)
        } finally {
            client.close()
        }
    }

    @OptIn(io.ktor.utils.io.InternalAPI::class)
    private class QuoteEngine : HttpClientEngineBase("quotes-test") {
        override val config = io.ktor.client.engine.HttpClientEngineConfig()
        override val dispatcher: CoroutineDispatcher = Dispatchers.Unconfined
        var requests = 0
        override suspend fun execute(data: HttpRequestData): HttpResponseData {
            requests++
            return HttpResponseData(
                statusCode = HttpStatusCode.OK,
                requestTime = GMTDate(),
                headers = Headers.build {
                    append(HttpHeaders.ContentType, "application/json")
                    append(HttpHeaders.CacheControl, "public, max-age=3600")
                },
                version = HttpProtocolVersion.HTTP_1_1,
                body = ByteReadChannel("""{"data":{"coins":[{"uuid":"btc","name":"Bitcoin","symbol":"BTC","iconUrl":"","price":${requests * 100},"rank":1,"change":1.2}]}}"""),
                callContext = callContext(),
            )
        }
    }
}
