@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.bavc.kpm.feature.coindetail

import kotlin.test.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.coindetail.domain.usecase.CoinDetailUseCases
import org.bavc.kpm.feature.coindetail.presentation.*
import org.bavc.kpm.feature.coins.domain.model.*
import org.bavc.kpm.feature.coins.domain.repository.CoinsRepository
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinDetailsUseCase
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository
import org.bavc.kpm.feature.followedcoins.domain.usecase.*
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository
import org.bavc.kpm.feature.summarydetail.domain.usecase.GetLatestCoinSummaryUseCase

class CoinDetailFailureTest {
    @BeforeTest fun setup() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun cleanup() = Dispatchers.resetMain()

    @Test fun unexpectedCoinFailureStopsTheLoader() = runTest {
        val viewModel = viewModel(Following())
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isLoading)
        assertNotNull(viewModel.state.value.error)
    }

    @Test fun failedRoomObservationCanBeRetriedWithoutPretendingTheCoinIsUnfollowed() = runTest {
        val following = Following().apply { fail = true }
        val viewModel = viewModel(following)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.hasFollowingError)
        assertFalse(viewModel.state.value.isFollowingReady)
        following.fail = false
        viewModel.onEvent(CoinDetailEvent.OnFollowClick)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.hasFollowingError)
        assertTrue(viewModel.state.value.isFollowingReady)
        assertTrue(viewModel.state.value.isFollowing)
        assertEquals(0, following.writes)
    }

    private fun viewModel(following: Following) = CoinDetailViewModel("btc", CoinDetailUseCases(
        GetCoinDetailsUseCase(Coins()), IsFollowingCoinUseCase(following), FollowCoinUseCase(following),
        UnfollowCoinUseCase(following), GetLatestCoinSummaryUseCase(Summaries()),
    ))
    private class Coins : CoinsRepository {
        override fun observeCoinPrices(): Flow<Map<String, CoinModel>> = error("Not used")
        override suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote> = error("Not used")
        override suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote> = error("Connection failed")
        override suspend fun getPriceHistory(coinId: String, period: CoinHistoryPeriod): Result<List<PriceModel>, DataError.Remote> = error("Not used")
    }
    private class Following : FollowedCoinsRepository {
        var fail = false
        var writes = 0
        override fun getFollowedCoins(): Flow<List<Coin>> = flowOf(emptyList())
        override fun isFollowing(coinId: String): Flow<Boolean> = flow {
            if (fail) error("Database unavailable")
            emit(true)
        }
        override suspend fun follow(coin: Coin, limit: Int): Boolean { writes++; return true }
        override suspend fun unfollow(coinId: String) { writes++ }
    }
    private class Summaries : SummaryDetailRepository {
        override fun getSummaryDetail(summaryId: String): Flow<SummaryDetailModel?> = flowOf(null)
        override fun getLatestForCoin(coinId: String): Flow<SummaryDetailModel?> = flowOf(null)
        override suspend fun refreshSummaryDetail(summaryId: String) = Unit
    }
}
