package org.bavc.kpm.feature.mycoins

import org.bavc.kpm.feature.coins.domain.model.CoinHistoryPeriod
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.model.PriceModel
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinDetailsUseCase
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository
import org.bavc.kpm.feature.followedcoins.domain.usecase.GetFollowedCoinsUseCase
import org.bavc.kpm.feature.mycoins.domain.model.MyCoinsModel
import org.bavc.kpm.feature.mycoins.domain.usecase.GetMyCoinsUseCase
import kotlin.time.Duration.Companion.milliseconds

class GetMyCoinsUseCaseTest {
    @Test(timeout = 10000)
    fun emptyFollowingDoesNotCallTheApi() = runBlocking {
        val api = QuotesRepository()
        val result = useCase(FollowingRepository(emptyList()), api)().first()
        assertTrue(result.coins.isEmpty())
        assertFalse(result.isRefreshing)
        assertTrue(api.requestedIds.isEmpty())
    }

    @Test(timeout = 10000)
    fun loadsBySavedIdsAndKeepsCoinsWhosePriceFails() = runBlocking {
        val api = QuotesRepository()
        val emissions = useCase(FollowingRepository(listOf(coin("outside-top-list"), coin("unavailable"))), api)()
            .take(2).toList()
        assertTrue(emissions.first().isRefreshing)
        val loaded = emissions.last()
        assertFalse(loaded.isRefreshing)
        assertEquals(listOf("outside-top-list", "unavailable"), loaded.coins.map { it.coin.id })
        assertEquals(123.0, loaded.coins.first().price)
        assertNull(loaded.coins.last().price)
        assertEquals(setOf("outside-top-list", "unavailable"), api.requestedIds.toSet())
    }

    @Test(timeout = 10000)
    fun removingACoinCancelsItsPendingQuoteAndUpdatesTheList() = runBlocking {
        withTimeout(5_000.milliseconds) {
            val following = FollowingRepository(listOf(coin("slow")))
            val api = QuotesRepository()
            val results = Channel<MyCoinsModel>(Channel.UNLIMITED)
            val observation = launch { useCase(following, api)().collect { results.send(it) } }
            try {
                assertEquals("slow", results.receive().coins.single().coin.id)
                api.slowStarted.await()
                following.coins.value = listOf(coin("replacement"))
                assertEquals("replacement", results.receive().coins.single().coin.id)
                val loaded = results.receive()
                assertFalse(loaded.isRefreshing)
                assertEquals("replacement", loaded.coins.single().coin.id)
                assertEquals(123.0, loaded.coins.single().price)
                assertTrue(api.slowCancelled.isCompleted)
            } finally {
                observation.cancelAndJoin()
                results.close()
            }
        }
    }

    @Test(timeout = 10000)
    fun explorerQuoteUpdatesReachFollowedCoinsWithoutAnotherRequest() = runBlocking {
        withTimeout(5_000.milliseconds) {
            val api = QuotesRepository()
            val results = Channel<MyCoinsModel>(Channel.UNLIMITED)
            val observation = launch { useCase(FollowingRepository(listOf(coin("btc"))), api)().collect { results.send(it) } }
            try {
                var initial = results.receive()
                while (initial.isRefreshing) initial = results.receive()
                assertEquals(123.0, initial.coins.single().price)
                api.prices.value = mapOf("btc" to CoinModel(coin("btc"), 987.0, -2.0))
                assertEquals(987.0, results.receive().coins.single().price)
                assertEquals(listOf("btc"), api.requestedIds)
            } finally {
                observation.cancelAndJoin()
                results.close()
            }
        }
    }

    private fun useCase(following: FollowingRepository, api: QuotesRepository) =
        GetMyCoinsUseCase(GetFollowedCoinsUseCase(following), GetCoinDetailsUseCase(api), org.bavc.kpm.feature.coins.domain.usecase.ObserveCoinPricesUseCase(api))

    private class FollowingRepository(initial: List<Coin>) : FollowedCoinsRepository {
        val coins = MutableStateFlow(initial)
        override fun getFollowedCoins(): Flow<List<Coin>> = coins
        override fun isFollowing(coinId: String): Flow<Boolean> = error("Not used")
        override suspend fun follow(coin: Coin, limit: Int): Boolean = error("Not used")
        override suspend fun unfollow(coinId: String) = error("Not used")
    }

    private class QuotesRepository : CoinsRepository {
        val prices = MutableStateFlow<Map<String, CoinModel>>(emptyMap())
        override fun observeCoinPrices(): Flow<Map<String, CoinModel>> = prices
        val requestedIds = mutableListOf<String>()
        val slowStarted = CompletableDeferred<Unit>()
        val slowCancelled = CompletableDeferred<Unit>()
        override suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote> {
            requestedIds.add(coinId)
            if (coinId == "slow") {
                slowStarted.complete(Unit)
                try {
                    CompletableDeferred<Unit>().await()
                } finally {
                    slowCancelled.complete(Unit)
                }
            }
            return if (coinId == "unavailable") Result.Error(DataError.Remote.NO_INTERNET)
            else Result.Success(CoinModel(coin(coinId), 123.0, 1.2))
        }
        override suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote> = error("Must fetch saved IDs")
        override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<List<PriceModel>, DataError.Remote> = error("Not used")
    }

    companion object {
        private fun coin(id: String) = Coin(id, id, "COIN", "")
    }
}
