package org.bavc.kpm.feature.analysis

import kotlin.test.*
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.analysis.domain.model.*
import org.bavc.kpm.feature.analysis.domain.repository.AnalysisRepository
import org.bavc.kpm.feature.analysis.domain.usecase.*
import org.bavc.kpm.feature.coins.domain.model.*
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinPriceHistoryUseCase

class GenerateAnalysisTest {
    @Test fun fiveHistoriesProduceOneJointAnalysisWithSelectedPeriod() = runBlocking {
        val history = History()
        val ai = Analysis()
        val coins = (1..5).map { Coin("$it", "Coin $it", "C$it", "") }
        val result = generate(history, ai)(coins, 12)
        assertIs<Result.Success<GeneratedAnalysisModel>>(result)
        assertEquals(5, history.requests.size)
        assertTrue(history.requests.all { it.second == CoinHistoryPeriod.WEEK })
        assertEquals(1, ai.calls)
        assertEquals(coins, ai.inputs.map { it.coin })
        assertTrue(ai.inputs.all { it.analysisPeriodHours == 12 })
    }
    @Test fun unavailableOrIncompleteHistoryDoesNotConsumeGemini() = runBlocking {
        for (incomplete in listOf(false, true)) {
            val history = History().apply { fail = !incomplete; short = incomplete }
            val ai = Analysis()
            assertIs<Result.Error<DataError.Remote>>(generate(history, ai)(listOf(Coin("btc", "Bitcoin", "BTC", "")), 8))
            assertEquals(0, ai.calls)
        }
    }
    @Test fun noCoinsNeverCallsEitherApi() = runBlocking {
        val history = History()
        val ai = Analysis()
        assertIs<Result.Error<DataError.Remote>>(generate(history, ai)(emptyList(), 4))
        assertTrue(history.requests.isEmpty())
        assertEquals(0, ai.calls)
    }
    private fun generate(history: History, ai: Analysis) = GenerateAnalysisUseCase(
        GetCoinPriceHistoryUseCase(history), CalculateCoinMovementUseCase(), ai,
    )
    private class History : CoinsRepository {
        val requests = mutableListOf<Pair<String, CoinHistoryPeriod>>()
        var fail = false
        var short = false
        override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<List<PriceModel>, DataError.Remote> {
            requests += coinId to period
            if (fail) return Result.Error(DataError.Remote.NO_INTERNET)
            val now = Clock.System.now().epochSeconds
            return Result.Success((0..if (short) 3 else 30).map { PriceModel(100.0 + it, now - it * 3600L) })
        }
        override fun observeCoinPrices(): Flow<Map<String, CoinModel>> = error("Not used")
        override suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote> = error("Not used")
        override suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote> = error("Not used")
    }
    private class Analysis : AnalysisRepository {
        var calls = 0
        var inputs = emptyList<CoinAnalysisInputModel>()
        override suspend fun generate(coins: List<CoinAnalysisInputModel>): Result<AnalysisResultModel, DataError.Remote> {
            calls++
            inputs = coins
            return Result.Success(AnalysisResultModel("Resumen", "Comentario", coins.map {
                CoinAnalysisCommentModel(it.coin.id, "Movimiento", "Escenario condicional")
            }))
        }
    }
}
